package ru.open.cu.student.execution.executors;

import ru.open.cu.student.ast.ColumnRef;
import ru.open.cu.student.ast.TargetEntry;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ProjectExecutor implements Executor {

    private final Executor child;
    private final List<TargetEntry> targetList;
    private final List<String> childSchema;
    private final List<Integer> pickedIndexes;

    public ProjectExecutor(Executor child, List<TargetEntry> targetList, List<String> childSchema) {
        this.child = Objects.requireNonNull(child, "child");
        this.targetList = (targetList == null) ? List.of() : List.copyOf(targetList);
        this.childSchema = (childSchema == null) ? List.of() : List.copyOf(childSchema);
        this.pickedIndexes = new ArrayList<>();

        if (!this.targetList.isEmpty()) {
            for (TargetEntry te : this.targetList) {
                String colName = tryExtractColumnName(te);
                if (colName == null) {
                    throw new UnsupportedOperationException(
                            "Only simple column references are supported in ProjectExecutor at this stage"
                    );
                }
                int idx = childSchema.indexOf(colName);
                if (idx < 0) {
                    throw new IllegalArgumentException("Column not found in child schema: " + colName);
                }
                pickedIndexes.add(idx);
            }
        }
    }

    @Override
    public void open() {
        child.open();
    }

    @Override
    @SuppressWarnings("unchecked")
    public Object next() {
        Object row = child.next();
        if (row == null) return null;

        List<Object> in = (List<Object>) row;

        if (targetList.isEmpty()) {
            return in;
        }

        List<Object> out = new ArrayList<>(pickedIndexes.size());
        for (int i : pickedIndexes) {
            out.add(in.get(i));
        }
        return out;
    }

    @Override
    public void close() {
        child.close();
    }

    private static String tryExtractColumnName(TargetEntry te) {
        if (te == null || te.expr == null) return null;
        if (te.expr instanceof ColumnRef cr) {
            return cr.column;
        }
        return null;
    }
}
