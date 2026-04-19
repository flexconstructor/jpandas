package org.example.pandas.api;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PandasSessionOperationsIntegrationTest {

    record IntPair(int a, int b) {}

    record IntWithGroup(int a, String group) {}

    record SingleInt(int b) {}

    @Test
    void headReturnsRequestedNumberOfRows() {
        var df = SharedPandasSession.SESSION.fromRows(List.of(
                new IntPair(1, 10),
                new IntPair(2, 20),
                new IntPair(3, 30)
        ), IntPair.class);

        var result = df.head(2).toList();

        assertEquals(2, result.size());
        assertEquals(new IntPair(1, 10), result.get(0));
        assertEquals(new IntPair(2, 20), result.get(1));
    }

    @Test
    void filterEqualsReturnsOnlyMatchingRows() {
        var df = SharedPandasSession.SESSION.fromRows(List.of(
                new IntWithGroup(1, "x"),
                new IntWithGroup(2, "y"),
                new IntWithGroup(3, "x")
        ), IntWithGroup.class);

        var result = df.filterEquals("group", "x").toList();

        assertEquals(2, result.size());
        assertEquals(new IntWithGroup(1, "x"), result.get(0));
        assertEquals(new IntWithGroup(3, "x"), result.get(1));
    }

    @Test
    void sortByReturnsRowsInRequestedOrder() {
        var df = SharedPandasSession.SESSION.fromRows(List.of(
                new IntPair(1, 20),
                new IntPair(2, 10),
                new IntPair(3, 30)
        ), IntPair.class);

        var descending = df.sortBy("b", false).toList();
        var ascending = df.sortBy("b", true).toList();

        assertEquals(List.of(
                new IntPair(3, 30),
                new IntPair(1, 20),
                new IntPair(2, 10)
        ), descending);

        assertEquals(List.of(
                new IntPair(2, 10),
                new IntPair(1, 20),
                new IntPair(3, 30)
        ), ascending);
    }

    @Test
    void sumColumnReturnsIntegerSum() {
        var df = SharedPandasSession.SESSION.fromRows(List.of(
                new SingleInt(10),
                new SingleInt(20),
                new SingleInt(30)
        ), SingleInt.class);

        assertEquals(60, df.sumColumn("b"));
    }

    @Test
    void meanColumnReturnsAverageValue() {
        var df = SharedPandasSession.SESSION.fromRows(List.of(
                new SingleInt(10),
                new SingleInt(20),
                new SingleInt(30)
        ), SingleInt.class);

        assertEquals(20.0, df.meanColumn("b"));
    }
}
