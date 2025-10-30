package ru.open.cu.student.optimizer;

import ru.open.cu.student.optimizer.node.PhysicalCreateNode;
import ru.open.cu.student.optimizer.node.PhysicalFilterNode;
import ru.open.cu.student.optimizer.node.PhysicalInsertNode;
import ru.open.cu.student.optimizer.node.PhysicalPlanNode;
import ru.open.cu.student.optimizer.node.PhysicalProjectNode;
import ru.open.cu.student.optimizer.node.PhysicalSeqScanNode;
import ru.open.cu.student.planner.node.CreateTableNode;
import ru.open.cu.student.planner.node.FilterNode;
import ru.open.cu.student.planner.node.InsertNode;
import ru.open.cu.student.planner.node.LogicalPlanNode;
import ru.open.cu.student.planner.node.ProjectNode;
import ru.open.cu.student.planner.node.ScanNode;

public class OptimizerImpl implements Optimizer {

    @Override
    public PhysicalPlanNode optimize(LogicalPlanNode logicalPlan) {
        if (logicalPlan == null) {
            throw new IllegalArgumentException("logicalPlan is null");
        }
        return mapToPhysical(logicalPlan);
    }

    private PhysicalPlanNode mapToPhysical(LogicalPlanNode node) {

        if (node instanceof CreateTableNode ln) {
            return new PhysicalCreateNode(ln.getTableDefinition());
        }

        if (node instanceof InsertNode ln) {
            return new PhysicalInsertNode(ln.getTableDefinition(), ln.getValues());
        }
        if (node instanceof ProjectNode ln) {
            PhysicalPlanNode child = mapToPhysical(ln.getChild());
            return new PhysicalProjectNode(child, ln.getTargetList());
        }

        if (node instanceof FilterNode ln) {
            PhysicalPlanNode child = mapToPhysical(ln.getChild());
            return new PhysicalFilterNode(child, ln.getPredicate());
        }

        if (node instanceof ScanNode ln) {
            return new PhysicalSeqScanNode(ln.getTableDefinition());
        }

        throw new UnsupportedOperationException("Unsupported logical node type: " + node.getClass().getSimpleName()
        );
    }
}
