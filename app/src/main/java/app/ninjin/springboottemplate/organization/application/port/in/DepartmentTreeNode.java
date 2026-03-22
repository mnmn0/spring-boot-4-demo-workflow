package app.ninjin.springboottemplate.organization.application.port.in;

import java.util.List;

public record DepartmentTreeNode(
    Long id, String name, int depth, List<DepartmentTreeNode> children) {}
