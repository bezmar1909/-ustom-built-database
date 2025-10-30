package ru.open.cu.student.planner.node;

import ru.open.cu.student.ast.Expr;

import java.util.List;

/**
 * Логический узел Filter — фильтрация строк по предикату (WHERE).
 */
public class FilterNode extends LogicalPlanNode {

    private final LogicalPlanNode child;
    private final Expr predicate;

    public FilterNode(LogicalPlanNode child, Expr predicate) {
        super("Filter");
        if (child == null) throw new IllegalArgumentException("child is null");
        if (predicate == null) throw new IllegalArgumentException("predicate is null");

        this.child = child;
        this.predicate = predicate;

        List<String> childSchema = child.getOutputColumns();
        this.outputColumns = (childSchema != null) ? List.copyOf(childSchema) : List.of();
    }

    public LogicalPlanNode getChild() {
        return child;
    }

    public Expr getPredicate() {
        return predicate;
    }

    @Override
    public String prettyPrint(String indent) {
        StringBuilder sb = new StringBuilder();
        sb.append(indent).append("Filter(").append(predicate).append(")\n");
        sb.append(child.prettyPrint(indent + "  "));
        return sb.toString();
    }
}
