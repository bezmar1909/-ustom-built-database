package ru.open.cu.student;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import ru.open.cu.student.ast.*;
import ru.open.cu.student.ast.AExpr.Op;
import ru.open.cu.student.catalog.model.ColumnDefinition;
import ru.open.cu.student.catalog.model.TableDefinition;
import ru.open.cu.student.execution.*;
import ru.open.cu.student.execution.executors.Executor;
import ru.open.cu.student.optimizer.node.*;

import java.util.List;

public class SelectOperationTest {

    @Test
    void select_with_where_and_project_ok() {
        var catalog = new FakeCatalogManager();
        var ops = new FakeOperationManager();
        var factory = new ExecutorFactoryImpl(catalog, ops);
        var engine = new QueryExecutionEngineImpl();

        TableDefinition td = new TableDefinition(0, "users", "USER", "users", 0);
        td.setColumns(List.of(new ColumnDefinition(0, "id", 0), new ColumnDefinition(0, "name", 1)));
        engine.execute(factory.createExecutor(new PhysicalCreateNode(td)));
        ops.registerSchema("users", List.of("id", "name"));

        engine.execute(factory.createExecutor(new PhysicalInsertNode(td, List.of(new AConst(1),  new AConst("Alice")))));
        engine.execute(factory.createExecutor(new PhysicalInsertNode(td, List.of(new AConst(5),  new AConst("Bob")))));
        engine.execute(factory.createExecutor(new PhysicalInsertNode(td, List.of(new AConst(15), new AConst("Carol")))));

        PhysicalPlanNode plan =
                new PhysicalProjectNode(
                        new PhysicalFilterNode(
                                new PhysicalSeqScanNode(td),
                                new AExpr(Op.GT, new ColumnRef("id"), new AConst(10))
                        ),
                        List.of(new TargetEntry(new ColumnRef("name"), "name"))
                );

        Executor exec = factory.createExecutor(plan);
        var result = new QueryExecutionEngineImpl().execute(exec);

        assertEquals(1, result.size());
        @SuppressWarnings("unchecked")
        List<Object> row = (List<Object>) result.get(0);
        assertEquals(List.of("Carol"), row);
    }

    @Test
    void select_unknown_project_column_fails() {
        var catalog = new FakeCatalogManager();
        var ops = new FakeOperationManager();
        var factory = new ExecutorFactoryImpl(catalog, ops);

        TableDefinition td = new TableDefinition(0, "users", "USER", "users", 0);
        td.setColumns(List.of(new ColumnDefinition(0, "id", 0), new ColumnDefinition(0, "name", 1)));
        new QueryExecutionEngineImpl().execute(factory.createExecutor(new PhysicalCreateNode(td)));
        ops.registerSchema("users", List.of("id", "name"));

        PhysicalPlanNode bad =
                new PhysicalProjectNode(
                        new PhysicalSeqScanNode(td),
                        List.of(new TargetEntry(new ColumnRef("unknown_col"), null))
                );

        assertThrows(IllegalArgumentException.class, () -> factory.createExecutor(bad));
    }
}
