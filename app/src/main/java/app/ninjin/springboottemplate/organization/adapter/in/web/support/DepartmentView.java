package app.ninjin.springboottemplate.organization.adapter.in.web.support;

import app.ninjin.springboottemplate.organization.application.port.in.dto.DepartmentTreeNode;
import java.util.ArrayList;
import java.util.List;

/** 部署ツリーをフラットなリストとして表示するための DTO。 */
public record DepartmentView(Long id, String name, int depth, boolean hasChildren) {

  public static List<DepartmentView> flatten(List<DepartmentTreeNode> tree) {
    List<DepartmentView> result = new ArrayList<>();
    flattenRecursive(tree, result);
    return result;
  }

  private static void flattenRecursive(
      List<DepartmentTreeNode> nodes, List<DepartmentView> result) {
    for (DepartmentTreeNode node : nodes) {
      result.add(
          new DepartmentView(node.id(), node.name(), node.depth(), !node.children().isEmpty()));
      flattenRecursive(node.children(), result);
    }
  }
}
