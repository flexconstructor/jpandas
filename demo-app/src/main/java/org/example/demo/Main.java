package org.example.demo;

import org.example.pandas.api.PandasClients;

import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        List<Map<String, Object>> rows = List.of(
                Map.of("a", 1, "b", 10, "group", "x"),
                Map.of("a", 2, "b", 20, "group", "y"),
                Map.of("a", 3, "b", 30, "group", "x")
        );

        try (var session = PandasClients.createDefault().openSession()) {
            var table = session.fromRows(rows);
            var describe = session.describe(rows);
            System.out.println("columns: " + table.columns());
            System.out.println("rows: " + table.rows());
            System.out.println("select [a, b]: " + session.selectColumns(rows, List.of("a", "b")).rows());
            System.out.println("head(2): " + session.head(rows, 2).rows());
            System.out.println("filterEquals(group=x): " + session.filterEquals(rows, "group", "x").rows());
            System.out.println("sortBy(b, false): " + session.sortBy(rows, "b", false).rows());
            System.out.println("describe numeric: " + describe.numericColumns());
            System.out.println("describe categorical: " + describe.categoricalColumns());
            System.out.println("sum(b): " + session.sumColumn(rows, "b"));
            System.out.println("mean(b): " + session.meanColumn(rows, "b"));
        }
    }
}
