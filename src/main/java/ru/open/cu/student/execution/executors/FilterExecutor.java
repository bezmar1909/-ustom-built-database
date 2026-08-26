package ru.open.cu.student.execution.executors;

import ru.open.cu.student.ast.AConst;
import ru.open.cu.student.ast.AExpr;
import ru.open.cu.student.ast.ColumnRef;
import ru.open.cu.student.ast.Expr;

import java.util.List;
import java.util.Objects;

public class FilterExecutor implements Executor {

    private final Executor child;
    private final Expr predicate;
    private final List<String> schema;

    public FilterExecutor(Executor child, Expr predicate, List<String> schema) {
        this.child = Objects.requireNonNull(child, "child");
        this.predicate = predicate;
        this.schema = (schema == null) ? List.of() : List.copyOf(schema);
    }

    @Override
    public void open() {
        child.open();
    }

    @Override
    @SuppressWarnings("unchecked")
    public Object next() {
        Object row;
        while ((row = child.next()) != null) {
            List<Object> list = (List<Object>) row;
            if (evaluateRow(predicate, schema, list)) {
                return list;
            }
        }
        return null;
    }

    @Override
    public void close() {
        child.close();
    }

    private boolean evaluateRow(Expr e, List<String> schema, List<Object> row) {
        if (e == null) return true;
        if (e instanceof AConst c) {
            if (c.value instanceof Boolean b) return b;
            return c.value != null;
        }
        if (e instanceof ColumnRef cr) {
            int idx = schema.indexOf(cr.column);
            if (idx < 0) throw new IllegalArgumentException("Unknown column in WHERE: " + cr.column);
            Object v = row.get(idx);
            if (v == null) return false;
            if (v instanceof Boolean b) return b;
            if (v instanceof Number n) return n.doubleValue() != 0.0;
            if (v instanceof String s) return !s.isEmpty();
            return true;
        }
        if (e instanceof AExpr a) {
            return switch (a.op) {
                case AND -> evaluateRow(a.left, schema, row) && evaluateRow(a.right, schema, row);
                case OR  -> evaluateRow(a.left, schema, row) || evaluateRow(a.right, schema, row);
                case EQ  -> compare(a.left, a.right, schema, row) == 0;
                case NEQ -> compare(a.left, a.right, schema, row) != 0;
                case LT  -> compare(a.left, a.right, schema, row) <  0;
                case LTE -> compare(a.left, a.right, schema, row) <= 0;
                case GT  -> compare(a.left, a.right, schema, row) >  0;
                case GTE -> compare(a.left, a.right, schema, row) >= 0;
            };
        }
        return true;
    }

    @SuppressWarnings({"rawtypes","unchecked"})
    private int compare(Expr l, Expr r, List<String> schema, List<Object> row) {
        Object lv = evalScalar(l, schema, row);
        Object rv = evalScalar(r, schema, row);
        if (lv == null && rv == null) return 0;
        if (lv == null) return -1;
        if (rv == null) return 1;
        if (lv instanceof Number ln && rv instanceof Number rn) {
            return Double.compare(ln.doubleValue(), rn.doubleValue());
        }
        if (lv instanceof String ls && rv instanceof String rs) {
            return ls.compareTo(rs);
        }
        if (lv instanceof Boolean lb && rv instanceof Boolean rb) {
            return Boolean.compare(lb, rb);
        }
        if (lv instanceof Comparable cmp && lv.getClass().isInstance(rv)) {
            return cmp.compareTo(rv);
        }
        return 1;
    }

    private Object evalScalar(Expr e, List<String> schema, List<Object> row) {
        if (e instanceof AConst c) return c.value;
        if (e instanceof ColumnRef cr) {
            int idx = schema.indexOf(cr.column);
            if (idx < 0) throw new IllegalArgumentException("Unknown column: " + cr.column);
            return row.get(idx);
        }
        if (e instanceof AExpr a) {
            return evaluateRow(a, schema, row);
        }
        return null;
    }
}
