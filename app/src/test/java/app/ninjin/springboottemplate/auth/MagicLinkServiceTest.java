package app.ninjin.springboottemplate.auth;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.never;

import java.time.OffsetDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.MessageSource;

@ExtendWith(MockitoExtension.class)
class MagicLinkServiceTest {

  @Mock MagicLinkTokenMapper magicLinkTokenMapper;
  @Mock AuthUserMapper authUserMapper;
  @Mock SesEmailSender sesEmailSender;
  @Mock MagicLinkProperties properties;
  @Mock MessageSource messageSource;

  @InjectMocks MagicLinkService magicLinkService;

  @Nested
  @DisplayName("requestMagicLink")
  class RequestMagicLink {

    @Test
    @DisplayName("存在しないメールアドレスの場合、何もしないこと")
    void does_nothing_when_email_not_found() {
      given(authUserMapper.findByEmail("unknown@example.com")).willReturn(null);

      magicLinkService.requestMagicLink("unknown@example.com");

      then(magicLinkTokenMapper).should(never()).insert(anyString(), anyString(), any());
      then(sesEmailSender).should(never()).sendMagicLink(anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("無効なユーザーの場合、何もしないこと")
    void does_nothing_when_user_disabled() {
      given(authUserMapper.findByEmail("disabled@example.com"))
          .willReturn(new AuthUser(1L, "disabled@example.com", "USER", false));

      magicLinkService.requestMagicLink("disabled@example.com");

      then(magicLinkTokenMapper).should(never()).insert(anyString(), anyString(), any());
      then(sesEmailSender).should(never()).sendMagicLink(anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("有効なユーザーの場合、既存トークンを無効化しトークンを発行してメール送信すること")
    void issues_token_and_sends_email_for_valid_user() {
      given(authUserMapper.findByEmail("user@example.com"))
          .willReturn(new AuthUser(1L, "user@example.com", "USER", true));
      given(properties.baseUrl()).willReturn("http://localhost:8080");
      given(messageSource.getMessage(eq("magicLink.emailSubject"), any(), any()))
          .willReturn("ログインリンク");

      magicLinkService.requestMagicLink("user@example.com");

      then(magicLinkTokenMapper).should().invalidateByEmail("user@example.com");
      then(magicLinkTokenMapper).should().insert(eq("user@example.com"), anyString(), any());
      then(sesEmailSender).should().sendMagicLink(eq("user@example.com"), anyString(), anyString());
    }

    @Test
    @DisplayName("SES送信失敗時も例外を投げないこと")
    void swallows_ses_exception() {
      given(authUserMapper.findByEmail("user@example.com"))
          .willReturn(new AuthUser(1L, "user@example.com", "USER", true));
      given(properties.baseUrl()).willReturn("http://localhost:8080");
      given(messageSource.getMessage(eq("magicLink.emailSubject"), any(), any()))
          .willReturn("ログインリンク");
      willThrow(new RuntimeException("SES error"))
          .given(sesEmailSender)
          .sendMagicLink(anyString(), anyString(), anyString());

      // should not throw
      magicLinkService.requestMagicLink("user@example.com");
    }
  }

  @Nested
  @DisplayName("verifyToken")
  class VerifyToken {

    @Test
    @DisplayName("トークンが消費できない場合、InvalidTokenExceptionをスローすること")
    void throws_when_token_not_consumed() {
      given(magicLinkTokenMapper.consumeToken(anyString())).willReturn(0);

      assertThatThrownBy(() -> magicLinkService.verifyToken("invalid-token"))
          .isInstanceOf(InvalidTokenException.class);
    }

    @Test
    @DisplayName("消費後にユーザーが見つからない場合、InvalidTokenExceptionをスローすること")
    void throws_when_user_not_found_after_consumption() {
      given(magicLinkTokenMapper.consumeToken(anyString())).willReturn(1);
      given(magicLinkTokenMapper.findByTokenHash(anyString()))
          .willReturn(
              new MagicLinkToken(
                  1L,
                  "gone@example.com",
                  "hash",
                  OffsetDateTime.now().plusMinutes(15),
                  OffsetDateTime.now(),
                  OffsetDateTime.now()));
      given(authUserMapper.findByEmail("gone@example.com")).willReturn(null);

      assertThatThrownBy(() -> magicLinkService.verifyToken("some-token"))
          .isInstanceOf(InvalidTokenException.class);
    }

    @Test
    @DisplayName("有効なトークンの場合、AuthUserを返すこと")
    void returns_auth_user_for_valid_token() {
      given(magicLinkTokenMapper.consumeToken(anyString())).willReturn(1);
      given(magicLinkTokenMapper.findByTokenHash(anyString()))
          .willReturn(
              new MagicLinkToken(
                  1L,
                  "user@example.com",
                  "hash",
                  OffsetDateTime.now().plusMinutes(15),
                  OffsetDateTime.now(),
                  OffsetDateTime.now()));
      given(authUserMapper.findByEmail("user@example.com"))
          .willReturn(new AuthUser(1L, "user@example.com", "USER", true));

      var result = magicLinkService.verifyToken("valid-token");

      org.assertj.core.api.Assertions.assertThat(result.email()).isEqualTo("user@example.com");
    }
  }
}
