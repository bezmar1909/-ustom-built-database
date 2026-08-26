package ru.open.cu.student.planner.node;

import ru.open.cu.student.catalog.model.ColumnDefinition;
import ru.open.cu.student.catalog.model.TableDefinition;
import java.util.stream.Collectors;

/**
 * Логический узел SeqScan — полное сканирование таблицы.
 */
public class ScanNode extends LogicalPlanNode {

    private final TableDefinition tableDefinition;

    public ScanNode(TableDefinition tableDefinition) {
        super("SeqScan");
        if (tableDefinition == null) {
            throw new IllegalArgumentException("tableDefinition is null");
        }
        this.tableDefinition = tableDefinition;
        this.outputColumns = tableDefinition.getColumns()
                .stream()
                .sorted((a, b) -> Integer.compare(a.getPosition(), b.getPosition()))
                .map(ColumnDefinition::getName)
                .collect(Collectors.toList());
    }

    public TableDefinition getTableDefinition() {
        return tableDefinition;
    }

    @Override
    public String prettyPrint(String indent) {
        return indent + "SeqScan(" + tableDefinition.getName() + ")\n";
    }
}
