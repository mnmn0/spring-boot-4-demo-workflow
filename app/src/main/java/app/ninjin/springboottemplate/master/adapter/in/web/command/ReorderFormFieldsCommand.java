package app.ninjin.springboottemplate.master.adapter.in.web.command;

import jakarta.validation.constraints.NotNull;
import java.util.List;

/** フォームフィールド並び替えリクエストのコマンドオブジェクト。 */
public record ReorderFormFieldsCommand(@NotNull List<Long> orderedIds) {}
