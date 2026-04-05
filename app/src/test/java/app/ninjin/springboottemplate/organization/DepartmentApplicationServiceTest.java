package app.ninjin.springboottemplate.organization;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

import app.ninjin.springboottemplate.organization.application.DepartmentApplicationService;
import app.ninjin.springboottemplate.organization.application.port.in.dto.DepartmentDto;
import app.ninjin.springboottemplate.organization.application.port.out.DepartmentRepository;
import app.ninjin.springboottemplate.organization.domain.CircularReferenceException;
import app.ninjin.springboottemplate.organization.domain.Department;
import app.ninjin.springboottemplate.organization.domain.DepartmentNotFoundException;
import app.ninjin.springboottemplate.organization.domain.HasChildDepartmentsException;
import app.ninjin.springboottemplate.organization.domain.MaxDepthExceededException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DepartmentApplicationServiceTest {

  @Mock DepartmentRepository departmentRepository;

  @InjectMocks DepartmentApplicationService departmentService;

  private static final OffsetDateTime NOW = OffsetDateTime.now();

  private Department dept(Long id, String name, Long parentId, String path) {
    return new Department(id, name, parentId, path, NOW, NOW);
  }

  @Nested
  @DisplayName("findAll")
  class FindAll {
    @Test
    @DisplayName("全件取得でリポジトリの結果を DTO に変換して返すこと")
    void returns_all_departments() {
      var departments = List.of(dept(1L, "本社", null, "/1/"));
      given(departmentRepository.findAll()).willReturn(departments);

      var result = departmentService.findAll();

      assertThat(result).hasSize(1);
      assertThat(result.getFirst().name()).isEqualTo("本社");
      assertThat(result.getFirst()).isInstanceOf(DepartmentDto.class);
    }
  }

  @Nested
  @DisplayName("findById")
  class FindById {
    @Test
    @DisplayName("存在するIDで DTO に変換して Optional に包んで返すこと")
    void returns_department_when_found() {
      var department = dept(1L, "本社", null, "/1/");
      given(departmentRepository.findById(1L)).willReturn(Optional.of(department));

      var result = departmentService.findById(1L);

      assertThat(result).isPresent();
      assertThat(result.get().name()).isEqualTo("本社");
      assertThat(result.get()).isInstanceOf(DepartmentDto.class);
    }

    @Test
    @DisplayName("存在しないIDで空のOptionalを返すこと")
    void returns_empty_when_not_found() {
      given(departmentRepository.findById(99L)).willReturn(Optional.empty());

      assertThat(departmentService.findById(99L)).isEmpty();
    }
  }

  @Nested
  @DisplayName("create")
  class Create {
    @Test
    @DisplayName("ルート部署を作成できること")
    void creates_root_department() {
      given(departmentRepository.insert("本社", null, "/")).willReturn(1L);
      var created = dept(1L, "本社", null, "/1/");
      given(departmentRepository.findById(1L)).willReturn(Optional.of(created));

      var result = departmentService.create("本社", null);

      assertThat(result.name()).isEqualTo("本社");
      then(departmentRepository).should().update(1L, "本社", null, "/1/");
    }

    @Test
    @DisplayName("親部署を指定して子部署を作成できること")
    void creates_child_department() {
      var parent = dept(1L, "本社", null, "/1/");
      given(departmentRepository.findById(1L)).willReturn(Optional.of(parent));
      given(departmentRepository.insert("営業部", 1L, "/")).willReturn(2L);
      var created = dept(2L, "営業部", 1L, "/1/2/");
      given(departmentRepository.findById(2L)).willReturn(Optional.of(created));

      var result = departmentService.create("営業部", 1L);

      assertThat(result.name()).isEqualTo("営業部");
      then(departmentRepository).should().update(2L, "営業部", 1L, "/1/2/");
    }

    @Test
    @DisplayName("存在しない親部署を指定した場合、例外が発生すること")
    void throws_when_parent_not_found() {
      given(departmentRepository.findById(99L)).willReturn(Optional.empty());

      assertThatThrownBy(() -> departmentService.create("営業部", 99L))
          .isInstanceOf(DepartmentNotFoundException.class);
    }

    @Test
    @DisplayName("階層が10を超える場合、例外が発生すること")
    void throws_when_max_depth_exceeded() {
      // depth 10 の部署を親に指定
      var deepParent = dept(10L, "深い部署", 9L, "/1/2/3/4/5/6/7/8/9/10/");
      given(departmentRepository.findById(10L)).willReturn(Optional.of(deepParent));

      assertThatThrownBy(() -> departmentService.create("子", 10L))
          .isInstanceOf(MaxDepthExceededException.class);
    }
  }

  @Nested
  @DisplayName("update")
  class Update {
    @Test
    @DisplayName("部署名を更新できること")
    void updates_department_name() {
      var existing = dept(1L, "旧名", null, "/1/");
      given(departmentRepository.findById(1L)).willReturn(Optional.of(existing));
      var updated = dept(1L, "新名", null, "/1/");
      // findById is called twice: first to get existing, then to return updated
      given(departmentRepository.findById(1L))
          .willReturn(Optional.of(existing))
          .willReturn(Optional.of(updated));

      var result = departmentService.update(1L, "新名", null);

      assertThat(result.name()).isEqualTo("新名");
    }

    @Test
    @DisplayName("存在しない部署を更新しようとすると例外が発生すること")
    void throws_when_department_not_found() {
      given(departmentRepository.findById(99L)).willReturn(Optional.empty());

      assertThatThrownBy(() -> departmentService.update(99L, "名前", null))
          .isInstanceOf(DepartmentNotFoundException.class);
    }

    @Test
    @DisplayName("循環参照になる親部署変更は例外が発生すること")
    void throws_when_circular_reference_detected() {
      var parent = dept(1L, "親", null, "/1/");
      var child = dept(2L, "子", 1L, "/1/2/");
      given(departmentRepository.findById(1L)).willReturn(Optional.of(parent));
      given(departmentRepository.findById(2L)).willReturn(Optional.of(child));

      // 親(1)の親を子(2)に変更 → 循環参照
      assertThatThrownBy(() -> departmentService.update(1L, "親", 2L))
          .isInstanceOf(CircularReferenceException.class);
    }

    @Test
    @DisplayName("親部署変更で子孫のパスも更新されること")
    void updates_descendant_paths_when_parent_changes() {
      var dept1 = dept(1L, "部署A", null, "/1/");
      var dept2 = dept(2L, "部署B", null, "/2/");
      var dept3 = dept(3L, "子", 1L, "/1/3/");
      given(departmentRepository.findById(3L)).willReturn(Optional.of(dept3));
      given(departmentRepository.findById(2L)).willReturn(Optional.of(dept2));
      var movedDept = dept(3L, "子", 2L, "/2/3/");
      given(departmentRepository.findById(3L))
          .willReturn(Optional.of(dept3))
          .willReturn(Optional.of(movedDept));

      departmentService.update(3L, "子", 2L);

      then(departmentRepository).should().updateDescendantPaths("/1/3/", "/2/3/");
    }
  }

  @Nested
  @DisplayName("delete")
  class Delete {
    @Test
    @DisplayName("子部署がない部署を削除できること")
    void deletes_department_without_children() {
      given(departmentRepository.findById(1L)).willReturn(Optional.of(dept(1L, "部署", null, "/1/")));
      given(departmentRepository.hasChildren(1L)).willReturn(false);

      departmentService.delete(1L);

      then(departmentRepository).should().delete(1L);
    }

    @Test
    @DisplayName("子部署がある部署を削除しようとすると例外が発生すること")
    void throws_when_department_has_children() {
      given(departmentRepository.findById(1L)).willReturn(Optional.of(dept(1L, "部署", null, "/1/")));
      given(departmentRepository.hasChildren(1L)).willReturn(true);

      assertThatThrownBy(() -> departmentService.delete(1L))
          .isInstanceOf(HasChildDepartmentsException.class);
      then(departmentRepository).should(never()).delete(any());
    }

    @Test
    @DisplayName("存在しない部署を削除しようとすると例外が発生すること")
    void throws_when_department_not_found() {
      given(departmentRepository.findById(99L)).willReturn(Optional.empty());

      assertThatThrownBy(() -> departmentService.delete(99L))
          .isInstanceOf(DepartmentNotFoundException.class);
    }
  }

  @Nested
  @DisplayName("getTree")
  class GetTree {
    @Test
    @DisplayName("フラットな部署リストからツリーを構築できること")
    void builds_tree_from_flat_list() {
      var depts =
          List.of(
              dept(1L, "本社", null, "/1/"),
              dept(2L, "営業部", 1L, "/1/2/"),
              dept(3L, "開発部", 1L, "/1/3/"),
              dept(4L, "営業1課", 2L, "/1/2/4/"));
      given(departmentRepository.findAll()).willReturn(depts);

      var tree = departmentService.getTree();

      assertThat(tree).hasSize(1);
      assertThat(tree.getFirst().name()).isEqualTo("本社");
      assertThat(tree.getFirst().children()).hasSize(2);
    }
  }

  @Nested
  @DisplayName("getAncestors")
  class GetAncestors {
    @Test
    @DisplayName("祖先部署を DTO に変換してルートから順に返すこと")
    void returns_ancestors_from_root() {
      var child = dept(3L, "営業1課", 2L, "/1/2/3/");
      given(departmentRepository.findById(3L)).willReturn(Optional.of(child));
      var ancestors = List.of(dept(1L, "本社", null, "/1/"), dept(2L, "営業部", 1L, "/1/2/"));
      given(departmentRepository.findByIds(List.of(1L, 2L))).willReturn(ancestors);

      var result = departmentService.getAncestors(3L);

      assertThat(result).hasSize(2);
      assertThat(result.get(0).name()).isEqualTo("本社");
      assertThat(result.get(1).name()).isEqualTo("営業部");
      assertThat(result.getFirst()).isInstanceOf(DepartmentDto.class);
    }

    @Test
    @DisplayName("ルート部署の祖先は空リストであること")
    void returns_empty_for_root() {
      var root = dept(1L, "本社", null, "/1/");
      given(departmentRepository.findById(1L)).willReturn(Optional.of(root));

      var result = departmentService.getAncestors(1L);

      assertThat(result).isEmpty();
    }
  }
}
