package ru.open.cu.student.planner;

import ru.open.cu.student.ast.Expr;
import ru.open.cu.student.ast.QueryTree;
import ru.open.cu.student.ast.QueryType;
import ru.open.cu.student.ast.TargetEntry;
import ru.open.cu.student.catalog.manager.CatalogManager;
import ru.open.cu.student.catalog.model.ColumnDefinition;
import ru.open.cu.student.catalog.model.TableDefinition;
import ru.open.cu.student.planner.node.CreateTableNode;
import ru.open.cu.student.planner.node.FilterNode;
import ru.open.cu.student.planner.node.InsertNode;
import ru.open.cu.student.planner.node.LogicalPlanNode;
import ru.open.cu.student.planner.node.ProjectNode;
import ru.open.cu.student.planner.node.ScanNode;

import java.util.ArrayList;
import java.util.List;

/**
 * Планировщик, преобразующий QueryTree в LogicalPlanNode.
 */
public class PlannerImpl implements Planner {

    private final CatalogManager catalogManager;

    public PlannerImpl(CatalogManager catalogManager) {
        this.catalogManager = catalogManager;
    }

    @Override
    public LogicalPlanNode plan(QueryTree queryTree) {
        if (queryTree == null) throw new IllegalArgumentException("QueryTree is null");

        QueryType type = queryTree.commandType;
        if (type == null) throw new IllegalArgumentException("QueryTree.commandType is null");

        return switch (type) {
            case CREATE -> planCreate(queryTree);
            case INSERT -> planInsert(queryTree);
            case SELECT -> planSelect(queryTree);
            default -> throw new UnsupportedOperationException("Unsupported command: " + type);
        };
    }

    private LogicalPlanNode planCreate(QueryTree q) {
        String tableName = extractTableName(q);

        List<ColumnDefinition> columns = new ArrayList<>();
        int position = 0;
        for (TargetEntry te : q.targetList) {
            String colName = (te.alias != null && !te.alias.isBlank())
                    ? te.alias
                    : (te.expr != null ? te.expr.toString() : "col" + position);
            columns.add(new ColumnDefinition(
                    0, colName, position++));
        }

        TableDefinition tableDef = new TableDefinition(0, tableName, "USER", tableName, 0);
        tableDef.setColumns(columns);

        return new CreateTableNode(tableDef);
    }

    private LogicalPlanNode planInsert(QueryTree q) {
        String tableName = extractTableName(q);
        TableDefinition tableDef = catalogManager.getTable(tableName);
        if (tableDef == null) {
            throw new IllegalArgumentException("Table not found: " + tableName);
        }

        List<Expr> values = (q.targetList == null ? List.<Expr>of()
                : q.targetList.stream().map(te -> te.expr).toList());

        return new InsertNode(tableDef, values);
    }

    private LogicalPlanNode planSelect(QueryTree q) {
        String tableName = extractTableName(q);
        TableDefinition tableDef = catalogManager.getTable(tableName);
        if (tableDef == null) {
            throw new IllegalArgumentException("Table not found: " + tableName);
        }
        LogicalPlanNode plan = new ScanNode(tableDef);

        if (q.whereClause != null) {
            plan = new FilterNode(plan, q.whereClause);
        }

        List<TargetEntry> targets = (q.targetList != null) ? q.targetList : List.of();
        plan = new ProjectNode(plan, targets);

        return plan;
    }

    private String extractTableName(QueryTree q) {
        if (q.rangeTable != null && !q.rangeTable.isEmpty() && q.rangeTable.get(0).tableName != null) {
            return q.rangeTable.get(0).tableName;
        }
        throw new IllegalArgumentException("Cannot determine table name: rangeTable is empty or tableName is null");
    }
}
