package app.ninjin.springboottemplate.master.adapter.in.web.command;

import java.util.List;

/** ルートテンプレートステップ並び替えリクエストのコマンドオブジェクト。 */
public record ReorderRouteTemplateStepsCommand(List<Long> orderedIds) {}
