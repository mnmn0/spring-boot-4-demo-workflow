package app.ninjin.springboottemplate.master.adapter.in.web;

import java.util.List;

/** ルートテンプレートステップ並び替えリクエストのコマンドオブジェクト。 */
record ReorderRouteTemplateStepsCommand(List<Long> orderedIds) {}
