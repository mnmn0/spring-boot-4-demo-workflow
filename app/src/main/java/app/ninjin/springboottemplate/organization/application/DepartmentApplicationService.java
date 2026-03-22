package app.ninjin.springboottemplate.organization.application;

import app.ninjin.springboottemplate.organization.application.port.in.DepartmentTreeNode;
import app.ninjin.springboottemplate.organization.application.port.in.DepartmentUseCase;
import app.ninjin.springboottemplate.organization.application.port.out.DepartmentRepository;
import app.ninjin.springboottemplate.organization.domain.CircularReferenceException;
import app.ninjin.springboottemplate.organization.domain.Department;
import app.ninjin.springboottemplate.organization.domain.DepartmentNotFoundException;
import app.ninjin.springboottemplate.organization.domain.HasChildDepartmentsException;
import app.ninjin.springboottemplate.organization.domain.MaxDepthExceededException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 部署に関するユースケースを実装するアプリケーションサービス。 */
@Service
@Transactional
public class DepartmentApplicationService implements DepartmentUseCase {

  private static final int MAX_DEPTH = 10;
  private static final Pattern PATH_ID_PATTERN = Pattern.compile("/(\\d+)");

  private final DepartmentRepository departmentRepository;

  DepartmentApplicationService(DepartmentRepository departmentRepository) {
    this.departmentRepository = departmentRepository;
  }

  @Override
  @Transactional(readOnly = true)
  public List<Department> findAll() {
    return departmentRepository.findAll();
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<Department> findById(Long id) {
    return departmentRepository.findById(id);
  }

  @Override
  public Department create(String name, @Nullable Long parentDepartmentId) {
    String parentPath = "";
    if (parentDepartmentId != null) {
      var parent =
          departmentRepository
              .findById(parentDepartmentId)
              .orElseThrow(() -> new DepartmentNotFoundException(parentDepartmentId));
      parentPath = parent.path();
      if (parent.depth() + 1 > MAX_DEPTH) {
        throw new MaxDepthExceededException();
      }
    }

    var id = departmentRepository.insert(name, parentDepartmentId, "/");
    var path = parentPath.isEmpty() ? "/" + id + "/" : parentPath + id + "/";
    departmentRepository.update(id, name, parentDepartmentId, path);

    return departmentRepository.findById(id).orElseThrow(() -> new DepartmentNotFoundException(id));
  }

  @Override
  public Department update(Long id, String name, @Nullable Long parentDepartmentId) {
    var existing =
        departmentRepository.findById(id).orElseThrow(() -> new DepartmentNotFoundException(id));

    var oldPath = existing.path();
    var newPath = oldPath;
    var parentChanged =
        !java.util.Objects.equals(existing.parentDepartmentId(), parentDepartmentId);

    if (parentChanged) {
      if (parentDepartmentId != null) {
        var newParent =
            departmentRepository
                .findById(parentDepartmentId)
                .orElseThrow(() -> new DepartmentNotFoundException(parentDepartmentId));

        // 循環参照チェック: 新しい親のパスが自身のパスで始まっている場合
        if (newParent.path().startsWith(oldPath)) {
          throw new CircularReferenceException();
        }

        // 深さチェック
        var subtreeMaxDepth = getSubtreeMaxDepth(oldPath, existing.depth());
        var additionalDepth = subtreeMaxDepth - existing.depth();
        if (newParent.depth() + 1 + additionalDepth > MAX_DEPTH) {
          throw new MaxDepthExceededException();
        }

        newPath = newParent.path() + id + "/";
      } else {
        newPath = "/" + id + "/";
      }

      departmentRepository.updateDescendantPaths(oldPath, newPath);
    }

    departmentRepository.update(id, name, parentDepartmentId, newPath);

    return departmentRepository.findById(id).orElseThrow(() -> new DepartmentNotFoundException(id));
  }

  @Override
  public void delete(Long id) {
    departmentRepository.findById(id).orElseThrow(() -> new DepartmentNotFoundException(id));

    if (departmentRepository.hasChildren(id)) {
      throw new HasChildDepartmentsException(id);
    }

    departmentRepository.delete(id);
  }

  @Override
  @Transactional(readOnly = true)
  public List<DepartmentTreeNode> getTree() {
    var departments = departmentRepository.findAll();
    return buildTree(departments);
  }

  @Override
  @Transactional(readOnly = true)
  public List<Department> getAncestors(Long id) {
    var department =
        departmentRepository.findById(id).orElseThrow(() -> new DepartmentNotFoundException(id));

    var ancestorIds = extractIdsFromPath(department.path(), id);
    if (ancestorIds.isEmpty()) {
      return List.of();
    }

    return departmentRepository.findByIds(ancestorIds);
  }

  private int getSubtreeMaxDepth(String path, int currentDepth) {
    var descendants = departmentRepository.findDescendants(path);
    return descendants.stream().mapToInt(Department::depth).max().orElse(currentDepth);
  }

  private List<Long> extractIdsFromPath(String path, Long excludeId) {
    var ids = new ArrayList<Long>();
    var matcher = PATH_ID_PATTERN.matcher(path);
    while (matcher.find()) {
      long foundId = Long.parseLong(matcher.group(1));
      if (foundId != excludeId) {
        ids.add(foundId);
      }
    }
    return ids;
  }

  private List<DepartmentTreeNode> buildTree(List<Department> departments) {
    var childrenMap = new HashMap<@Nullable Long, List<Department>>();
    for (var dept : departments) {
      childrenMap.computeIfAbsent(dept.parentDepartmentId(), k -> new ArrayList<>()).add(dept);
    }
    return buildTreeNodes(null, childrenMap);
  }

  private List<DepartmentTreeNode> buildTreeNodes(
      @Nullable Long parentId, HashMap<@Nullable Long, List<Department>> childrenMap) {
    var children = childrenMap.getOrDefault(parentId, List.of());
    var nodes = new ArrayList<DepartmentTreeNode>();
    for (var dept : children) {
      var childNodes = buildTreeNodes(dept.id(), childrenMap);
      nodes.add(new DepartmentTreeNode(dept.id(), dept.name(), dept.depth(), childNodes));
    }
    return nodes;
  }
}
