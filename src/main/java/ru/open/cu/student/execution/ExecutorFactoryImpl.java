package ru.open.cu.student.execution;

import ru.open.cu.student.catalog.manager.CatalogManager;
import ru.open.cu.student.catalog.model.ColumnDefinition;
import ru.open.cu.student.catalog.operation.OperationManager;
import ru.open.cu.student.execution.executors.CreateTableExecutor;
import ru.open.cu.student.execution.executors.Executor;
import ru.open.cu.student.execution.executors.FilterExecutor;
import ru.open.cu.student.execution.executors.InsertExecutor;
import ru.open.cu.student.execution.executors.ProjectExecutor;
import ru.open.cu.student.execution.executors.SeqScanExecutor;
import ru.open.cu.student.optimizer.node.PhysicalCreateNode;
import ru.open.cu.student.optimizer.node.PhysicalFilterNode;
import ru.open.cu.student.optimizer.node.PhysicalInsertNode;
import ru.open.cu.student.optimizer.node.PhysicalPlanNode;
import ru.open.cu.student.optimizer.node.PhysicalProjectNode;
import ru.open.cu.student.optimizer.node.PhysicalSeqScanNode;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ExecutorFactoryImpl implements ExecutorFactory {

    private final CatalogManager catalogManager;
    private final OperationManager operationManager;

    public ExecutorFactoryImpl(CatalogManager catalogManager, OperationManager operationManager) {
        this.catalogManager = catalogManager;
        this.operationManager = operationManager;
    }

    @Override
    public Executor createExecutor(PhysicalPlanNode plan) {
        ExecWithSchema ews = build(plan);
        return ews.executor;
    }

    private static final class ExecWithSchema {
        final Executor executor;
        final List<String> schema;
        ExecWithSchema(Executor executor, List<String> schema) {
            this.executor = executor;
            this.schema = (schema == null) ? List.of() : List.copyOf(schema);
        }
    }

    private ExecWithSchema build(PhysicalPlanNode plan) {
        if (plan instanceof PhysicalCreateNode create) {
            return new ExecWithSchema(
                    new CreateTableExecutor(catalogManager, create.getTableDefinition()),
                    List.of()
            );
        }

        if (plan instanceof PhysicalInsertNode insert) {
            return new ExecWithSchema(
                    new InsertExecutor(operationManager, insert.getTableDefinition(), insert.getValues()),
                    List.of()
            );
        }

        if (plan instanceof PhysicalSeqScanNode scan) {
            List<String> schema = scan.getTableDefinition().getColumns()
                    .stream()
                    .sorted(Comparator.comparingInt(ColumnDefinition::getPosition))
                    .map(ColumnDefinition::getName)
                    .toList();

            Executor exec = new SeqScanExecutor(operationManager, scan.getTableDefinition(), schema);
            return new ExecWithSchema(exec, schema);
        }

        if (plan instanceof PhysicalFilterNode filter) {
            ExecWithSchema child = build(filter.getChild());
            Executor exec = new FilterExecutor(child.executor, filter.getPredicate(), child.schema);
            return new ExecWithSchema(exec, child.schema);
        }

        if (plan instanceof PhysicalProjectNode project) {
            ExecWithSchema child = build(project.getChild());
            List<String> outSchema;
            if (project.getTargetList().isEmpty()) {
                outSchema = child.schema;
            } else {
                List<String> tmp = new ArrayList<>(project.getTargetList().size());
                project.getTargetList().forEach(te -> {
                    if (te.alias != null && !te.alias.isBlank()) {
                        tmp.add(te.alias);
                    } else {
                        tmp.add(te.expr != null ? te.expr.toString() : "<expr>");
                    }
                });
                outSchema = List.copyOf(tmp);
            }
            Executor exec = new ProjectExecutor(child.executor, project.getTargetList(), child.schema);
            return new ExecWithSchema(exec, outSchema);
        }

        throw new UnsupportedOperationException("Unsupported physical plan node: " + plan.getClass().getSimpleName());
    }
}
