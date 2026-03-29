package app.ninjin.springboottemplate.master.adapter.in.web;

import jakarta.validation.constraints.NotNull;
import java.util.List;

/** フォームフィールド並び替えリクエストのコマンドオブジェクト。 */
record ReorderFormFieldsCommand(@NotNull List<Long> orderedIds) {}
