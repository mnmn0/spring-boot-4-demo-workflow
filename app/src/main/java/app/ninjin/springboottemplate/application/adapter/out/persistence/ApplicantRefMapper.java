package app.ninjin.springboottemplate.application.adapter.out.persistence;

import app.ninjin.springboottemplate.application.application.port.out.ApplicantReferenceRepository.DepartmentReference;
import app.ninjin.springboottemplate.application.application.port.out.ApplicantReferenceRepository.PositionReference;
import app.ninjin.springboottemplate.application.application.port.out.ApplicantReferenceRepository.UserReference;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.jspecify.annotations.Nullable;

/** ユーザー・部署・役職テーブルの参照用 MyBatis マッパー。 */
@Mapper
interface ApplicantRefMapper {

  @Nullable Long findUserIdByEmail(String email);

  @Nullable UserReference findUserById(Long id);

  @Nullable String findUserNameById(Long id);

  List<UserReference> findUsersByDepartmentId(Long departmentId);

  @Nullable DepartmentReference findDepartmentById(Long id);

  @Nullable PositionReference findPositionById(Long id);

  List<UserReference> findAllEnabledUsers();
}
