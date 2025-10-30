package ru.open.cu.student.planner.node;

import ru.open.cu.student.ast.TargetEntry;

import java.util.ArrayList;
import java.util.List;

/**
 * Логический узел Project — выборка указанных колонок/выражений из результата нижнего узла (SELECT list).
 */
public class ProjectNode extends LogicalPlanNode {

    private final LogicalPlanNode child;
    private final List<TargetEntry> targetList;

    public ProjectNode(LogicalPlanNode child, List<TargetEntry> targetList) {
        super("Project");
        if (child == null) throw new IllegalArgumentException("child is null");
        if (targetList == null) throw new IllegalArgumentException("targetList is null");

        this.child = child;
        this.targetList = List.copyOf(targetList);

        this.outputColumns = deriveOutputSchema(child.getOutputColumns(), this.targetList);
    }

    private static List<String> deriveOutputSchema(List<String> childSchema, List<TargetEntry> targets) {
        if (targets.isEmpty()) {
            return (childSchema != null) ? List.copyOf(childSchema) : List.of();
        }

        boolean looksLikeStar =
                targets.size() == 1 &&
                        (targets.get(0).alias != null && targets.get(0).alias.equals("*")
                                || (targets.get(0).expr == null && "*".equals(targets.get(0).resultType)));

        if (looksLikeStar) {
            return (childSchema != null) ? List.copyOf(childSchema) : List.of();
        }

        List<String> out = new ArrayList<>(targets.size());
        for (TargetEntry te : targets) {
            if (te.alias != null && !te.alias.isBlank()) {
                out.add(te.alias);
            } else if (te.expr != null) {
                out.add(te.expr.toString());
            } else {
                out.add("<expr>");
            }
        }
        return out;
    }

    public LogicalPlanNode getChild() {
        return child;
    }

    public List<TargetEntry> getTargetList() {
        return targetList;
    }

    @Override
    public String prettyPrint(String indent) {
        String title = outputColumns == null || outputColumns.isEmpty()
                ? "Project"
                : "Project(" + String.join(", ", outputColumns) + ")";
        StringBuilder sb = new StringBuilder();
        sb.append(indent).append(title).append("\n");
        sb.append(child.prettyPrint(indent + "  "));
        return sb.toString();
    }
}
