package ru.open.cu.student.optimizer.node;

import ru.open.cu.student.ast.Expr;

/**
 * Физический узел Filter — фильтрация строк по предикату WHERE.
 * Работает поверх дочернего физического узла (child).
 */
public class PhysicalFilterNode extends PhysicalPlanNode {

    private final PhysicalPlanNode child;
    private final Expr predicate;

    public PhysicalFilterNode(PhysicalPlanNode child, Expr predicate) {
        super("PhysicalFilter");
        if (child == null) throw new IllegalArgumentException("child is null");
        if (predicate == null) throw new IllegalArgumentException("predicate is null");
        this.child = child;
        this.predicate = predicate;
    }

    public PhysicalPlanNode getChild() {
        return child;
    }

    public Expr getPredicate() {
        return predicate;
    }

    @Override
    public String prettyPrint(String indent) {
        StringBuilder sb = new StringBuilder();
        sb.append(indent).append("PhysicalFilter(").append(predicate).append(")\n");
        sb.append(child.prettyPrint(indent + "  "));
        return sb.toString();
    }
}
