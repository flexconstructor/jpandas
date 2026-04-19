package org.example.pandas.api;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;

class PandasSessionOperationsIntegrationTest {

    @Test
    void selectColumnsReturnsOnlyRequestedColumns() {
        List<Map<String, Object>> rows = List.of(
                Map.of("a", 1, "b", 10, "group", "x"),
                Map.of("a", 2, "b", 20, "group", "y")
        );

        var result = SharedPandasSession.SESSION.selectColumns(rows, List.of("group", "a"));

        assertIterableEquals(List.of("group", "a"), result.columns());
        assertEquals(2, result.rows().size());
        assertEquals(Map.of("group", "x", "a", 1), result.rows().get(0));
        assertEquals(Map.of("group", "y", "a", 2), result.rows().get(1));
    }

    @Test
    void headReturnsRequestedNumberOfRows() {
        List<Map<String, Object>> rows = List.of(
                Map.of("a", 1, "b", 10),
                Map.of("a", 2, "b", 20),
                Map.of("a", 3, "b", 30)
        );

        var result = SharedPandasSession.SESSION.head(rows, 2);

        assertEquals(2, result.rows().size());
        assertEquals(Map.of("a", 1, "b", 10), result.rows().get(0));
        assertEquals(Map.of("a", 2, "b", 20), result.rows().get(1));
    }

    @Test
    void filterEqualsReturnsOnlyMatchingRows() {
        List<Map<String, Object>> rows = List.of(
                Map.of("a", 1, "group", "x"),
                Map.of("a", 2, "group", "y"),
                Map.of("a", 3, "group", "x")
        );

        var result = SharedPandasSession.SESSION.filterEquals(rows, "group", "x");

        assertEquals(2, result.rows().size());
        assertEquals(Map.of("a", 1, "group", "x"), result.rows().get(0));
        assertEquals(Map.of("a", 3, "group", "x"), result.rows().get(1));
    }

    @Test
    void sortByReturnsRowsInRequestedOrder() {
        List<Map<String, Object>> rows = List.of(
                Map.of("a", 1, "b", 20),
                Map.of("a", 2, "b", 10),
                Map.of("a", 3, "b", 30)
        );

        var descending = SharedPandasSession.SESSION.sortBy(rows, "b", false);
        var ascending = SharedPandasSession.SESSION.sortBy(rows, "b", true);

        assertEquals(List.of(
                Map.of("a", 3, "b", 30),
                Map.of("a", 1, "b", 20),
                Map.of("a", 2, "b", 10)
        ), descending.rows());

        assertEquals(List.of(
                Map.of("a", 2, "b", 10),
                Map.of("a", 1, "b", 20),
                Map.of("a", 3, "b", 30)
        ), ascending.rows());
    }

    @Test
    void sumColumnReturnsIntegerSum() {
        List<Map<String, Object>> rows = List.of(
                Map.of("b", 10),
                Map.of("b", 20),
                Map.of("b", 30)
        );

        var result = SharedPandasSession.SESSION.sumColumn(rows, "b");

        assertEquals(60, result);
    }

    @Test
    void meanColumnReturnsAverageValue() {
        List<Map<String, Object>> rows = List.of(
                Map.of("b", 10),
                Map.of("b", 20),
                Map.of("b", 30)
        );

        var result = SharedPandasSession.SESSION.meanColumn(rows, "b");

        assertEquals(20.0, result);
    }
}
