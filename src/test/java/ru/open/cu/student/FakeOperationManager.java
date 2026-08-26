package ru.open.cu.student;

import ru.open.cu.student.catalog.operation.OperationManager;

import java.util.*;

public class FakeOperationManager implements OperationManager {
    private final Map<String, List<List<Object>>> data = new HashMap<>();
    private final Map<String, Integer> cursor = new HashMap<>();
    private final Map<String, List<String>> schemas = new HashMap<>();

    public void registerSchema(String table, List<String> columnNames) {
        schemas.put(table, List.copyOf(columnNames));
        data.putIfAbsent(table, new ArrayList<>());
        cursor.put(table, 0);
    }

    @Override
    public void insert(String tableName, List<Object> values) {
        List<String> schema = schemas.get(tableName);
        if (schema == null) throw new IllegalStateException("unknown table " + tableName);
        if (values.size() != schema.size())
            throw new IllegalArgumentException("arity mismatch: expected " + schema.size() + " got " + values.size());
        data.computeIfAbsent(tableName, t -> new ArrayList<>()).add(new ArrayList<>(values));
    }

    @Override
    public List<Object> select(String tableName, List<String> columnNames) {
        List<List<Object>> rows = data.getOrDefault(tableName, List.of());
        int i = cursor.merge(tableName, 0, Integer::sum);
        if (i >= rows.size()) return null;
        cursor.put(tableName, i + 1);

        List<String> schema = schemas.get(tableName);
        if (schema == null || columnNames == null || columnNames.isEmpty()) {
            return rows.get(i);
        }
        List<Object> row = rows.get(i);
        List<Object> out = new ArrayList<>(columnNames.size());
        for (String col : columnNames) {
            int idx = schema.indexOf(col);
            if (idx < 0) throw new IllegalArgumentException("unknown column: " + col);
            out.add(row.get(idx));
        }
        return out;
    }
}
