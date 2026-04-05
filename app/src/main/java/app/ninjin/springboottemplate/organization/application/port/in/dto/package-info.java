/**
 * {@code organization} モジュールの公開 DTO。
 *
 * <p>他モジュールが参照してよい入出力 DTO をこのパッケージに集約する。ドメイン型を直接公開しないための境界として機能する。
 */
@NullMarked
@NamedInterface("api")
package app.ninjin.springboottemplate.organization.application.port.in.dto;

import org.jspecify.annotations.NullMarked;
import org.springframework.modulith.NamedInterface;
