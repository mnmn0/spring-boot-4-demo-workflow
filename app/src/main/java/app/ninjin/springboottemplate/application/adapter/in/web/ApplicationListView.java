package app.ninjin.springboottemplate.application.adapter.in.web;

import app.ninjin.springboottemplate.application.application.port.in.ApplicationQueryUseCase.ApplicationPage;
import org.jspecify.annotations.Nullable;

/**
 * 申請一覧画面表示用のViewデータ。
 *
 * @param page 申請一覧のページ
 * @param currentStatus 現在のフィルタステータス文字列
 */
record ApplicationListView(ApplicationPage page, @Nullable String currentStatus) {}
