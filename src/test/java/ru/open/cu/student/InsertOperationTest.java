package ru.open.cu.student;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import ru.open.cu.student.ast.AConst;
import ru.open.cu.student.catalog.model.ColumnDefinition;
import ru.open.cu.student.catalog.model.TableDefinition;
import ru.open.cu.student.execution.*;
import ru.open.cu.student.execution.executors.Executor;
import ru.open.cu.student.optimizer.node.PhysicalCreateNode;
import ru.open.cu.student.optimizer.node.PhysicalInsertNode;

import java.util.List;

public class InsertOperationTest {

    @Test
    void insert_ok() {
        var catalog = new FakeCatalogManager();
        var ops = new FakeOperationManager();
        var factory = new ExecutorFactoryImpl(catalog, ops);
        var engine = new QueryExecutionEngineImpl();

        TableDefinition td = new TableDefinition(0, "users", "USER", "users", 0);
        td.setColumns(List.of(new ColumnDefinition(0, "id", 0), new ColumnDefinition(0, "name", 1)));
        engine.execute(factory.createExecutor(new PhysicalCreateNode(td)));
        ops.registerSchema("users", List.of("id", "name"));

        var insert = new PhysicalInsertNode(td, List.of(new AConst(1), new AConst("Alice")));
        Executor exec = factory.createExecutor(insert);
        var res = engine.execute(exec);

        assertTrue(res.isEmpty());
        assertNotNull(ops.select("users", List.of("id", "name")));
    }

    @Test
    void insert_arity_mismatch_fails() {
        var catalog = new FakeCatalogManager();
        var ops = new FakeOperationManager();
        var factory = new ExecutorFactoryImpl(catalog, ops);
        var engine = new QueryExecutionEngineImpl();

        TableDefinition td = new TableDefinition(0, "users", "USER", "users", 0);
        td.setColumns(List.of(new ColumnDefinition(0, "id", 0), new ColumnDefinition(0, "name", 1)));
        engine.execute(factory.createExecutor(new PhysicalCreateNode(td)));
        ops.registerSchema("users", List.of("id", "name"));

        var badInsert = new PhysicalInsertNode(td, List.of(new AConst(1))); // не хватает "name"
        assertThrows(IllegalArgumentException.class,
                () -> engine.execute(factory.createExecutor(badInsert)));
    }
}

