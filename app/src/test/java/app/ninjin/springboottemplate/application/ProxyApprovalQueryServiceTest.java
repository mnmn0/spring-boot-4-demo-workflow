package app.ninjin.springboottemplate.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

import app.ninjin.springboottemplate.application.application.ProxyApprovalQueryService;
import app.ninjin.springboottemplate.application.application.port.out.ApplicantReferenceRepository;
import app.ninjin.springboottemplate.application.application.port.out.ProxyApprovalRepository;
import app.ninjin.springboottemplate.application.domain.ProxyApproval;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("代理承認クエリサービス")
class ProxyApprovalQueryServiceTest {

  @Mock ProxyApprovalRepository proxyApprovalRepository;
  @Mock ApplicantReferenceRepository applicantReferenceRepository;

  @InjectMocks ProxyApprovalQueryService service;

  private static final OffsetDateTime NOW = OffsetDateTime.now();
  private static final LocalDate START = LocalDate.of(2026, 4, 1);
  private static final LocalDate END = LocalDate.of(2026, 4, 10);

  @Nested
  @DisplayName("一覧表示データ取得")
  class LoadListData {

    @Test
    @DisplayName("代理承認設定一覧とユーザー名マップを含むデータを返すこと")
    void returns_list_data_with_user_names() {
      var pa = new ProxyApproval(1L, 100L, 200L, START, END, NOW, NOW);
      given(proxyApprovalRepository.findByOriginalUserId(100L)).willReturn(List.of(pa));

      var user1 = new ApplicantReferenceRepository.UserReference(100L, "田中太郎", null, null);
      var user2 = new ApplicantReferenceRepository.UserReference(200L, "鈴木花子", null, null);
      var user3 = new ApplicantReferenceRepository.UserReference(300L, "佐藤次郎", null, null);
      given(applicantReferenceRepository.findAllEnabledUsers())
          .willReturn(List.of(user1, user2, user3));

      var result = service.loadListData(100L);

      assertThat(result.proxyApprovals()).hasSize(1);
      assertThat(result.userNames()).containsEntry(100L, "田中太郎");
      assertThat(result.userNames()).containsEntry(200L, "鈴木花子");
      assertThat(result.userNames()).doesNotContainKey(300L);
      assertThat(result.currentUserId()).isEqualTo(100L);
      assertThat(result.users()).hasSize(3);
    }

    @Test
    @DisplayName("代理承認設定がない場合、空のリストと空のマップを返すこと")
    void returns_empty_when_no_proxy_approvals() {
      given(proxyApprovalRepository.findByOriginalUserId(100L)).willReturn(List.of());
      given(applicantReferenceRepository.findAllEnabledUsers()).willReturn(List.of());

      var result = service.loadListData(100L);

      assertThat(result.proxyApprovals()).isEmpty();
      assertThat(result.userNames()).isEmpty();
      assertThat(result.currentUserId()).isEqualTo(100L);
      assertThat(result.users()).isEmpty();
    }
  }
}
