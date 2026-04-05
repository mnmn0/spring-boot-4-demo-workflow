package app.ninjin.springboottemplate.application.adapter.out.persistence;

import org.jspecify.annotations.NullUnmarked;

/** ステータス別件数の行マッピング用レコード。 */
@NullUnmarked
record StatusCountRow(String status, long count) {}
