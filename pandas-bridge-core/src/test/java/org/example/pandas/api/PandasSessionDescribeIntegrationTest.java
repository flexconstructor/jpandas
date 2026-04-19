package org.example.pandas.api;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PandasSessionDescribeIntegrationTest {

    record NumericRow(int a, int b) {}

    record CategoricalRow(String group, String city) {}

    record MixedRow(int a, int b, String group) {}

    @Test
    void describeReturnsNumericStatisticsForNumericOnlyTable() {
        var df = SharedPandasSession.SESSION.fromRows(List.of(
                new NumericRow(1, 10),
                new NumericRow(2, 20),
                new NumericRow(3, 30)
        ), NumericRow.class);

        var result = df.describe();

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
        var df = SharedPandasSession.SESSION.fromRows(List.of(
                new CategoricalRow("x", "Berlin"),
                new CategoricalRow("y", "Paris"),
                new CategoricalRow("x", "Berlin")
        ), CategoricalRow.class);

        var result = df.describe();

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
        var df = SharedPandasSession.SESSION.fromRows(List.of(
                new MixedRow(1, 10, "x"),
                new MixedRow(2, 20, "y"),
                new MixedRow(3, 30, "x")
        ), MixedRow.class);

        var result = df.describe();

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
