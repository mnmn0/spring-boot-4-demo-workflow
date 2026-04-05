/**
 * 認証モジュールの公開 API。
 *
 * <p>他モジュールが参照してよい型をこのパッケージに集約する。{@code auth} 配下の他のクラスは モジュール内部実装として扱い、他モジュールから直接参照しない。
 */
@NullMarked
@NamedInterface("api")
package app.ninjin.springboottemplate.auth.api;

import org.jspecify.annotations.NullMarked;
import org.springframework.modulith.NamedInterface;
