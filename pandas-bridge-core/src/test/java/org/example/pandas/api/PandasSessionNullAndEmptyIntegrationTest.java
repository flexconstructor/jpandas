package org.example.pandas.api;

import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PandasSessionNullAndEmptyIntegrationTest {

    @Test
    void fromRowsPreservesNullValues() {
        List<Map<String, Object>> rows = List.of(
                row("a", 1, "group", "x"),
                row("a", 2, "group", null)
        );

        var result = SharedPandasSession.SESSION.fromRows(rows);

        assertEquals(2, result.rows().size());
        assertEquals("x", result.rows().get(0).get("group"));
        assertNull(result.rows().get(1).get("group"));
    }

    @Test
    void filterEqualsCanMatchNullValues() {
        List<Map<String, Object>> rows = List.of(
                row("a", 1, "group", "x"),
                row("a", 2, "group", null),
                row("a", 3, "group", "y")
        );

        var result = SharedPandasSession.SESSION.filterEquals(rows, "group", null);

        assertEquals(1, result.rows().size());
        assertEquals(2, result.rows().get(0).get("a"));
        assertNull(result.rows().get(0).get("group"));
    }

    @Test
    void sumAndMeanIgnoreMissingNumericValues() {
        List<Map<String, Object>> rows = List.of(
                row("b", 10),
                row("b", null),
                row("b", 30)
        );

        assertEquals(40, SharedPandasSession.SESSION.sumColumn(rows, "b"));
        assertEquals(20.0, SharedPandasSession.SESSION.meanColumn(rows, "b"));
    }

    @Test
    void describeEmptyTableReturnsEmptyStatistics() {
        var result = SharedPandasSession.SESSION.describe(List.of());

        assertTrue(result.numericColumns().isEmpty());
        assertTrue(result.categoricalColumns().isEmpty());
    }

    @Test
    void describeWithMissingValuesStillProducesNumericAndCategoricalStatistics() {
        List<Map<String, Object>> rows = List.of(
                row("a", 1, "group", "x"),
                row("a", null, "group", "x"),
                row("a", 3, "group", null)
        );

        var result = SharedPandasSession.SESSION.describe(rows);

        assertEquals(1, result.numericColumns().size());
        assertEquals(1, result.categoricalColumns().size());
        assertEquals("a", result.numericColumns().getFirst().column());
        assertEquals(2.0, result.numericColumns().getFirst().count());
        assertEquals("group", result.categoricalColumns().getFirst().column());
        assertEquals(2.0, result.categoricalColumns().getFirst().count());
    }

    @Test
    void describeEmptyNumericColumnSetDoesNotThrow() {
        List<Map<String, Object>> rows = List.of(
                row("group", "x"),
                row("group", "y")
        );

        var result = SharedPandasSession.SESSION.describe(rows);

        assertTrue(result.numericColumns().isEmpty());
        assertEquals(1, result.categoricalColumns().size());
    }

    @Test
    void describeEmptyCategoricalColumnSetDoesNotThrow() {
        List<Map<String, Object>> rows = List.of(
                row("a", 1),
                row("a", 2)
        );

        var result = SharedPandasSession.SESSION.describe(rows);

        assertEquals(1, result.numericColumns().size());
        assertTrue(result.categoricalColumns().isEmpty());
    }

    private static Map<String, Object> row(Object... keyValues) {
        Map<String, Object> row = new LinkedHashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            row.put((String) keyValues[i], keyValues[i + 1]);
        }
        return row;
    }
}
