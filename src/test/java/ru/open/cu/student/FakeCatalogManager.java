package ru.open.cu.student;

import ru.open.cu.student.catalog.manager.CatalogManager;
import ru.open.cu.student.catalog.model.ColumnDefinition;
import ru.open.cu.student.catalog.model.TableDefinition;

import java.util.*;

public class FakeCatalogManager implements CatalogManager {
    private final Map<String, TableDefinition> tables = new HashMap<>();
    private int tableOid = 1, colOid = 1;

    @Override
    public TableDefinition createTable(String name, List<ColumnDefinition> columns) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("empty name");
        if (tables.containsKey(name)) throw new IllegalStateException("table exists: " + name);
        TableDefinition td = new TableDefinition(tableOid++, name, "USER", name, 0);
        List<ColumnDefinition> cols = new ArrayList<>();
        for (int i = 0; i < columns.size(); i++) {
            ColumnDefinition c = columns.get(i);
            cols.add(new ColumnDefinition(colOid++, 0, c.getTypeOid(), c.getName(), i));
        }
        td.setColumns(cols);
        tables.put(name, td);
        return td;
    }

    @Override public TableDefinition getTable(String tableName) { return tables.get(tableName); }

    @Override
    public ColumnDefinition getColumn(TableDefinition table, String columnName) {
        return table.getColumns().stream()
                .filter(c -> c.getName().equals(columnName))
                .findFirst().orElse(null);
    }

    @Override public List<TableDefinition> listTables() { return new ArrayList<>(tables.values()); }
}
