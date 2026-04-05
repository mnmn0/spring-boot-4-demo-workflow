package app.ninjin.springboottemplate.organization.application;

import app.ninjin.springboottemplate.organization.application.port.in.DepartmentUseCase;
import app.ninjin.springboottemplate.organization.application.port.in.dto.DepartmentDto;
import app.ninjin.springboottemplate.organization.application.port.in.dto.DepartmentTreeNode;
import app.ninjin.springboottemplate.organization.application.port.out.DepartmentRepository;
import app.ninjin.springboottemplate.organization.domain.CircularReferenceException;
import app.ninjin.springboottemplate.organization.domain.Department;
import app.ninjin.springboottemplate.organization.domain.DepartmentNotFoundException;
import app.ninjin.springboottemplate.organization.domain.HasChildDepartmentsException;
import app.ninjin.springboottemplate.organization.domain.MaxDepthExceededException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Matcher;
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
  public List<DepartmentDto> findAll() {
    return departmentRepository.findAll().stream()
        .map(DepartmentApplicationService::toDto)
        .toList();
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<DepartmentDto> findById(Long id) {
    return departmentRepository.findById(id).map(DepartmentApplicationService::toDto);
  }

  @Override
  public DepartmentDto create(String name, @Nullable Long parentDepartmentId) {
    String parentPath = "";
    if (parentDepartmentId != null) {
      Department parent =
          departmentRepository
              .findById(parentDepartmentId)
              .orElseThrow(() -> new DepartmentNotFoundException(parentDepartmentId));
      parentPath = parent.path();
      if (parent.depth() + 1 > MAX_DEPTH) {
        throw new MaxDepthExceededException();
      }
    }

    // path は自身の ID を含むため、INSERT 後に ID を取得してから正式な path を設定する。
    // @Transactional 内で実行されるため、仮パス "/" が外部から参照されることはない。
    Long id = departmentRepository.insert(name, parentDepartmentId, "/");
    String path = parentPath.isEmpty() ? "/" + id + "/" : parentPath + id + "/";
    departmentRepository.update(id, name, parentDepartmentId, path);

    return toDto(
        departmentRepository.findById(id).orElseThrow(() -> new DepartmentNotFoundException(id)));
  }

  @Override
  public DepartmentDto update(Long id, String name, @Nullable Long parentDepartmentId) {
    Department existing =
        departmentRepository.findById(id).orElseThrow(() -> new DepartmentNotFoundException(id));

    String oldPath = existing.path();
    String newPath = oldPath;
    boolean parentChanged = !Objects.equals(existing.parentDepartmentId(), parentDepartmentId);

    if (parentChanged) {
      if (parentDepartmentId != null) {
        Department newParent =
            departmentRepository
                .findById(parentDepartmentId)
                .orElseThrow(() -> new DepartmentNotFoundException(parentDepartmentId));

        if (newParent.path().startsWith(oldPath)) {
          throw new CircularReferenceException();
        }

        int subtreeMaxDepth = getSubtreeMaxDepth(oldPath, existing.depth());
        int additionalDepth = subtreeMaxDepth - existing.depth();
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

    return toDto(
        departmentRepository.findById(id).orElseThrow(() -> new DepartmentNotFoundException(id)));
  }

  @Override
  public void delete(Long id) {
    Department existing =
        departmentRepository.findById(id).orElseThrow(() -> new DepartmentNotFoundException(id));

    if (departmentRepository.hasChildren(existing.id())) {
      throw new HasChildDepartmentsException(existing.id());
    }

    departmentRepository.delete(existing.id());
  }

  @Override
  @Transactional(readOnly = true)
  public List<DepartmentTreeNode> getTree() {
    List<Department> departments = departmentRepository.findAll();
    return buildTree(departments);
  }

  @Override
  @Transactional(readOnly = true)
  public List<DepartmentDto> getAncestors(Long id) {
    Department department =
        departmentRepository.findById(id).orElseThrow(() -> new DepartmentNotFoundException(id));

    List<Long> ancestorIds = extractIdsFromPath(department.path(), id);
    if (ancestorIds.isEmpty()) {
      return List.of();
    }

    return departmentRepository.findByIds(ancestorIds).stream()
        .map(DepartmentApplicationService::toDto)
        .toList();
  }

  private int getSubtreeMaxDepth(String path, int currentDepth) {
    List<Department> descendants = departmentRepository.findDescendants(path);
    return descendants.stream().mapToInt(Department::depth).max().orElse(currentDepth);
  }

  private List<Long> extractIdsFromPath(String path, Long excludeId) {
    List<Long> ids = new ArrayList<>();
    Matcher matcher = PATH_ID_PATTERN.matcher(path);
    while (matcher.find()) {
      long foundId = Long.parseLong(matcher.group(1));
      if (foundId != excludeId) {
        ids.add(foundId);
      }
    }
    return ids;
  }

  private List<DepartmentTreeNode> buildTree(List<Department> departments) {
    Map<@Nullable Long, List<Department>> childrenMap = new HashMap<>();
    for (Department dept : departments) {
      childrenMap.computeIfAbsent(dept.parentDepartmentId(), k -> new ArrayList<>()).add(dept);
    }
    return buildTreeNodes(null, childrenMap);
  }

  private List<DepartmentTreeNode> buildTreeNodes(
      @Nullable Long parentId, Map<@Nullable Long, List<Department>> childrenMap) {
    List<Department> children = childrenMap.getOrDefault(parentId, List.of());
    List<DepartmentTreeNode> nodes = new ArrayList<>();
    for (Department dept : children) {
      List<DepartmentTreeNode> childNodes = buildTreeNodes(dept.id(), childrenMap);
      nodes.add(new DepartmentTreeNode(dept.id(), dept.name(), dept.depth(), childNodes));
    }
    return nodes;
  }

  private static DepartmentDto toDto(Department dept) {
    return new DepartmentDto(dept.id(), dept.name(), dept.parentDepartmentId(), dept.depth());
  }
}
