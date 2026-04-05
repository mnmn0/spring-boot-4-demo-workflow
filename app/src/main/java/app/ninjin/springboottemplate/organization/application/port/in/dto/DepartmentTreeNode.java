package app.ninjin.springboottemplate.organization.application.port.in.dto;

import java.util.List;

/** 部署ツリーのノードを表すレコード。子ノードを再帰的に保持する。 */
public record DepartmentTreeNode(
    Long id, String name, int depth, List<DepartmentTreeNode> children) {

  public DepartmentTreeNode {
    children = List.copyOf(children);
  }
}
