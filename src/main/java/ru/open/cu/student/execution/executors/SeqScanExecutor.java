package ru.open.cu.student.execution.executors;

import ru.open.cu.student.catalog.model.TableDefinition;
import ru.open.cu.student.catalog.operation.OperationManager;
import java.util.List;

/**
 * Исполнитель последовательного сканирования таблицы (полного перебора).
 */
public class SeqScanExecutor implements Executor {

    private final OperationManager operationManager;
    private final TableDefinition tableDefinition;
    private final List<String> columnNames;

    public SeqScanExecutor(OperationManager operationManager,
                           TableDefinition tableDefinition,
                           List<String> columnNames) {
        this.operationManager = operationManager;
        this.tableDefinition = tableDefinition;
        this.columnNames = (columnNames == null) ? List.of() : List.copyOf(columnNames);
    }

    @Override
    public void open() { }

    @Override
    public Object next() {
        return operationManager.select(tableDefinition.getName(), columnNames);
    }

    @Override
    public void close() { }
}
