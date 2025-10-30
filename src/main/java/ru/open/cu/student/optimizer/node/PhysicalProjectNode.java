package ru.open.cu.student.optimizer.node;

import ru.open.cu.student.ast.TargetEntry;
import java.util.List;

/**
 * Физический узел Project — формирует итоговый SELECT-список.
 * Вызывает выполнение нижнего узла и выбирает указанные колонки/выражения.
 */
public class PhysicalProjectNode extends PhysicalPlanNode {

    private final PhysicalPlanNode child;
    private final List<TargetEntry> targetList; // как есть из логики

    public PhysicalProjectNode(PhysicalPlanNode child, List<TargetEntry> targetList) {
        super("PhysicalProject");
        if (child == null) throw new IllegalArgumentException("child is null");
        this.child = child;
        this.targetList = (targetList == null) ? List.of() : List.copyOf(targetList);
    }

    public PhysicalPlanNode getChild() {
        return child;
    }

    public List<TargetEntry> getTargetList() {
        return targetList;
    }

    @Override
    public String prettyPrint(String indent) {
        String title;
        if (targetList.isEmpty()) {
            title = "PhysicalProject";
        } else {
            String cols = targetList.stream()
                    .map(te -> (te.alias != null && !te.alias.isBlank())
                            ? te.alias
                            : (te.expr != null ? te.expr.toString() : "<expr>"))
                    .reduce((a, b) -> a + ", " + b)
                    .orElse("");
            title = "PhysicalProject(" + cols + ")";
        }
        StringBuilder sb = new StringBuilder();
        sb.append(indent).append(title).append("\n");
        sb.append(child.prettyPrint(indent + "  "));
        return sb.toString();
    }
}