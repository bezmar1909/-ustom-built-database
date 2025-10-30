package ru.open.cu.student;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import ru.open.cu.student.catalog.model.ColumnDefinition;
import ru.open.cu.student.catalog.model.TableDefinition;
import ru.open.cu.student.execution.*;
import ru.open.cu.student.execution.executors.Executor;
import ru.open.cu.student.optimizer.node.PhysicalCreateNode;

import java.util.List;

public class CreateOperationTest {

    @Test
    void createTable_ok() {
        var catalog = new FakeCatalogManager();
        var ops = new FakeOperationManager();
        var factory = new ExecutorFactoryImpl(catalog, ops);
        var engine = new QueryExecutionEngineImpl();

        TableDefinition td = new TableDefinition(0, "users", "USER", "users", 0);
        td.setColumns(List.of(
                new ColumnDefinition(0, "id", 0),
                new ColumnDefinition(0, "name", 1)
        ));

        Executor exec = factory.createExecutor(new PhysicalCreateNode(td));
        var res = engine.execute(exec);

        assertTrue(res.isEmpty());
        assertNotNull(catalog.getTable("users"));
        assertEquals(2, catalog.getTable("users").getColumns().size());
    }

    @Test
    void createTable_duplicate_fails() {
        var catalog = new FakeCatalogManager();
        var ops = new FakeOperationManager();
        var factory = new ExecutorFactoryImpl(catalog, ops);
        var engine = new QueryExecutionEngineImpl();

        TableDefinition td = new TableDefinition(0, "users", "USER", "users", 0);
        td.setColumns(List.of(new ColumnDefinition(0, "id", 0)));
        engine.execute(factory.createExecutor(new PhysicalCreateNode(td)));

        TableDefinition td2 = new TableDefinition(0, "users", "USER", "users", 0);
        td2.setColumns(List.of(new ColumnDefinition(0, "id", 0)));

        assertThrows(IllegalStateException.class,
                () -> engine.execute(factory.createExecutor(new PhysicalCreateNode(td2))));
    }
}
