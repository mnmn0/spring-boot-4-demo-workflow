package app.ninjin.springboottemplate.application.application;

import app.ninjin.springboottemplate.application.application.port.out.ApplicantReferenceRepository;
import app.ninjin.springboottemplate.application.application.port.out.ApplicantReferenceRepository.DepartmentReference;
import app.ninjin.springboottemplate.application.application.port.out.ApplicantReferenceRepository.PositionReference;
import app.ninjin.springboottemplate.application.application.port.out.ApplicantReferenceRepository.UserReference;
import app.ninjin.springboottemplate.application.application.port.out.RouteTemplateReferenceRepository.RouteTemplateStepReference;
import app.ninjin.springboottemplate.application.domain.ApprovalStepStatus;
import app.ninjin.springboottemplate.application.domain.ApprovalStepType;
import app.ninjin.springboottemplate.application.domain.ResolvedStep;
import app.ninjin.springboottemplate.application.domain.RouteResolutionFailedException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

/**
 * ルートテンプレートから実際の承認ステップを解決するサービス。
 *
 * <p>テンプレートステップの動的種別（APPLICANT_MANAGER 等）を実ユーザーに解決し、 条件分岐を評価してスキップ判定を行う。
 */
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class RouteResolutionService {

  private final ApplicantReferenceRepository applicantReferenceRepository;
  private final JsonMapper jsonMapper;

  /**
   * ルートテンプレートステップを実際の承認ステップに解決する。
   *
   * @param templateSteps ルートテンプレートステップ一覧（step_order 昇順）
   * @param formValuesByFieldName フォーム入力値（フィールド名 → 値）
   * @param applicant 申請者のユーザー参照
   * @return 解決済みステップ一覧
   * @throws RouteResolutionFailedException 動的ステップの担当者を解決できない場合
   */
  public List<ResolvedStep> resolve(
      List<RouteTemplateStepReference> templateSteps,
      Map<String, String> formValuesByFieldName,
      UserReference applicant) {

    List<ResolvedStep> resolved = new ArrayList<>();

    for (RouteTemplateStepReference step : templateSteps) {
      ApprovalStepType approvalType = ApprovalStepType.valueOf(step.approvalType());

      if (isConditionFalse(step.conditionJson(), formValuesByFieldName)) {
        resolved.add(
            new ResolvedStep(step.stepOrder(), 0L, approvalType, ApprovalStepStatus.SKIPPED));
        continue;
      }

      long assigneeId = resolveAssignee(step, applicant);
      resolved.add(
          new ResolvedStep(step.stepOrder(), assigneeId, approvalType, ApprovalStepStatus.WAITING));
    }

    setFirstNonSkippedAsCurrent(resolved);
    return resolved;
  }

  private long resolveAssignee(RouteTemplateStepReference step, UserReference applicant) {
    return switch (step.stepType()) {
      case "SPECIFIC_USER" -> resolveSpecificUser(step);
      case "SPECIFIC_ROLE" -> resolveSpecificRole(step, applicant);
      case "APPLICANT_MANAGER" -> resolveApplicantManager(step, applicant);
      case "DEPARTMENT_MANAGER" -> resolveDepartmentManager(step, applicant);
      case "UPPER_DEPARTMENT_MANAGER" -> resolveUpperDepartmentManager(step, applicant);
      default -> throw new RouteResolutionFailedException(step.stepOrder(), step.stepType());
    };
  }

  private long resolveSpecificUser(RouteTemplateStepReference step) {
    Long userId = step.assigneeUserId();
    if (userId == null) {
      throw new RouteResolutionFailedException(step.stepOrder(), step.stepType());
    }
    return userId;
  }

  private long resolveSpecificRole(RouteTemplateStepReference step, UserReference applicant) {
    Long positionId = step.assigneePositionId();
    if (positionId == null || applicant.departmentId() == null) {
      throw new RouteResolutionFailedException(step.stepOrder(), step.stepType());
    }
    List<UserReference> deptUsers =
        applicantReferenceRepository.findUsersByDepartmentId(applicant.departmentId());
    return deptUsers.stream()
        .filter(u -> positionId.equals(u.positionId()))
        .map(UserReference::id)
        .findFirst()
        .orElseThrow(() -> new RouteResolutionFailedException(step.stepOrder(), step.stepType()));
  }

  private long resolveApplicantManager(RouteTemplateStepReference step, UserReference applicant) {
    if (applicant.departmentId() == null || applicant.positionId() == null) {
      throw new RouteResolutionFailedException(step.stepOrder(), step.stepType());
    }
    int applicantLevel =
        applicantReferenceRepository
            .findPositionById(applicant.positionId())
            .map(PositionReference::level)
            .orElseThrow(
                () -> new RouteResolutionFailedException(step.stepOrder(), step.stepType()));

    List<UserReference> deptUsers =
        applicantReferenceRepository.findUsersByDepartmentId(applicant.departmentId());

    return deptUsers.stream()
        .filter(u -> u.positionId() != null && !u.id().equals(applicant.id()))
        .map(
            u -> {
              int level =
                  applicantReferenceRepository
                      .findPositionById(u.positionId())
                      .map(PositionReference::level)
                      .orElse(0);
              return Map.entry(u.id(), level);
            })
        .filter(entry -> entry.getValue() > applicantLevel)
        .min(Comparator.comparingInt(Map.Entry::getValue))
        .map(Map.Entry::getKey)
        .orElseThrow(() -> new RouteResolutionFailedException(step.stepOrder(), step.stepType()));
  }

  private long resolveDepartmentManager(RouteTemplateStepReference step, UserReference applicant) {
    if (applicant.departmentId() == null) {
      throw new RouteResolutionFailedException(step.stepOrder(), step.stepType());
    }
    return findHighestPositionUser(applicant.departmentId(), step);
  }

  private long resolveUpperDepartmentManager(
      RouteTemplateStepReference step, UserReference applicant) {
    if (applicant.departmentId() == null) {
      throw new RouteResolutionFailedException(step.stepOrder(), step.stepType());
    }
    DepartmentReference dept =
        applicantReferenceRepository
            .findDepartmentById(applicant.departmentId())
            .orElseThrow(
                () -> new RouteResolutionFailedException(step.stepOrder(), step.stepType()));
    if (dept.parentDepartmentId() == null) {
      throw new RouteResolutionFailedException(step.stepOrder(), step.stepType());
    }
    return findHighestPositionUser(dept.parentDepartmentId(), step);
  }

  private long findHighestPositionUser(Long departmentId, RouteTemplateStepReference step) {
    List<UserReference> deptUsers =
        applicantReferenceRepository.findUsersByDepartmentId(departmentId);
    return deptUsers.stream()
        .filter(u -> u.positionId() != null)
        .map(
            u -> {
              int level =
                  applicantReferenceRepository
                      .findPositionById(u.positionId())
                      .map(PositionReference::level)
                      .orElse(0);
              return Map.entry(u.id(), level);
            })
        .max(Comparator.comparingInt(Map.Entry::getValue))
        .map(Map.Entry::getKey)
        .orElseThrow(() -> new RouteResolutionFailedException(step.stepOrder(), step.stepType()));
  }

  private boolean isConditionFalse(@Nullable String conditionJson, Map<String, String> formValues) {
    if (conditionJson == null || conditionJson.isBlank()) {
      return false;
    }
    StepConditionDto condition = jsonMapper.readValue(conditionJson, StepConditionDto.class);
    String actualValue = formValues.getOrDefault(condition.fieldName(), "");
    return !evaluateCondition(actualValue, condition.operator(), condition.value());
  }

  private boolean evaluateCondition(String actualValue, String operator, String expectedValue) {
    return switch (operator) {
      case "==" -> actualValue.equals(expectedValue);
      case "!=" -> !actualValue.equals(expectedValue);
      case ">", ">=", "<", "<=" -> compareNumeric(actualValue, operator, expectedValue);
      default -> false;
    };
  }

  private boolean compareNumeric(String actual, String operator, String expected) {
    try {
      double a = Double.parseDouble(actual);
      double e = Double.parseDouble(expected);
      return switch (operator) {
        case ">" -> a > e;
        case ">=" -> a >= e;
        case "<" -> a < e;
        case "<=" -> a <= e;
        default -> false;
      };
    } catch (NumberFormatException ex) {
      int cmp = actual.compareTo(expected);
      return switch (operator) {
        case ">" -> cmp > 0;
        case ">=" -> cmp >= 0;
        case "<" -> cmp < 0;
        case "<=" -> cmp <= 0;
        default -> false;
      };
    }
  }

  private void setFirstNonSkippedAsCurrent(List<ResolvedStep> steps) {
    for (int i = 0; i < steps.size(); i++) {
      ResolvedStep step = steps.get(i);
      if (step.initialStatus() != ApprovalStepStatus.SKIPPED) {
        steps.set(
            i,
            new ResolvedStep(
                step.stepOrder(),
                step.assigneeId(),
                step.approvalType(),
                ApprovalStepStatus.CURRENT));
        return;
      }
    }
  }

  /** 条件分岐 JSON のデシリアライズ用内部レコード。 */
  record StepConditionDto(String fieldName, String operator, String value) {}
}
