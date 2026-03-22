package app.ninjin.springboottemplate.organization;

import static org.assertj.core.api.Assertions.assertThat;

import app.ninjin.springboottemplate.TestcontainersConfiguration;
import app.ninjin.springboottemplate.organization.application.port.out.DepartmentRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
class DepartmentRepositoryTest {

  @Autowired DepartmentRepository departmentRepository;

  @Test
  @DisplayName("部署を登録して全件取得できること")
  void insert_and_findAll() {
    var id = departmentRepository.insert("本社", null, "/");

    var departments = departmentRepository.findAll();

    assertThat(departments).anyMatch(d -> d.id().equals(id) && d.name().equals("本社"));
  }

  @Test
  @DisplayName("IDで部署を取得できること")
  void findById_returns_department_when_found() {
    var id = departmentRepository.insert("営業部", null, "/");

    var result = departmentRepository.findById(id);

    assertThat(result).isPresent();
    assertThat(result.get().name()).isEqualTo("営業部");
  }

  @Test
  @DisplayName("存在しないIDを指定した場合、空のOptionalを返すこと")
  void findById_returns_empty_when_not_found() {
    assertThat(departmentRepository.findById(99999L)).isEmpty();
  }

  @Test
  @DisplayName("親部署付きで登録できること")
  void insert_with_parent() {
    var parentId = departmentRepository.insert("本社", null, "/1/");
    departmentRepository.update(parentId, "本社", null, "/" + parentId + "/");

    var childId = departmentRepository.insert("営業部", parentId, "/" + parentId + "/child/");

    var child = departmentRepository.findById(childId);
    assertThat(child).isPresent();
    assertThat(child.get().parentDepartmentId()).isEqualTo(parentId);
  }

  @Test
  @DisplayName("パスのプレフィックスで子孫部署を検索できること")
  void findDescendants_returns_matching_departments() {
    var parentId = departmentRepository.insert("本社", null, "/");
    var parentPath = "/" + parentId + "/";
    departmentRepository.update(parentId, "本社", null, parentPath);

    var childId = departmentRepository.insert("営業部", parentId, parentPath + "x/");
    var childPath = parentPath + childId + "/";
    departmentRepository.update(childId, "営業部", parentId, childPath);

    var descendants = departmentRepository.findDescendants(parentPath);

    assertThat(descendants).hasSizeGreaterThanOrEqualTo(2);
  }

  @Test
  @DisplayName("部署名とパスを更新できること")
  void update_changes_name_and_path() {
    var id = departmentRepository.insert("旧名", null, "/");
    var path = "/" + id + "/";

    departmentRepository.update(id, "新名", null, path);

    var updated = departmentRepository.findById(id);
    assertThat(updated).isPresent();
    assertThat(updated.get().name()).isEqualTo("新名");
    assertThat(updated.get().path()).isEqualTo(path);
  }

  @Test
  @DisplayName("部署を削除できること")
  void delete_removes_department() {
    var id = departmentRepository.insert("削除対象", null, "/");

    departmentRepository.delete(id);

    assertThat(departmentRepository.findById(id)).isEmpty();
  }

  @Test
  @DisplayName("子部署がある場合、hasChildrenがtrueを返すこと")
  void hasChildren_returns_true_when_children_exist() {
    var parentId = departmentRepository.insert("親", null, "/" + 1 + "/");
    departmentRepository.insert("子", parentId, "/" + 1 + "/" + 2 + "/");

    assertThat(departmentRepository.hasChildren(parentId)).isTrue();
  }

  @Test
  @DisplayName("子部署がない場合、hasChildrenがfalseを返すこと")
  void hasChildren_returns_false_when_no_children() {
    var id = departmentRepository.insert("葉", null, "/");

    assertThat(departmentRepository.hasChildren(id)).isFalse();
  }

  @Test
  @DisplayName("子孫部署のパスプレフィックスを一括更新できること")
  void updateDescendantPaths_replaces_prefix() {
    var parentId = departmentRepository.insert("親", null, "/1/");
    var childId = departmentRepository.insert("子", parentId, "/1/2/");
    var grandchildId = departmentRepository.insert("孫", childId, "/1/2/3/");

    departmentRepository.updateDescendantPaths("/1/", "/9/1/");

    var child = departmentRepository.findById(childId);
    var grandchild = departmentRepository.findById(grandchildId);
    assertThat(child).isPresent();
    assertThat(child.get().path()).isEqualTo("/9/1/2/");
    assertThat(grandchild).isPresent();
    assertThat(grandchild.get().path()).isEqualTo("/9/1/2/3/");
  }

  @Test
  @DisplayName("複数IDで部署を一括取得できること")
  void findByIds_returns_matching_departments() {
    var id1 = departmentRepository.insert("部署A", null, "/");
    var id2 = departmentRepository.insert("部署B", null, "/");
    departmentRepository.insert("部署C", null, "/");

    var result = departmentRepository.findByIds(java.util.List.of(id1, id2));

    assertThat(result).hasSize(2);
    assertThat(result).extracting("name").containsExactlyInAnyOrder("部署A", "部署B");
  }
}
