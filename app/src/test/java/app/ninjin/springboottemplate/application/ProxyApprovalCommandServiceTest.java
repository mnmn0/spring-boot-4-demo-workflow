package app.ninjin.springboottemplate.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

import app.ninjin.springboottemplate.application.application.ProxyApprovalCommandService;
import app.ninjin.springboottemplate.application.application.port.out.ProxyApprovalRepository;
import app.ninjin.springboottemplate.application.domain.CircularProxyException;
import app.ninjin.springboottemplate.application.domain.NotProxyApprovalOwnerException;
import app.ninjin.springboottemplate.application.domain.ProxyApproval;
import app.ninjin.springboottemplate.application.domain.ProxyApprovalNotFoundException;
import app.ninjin.springboottemplate.application.domain.ProxyApprovalOverlapException;
import app.ninjin.springboottemplate.application.domain.SelfProxyException;
import app.ninjin.springboottemplate.auth.api.AuthenticatedUserHolder;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("代理承認コマンドサービス")
class ProxyApprovalCommandServiceTest {

  @Mock ProxyApprovalRepository proxyApprovalRepository;
  @Mock AuthenticatedUserHolder authenticatedUserHolder;

  @InjectMocks ProxyApprovalCommandService service;

  private static final OffsetDateTime NOW = OffsetDateTime.now();
  private static final LocalDate START = LocalDate.of(2026, 4, 1);
  private static final LocalDate END = LocalDate.of(2026, 4, 10);

  @Nested
  @DisplayName("代理承認設定の作成")
  class Create {

    @Test
    @DisplayName("本人が自身の代理承認設定を作成できること")
    void creates_proxy_approval_for_self() {
      given(authenticatedUserHolder.isCurrentUserAdmin()).willReturn(false);
      given(authenticatedUserHolder.getCurrentUserId()).willReturn(100L);
      given(proxyApprovalRepository.existsOverlap(100L, START, END, null)).willReturn(false);
      given(proxyApprovalRepository.existsAsOriginalUser(200L)).willReturn(false);
      given(proxyApprovalRepository.insert(100L, 200L, START, END)).willReturn(1L);
      given(proxyApprovalRepository.findById(1L))
          .willReturn(Optional.of(new ProxyApproval(1L, 100L, 200L, START, END, NOW, NOW)));

      var result = service.create(100L, 200L, START, END);

      assertThat(result.originalUserId()).isEqualTo(100L);
      assertThat(result.proxyUserId()).isEqualTo(200L);
    }

    @Test
    @DisplayName("管理者が他人の代理承認設定を作成できること")
    void admin_creates_proxy_for_others() {
      given(authenticatedUserHolder.isCurrentUserAdmin()).willReturn(true);
      given(proxyApprovalRepository.existsOverlap(100L, START, END, null)).willReturn(false);
      given(proxyApprovalRepository.existsAsOriginalUser(200L)).willReturn(false);
      given(proxyApprovalRepository.insert(100L, 200L, START, END)).willReturn(1L);
      given(proxyApprovalRepository.findById(1L))
          .willReturn(Optional.of(new ProxyApproval(1L, 100L, 200L, START, END, NOW, NOW)));

      var result = service.create(100L, 200L, START, END);

      assertThat(result.originalUserId()).isEqualTo(100L);
    }

    @Test
    @DisplayName("他人の代理承認設定を一般ユーザーが作成しようとすると例外がスローされること")
    void throws_when_creating_for_other_user() {
      given(authenticatedUserHolder.isCurrentUserAdmin()).willReturn(false);
      given(authenticatedUserHolder.getCurrentUserId()).willReturn(999L);

      assertThatThrownBy(() -> service.create(100L, 200L, START, END))
          .isInstanceOf(NotProxyApprovalOwnerException.class);
    }

    @Test
    @DisplayName("自分自身を代理者に設定しようとすると例外がスローされること")
    void throws_when_self_proxy() {
      given(authenticatedUserHolder.isCurrentUserAdmin()).willReturn(false);
      given(authenticatedUserHolder.getCurrentUserId()).willReturn(100L);

      assertThatThrownBy(() -> service.create(100L, 100L, START, END))
          .isInstanceOf(SelfProxyException.class);
    }

    @Test
    @DisplayName("期間が重複する場合、例外がスローされること")
    void throws_when_overlap() {
      given(authenticatedUserHolder.isCurrentUserAdmin()).willReturn(false);
      given(authenticatedUserHolder.getCurrentUserId()).willReturn(100L);
      given(proxyApprovalRepository.existsOverlap(100L, START, END, null)).willReturn(true);

      assertThatThrownBy(() -> service.create(100L, 200L, START, END))
          .isInstanceOf(ProxyApprovalOverlapException.class);
    }

    @Test
    @DisplayName("循環代理の場合、例外がスローされること")
    void throws_when_circular() {
      given(authenticatedUserHolder.isCurrentUserAdmin()).willReturn(false);
      given(authenticatedUserHolder.getCurrentUserId()).willReturn(100L);
      given(proxyApprovalRepository.existsOverlap(100L, START, END, null)).willReturn(false);
      given(proxyApprovalRepository.existsAsOriginalUser(200L)).willReturn(true);

      assertThatThrownBy(() -> service.create(100L, 200L, START, END))
          .isInstanceOf(CircularProxyException.class);
    }
  }

  @Nested
  @DisplayName("代理承認設定の削除")
  class Delete {

    @Test
    @DisplayName("本人が代理承認設定を削除できること")
    void deletes_own_proxy() {
      given(proxyApprovalRepository.findById(1L))
          .willReturn(Optional.of(new ProxyApproval(1L, 100L, 200L, START, END, NOW, NOW)));
      given(authenticatedUserHolder.isCurrentUserAdmin()).willReturn(false);
      given(authenticatedUserHolder.getCurrentUserId()).willReturn(100L);
      given(proxyApprovalRepository.delete(1L)).willReturn(1);

      service.delete(1L);

      then(proxyApprovalRepository).should().delete(1L);
    }

    @Test
    @DisplayName("管理者が他人の代理承認設定を削除できること")
    void admin_deletes_others_proxy() {
      given(proxyApprovalRepository.findById(1L))
          .willReturn(Optional.of(new ProxyApproval(1L, 100L, 200L, START, END, NOW, NOW)));
      given(authenticatedUserHolder.isCurrentUserAdmin()).willReturn(true);
      given(proxyApprovalRepository.delete(1L)).willReturn(1);

      service.delete(1L);

      then(proxyApprovalRepository).should().delete(1L);
    }

    @Test
    @DisplayName("他人の代理承認設定を一般ユーザーが削除しようとすると例外がスローされること")
    void throws_when_not_authorized() {
      given(proxyApprovalRepository.findById(1L))
          .willReturn(Optional.of(new ProxyApproval(1L, 100L, 200L, START, END, NOW, NOW)));
      given(authenticatedUserHolder.isCurrentUserAdmin()).willReturn(false);
      given(authenticatedUserHolder.getCurrentUserId()).willReturn(999L);

      assertThatThrownBy(() -> service.delete(1L))
          .isInstanceOf(NotProxyApprovalOwnerException.class);
    }

    @Test
    @DisplayName("存在しない代理承認設定を削除しようとすると例外がスローされること")
    void throws_when_not_found() {
      given(proxyApprovalRepository.findById(99L)).willReturn(Optional.empty());

      assertThatThrownBy(() -> service.delete(99L))
          .isInstanceOf(ProxyApprovalNotFoundException.class);
    }
  }
}
