package org.example.pandas.api;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PandasSessionDescribeIntegrationTest {

    @Test
    void describeReturnsNumericStatisticsForNumericOnlyTable() {
        List<Map<String, Object>> rows = List.of(
                Map.of("a", 1, "b", 10),
                Map.of("a", 2, "b", 20),
                Map.of("a", 3, "b", 30)
        );

        var result = SharedPandasSession.SESSION.describe(rows);

        assertEquals(2, result.numericColumns().size());
        assertTrue(result.categoricalColumns().isEmpty());

        var aStats = result.numericColumns().stream()
                .filter(column -> column.column().equals("a"))
                .findFirst()
                .orElseThrow();
        var bStats = result.numericColumns().stream()
                .filter(column -> column.column().equals("b"))
                .findFirst()
                .orElseThrow();

        assertEquals(3.0, aStats.count());
        assertEquals(2.0, aStats.mean());
        assertEquals(1.0, aStats.std());
        assertEquals(1.0, aStats.min());
        assertEquals(1.5, aStats.percentile25());
        assertEquals(2.0, aStats.percentile50());
        assertEquals(2.5, aStats.percentile75());
        assertEquals(3.0, aStats.max());

        assertEquals(3.0, bStats.count());
        assertEquals(20.0, bStats.mean());
        assertEquals(10.0, bStats.std());
        assertEquals(10.0, bStats.min());
        assertEquals(15.0, bStats.percentile25());
        assertEquals(20.0, bStats.percentile50());
        assertEquals(25.0, bStats.percentile75());
        assertEquals(30.0, bStats.max());
    }

    @Test
    void describeReturnsCategoricalStatisticsForCategoricalOnlyTable() {
        List<Map<String, Object>> rows = List.of(
                Map.of("group", "x", "city", "Berlin"),
                Map.of("group", "y", "city", "Paris"),
                Map.of("group", "x", "city", "Berlin")
        );

        var result = SharedPandasSession.SESSION.describe(rows);

        assertTrue(result.numericColumns().isEmpty());
        assertEquals(2, result.categoricalColumns().size());

        var groupStats = result.categoricalColumns().stream()
                .filter(column -> column.column().equals("group"))
                .findFirst()
                .orElseThrow();
        var cityStats = result.categoricalColumns().stream()
                .filter(column -> column.column().equals("city"))
                .findFirst()
                .orElseThrow();

        assertEquals(3.0, groupStats.count());
        assertEquals(2L, groupStats.unique());
        assertNotNull(groupStats.top());
        assertEquals(2L, groupStats.frequency());

        assertEquals(3.0, cityStats.count());
        assertEquals(2L, cityStats.unique());
        assertNotNull(cityStats.top());
        assertEquals(2L, cityStats.frequency());
    }

    @Test
    void describeReturnsMixedStatisticsForMixedTable() {
        List<Map<String, Object>> rows = List.of(
                Map.of("a", 1, "b", 10, "group", "x"),
                Map.of("a", 2, "b", 20, "group", "y"),
                Map.of("a", 3, "b", 30, "group", "x")
        );

        var result = SharedPandasSession.SESSION.describe(rows);

        assertEquals(2, result.numericColumns().size());
        assertEquals(1, result.categoricalColumns().size());

        var numericColumns = result.numericColumns().stream().map(column -> column.column()).toList();
        var categorical = result.categoricalColumns().getFirst();

        assertTrue(numericColumns.contains("a"));
        assertTrue(numericColumns.contains("b"));
        assertEquals("group", categorical.column());
        assertEquals(3.0, categorical.count());
        assertEquals(2L, categorical.unique());
        assertEquals(2L, categorical.frequency());
        assertNotNull(categorical.top());
    }
}
