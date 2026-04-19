package org.example.demo;

import org.example.pandas.api.PandasClients;

import java.util.List;

public class Main {

    record Row(int a, int b, String group) {}

    public static void main(String[] args) {
        var rows = List.of(
                new Row(1, 10, "x"),
                new Row(2, 20, "y"),
                new Row(3, 30, "x")
        );

        try (var session = PandasClients.createDefault().openSession()) {
            var df = session.fromRows(rows, Row.class);
            System.out.println("rows: " + df.toList());
            System.out.println("head(2): " + df.head(2).toList());
            System.out.println("filterEquals(group=x): " + df.filterEquals("group", "x").toList());
            System.out.println("sortBy(b, false): " + df.sortBy("b", false).toList());

            var describe = df.describe();
            System.out.println("describe numeric: " + describe.numericColumns());
            System.out.println("describe categorical: " + describe.categoricalColumns());
            System.out.println("sum(b): " + df.sumColumn("b"));
            System.out.println("mean(b): " + df.meanColumn("b"));
        }
    }
}
