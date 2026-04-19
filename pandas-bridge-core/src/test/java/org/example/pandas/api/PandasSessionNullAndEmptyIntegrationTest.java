package org.example.pandas.api;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PandasSessionNullAndEmptyIntegrationTest {

    record NullableIntWithGroup(Integer a, String group) {}

    record NullableInt(Integer b) {}

    record SingleGroup(String group) {}

    record SingleInt(int a) {}

    record EmptyRow() {}

    @Test
    void fromRowsPreservesNullValues() {
        var df = SharedPandasSession.SESSION.fromRows(List.of(
                new NullableIntWithGroup(1, "x"),
                new NullableIntWithGroup(2, null)
        ), NullableIntWithGroup.class);

        var result = df.toList();

        assertEquals(2, result.size());
        assertEquals("x", result.get(0).group());
        assertNull(result.get(1).group());
    }

    @Test
    void filterEqualsCanMatchNullValues() {
        var df = SharedPandasSession.SESSION.fromRows(List.of(
                new NullableIntWithGroup(1, "x"),
                new NullableIntWithGroup(2, null),
                new NullableIntWithGroup(3, "y")
        ), NullableIntWithGroup.class);

        var result = df.filterEquals("group", null).toList();

        assertEquals(1, result.size());
        assertEquals(2, result.get(0).a());
        assertNull(result.get(0).group());
    }

    @Test
    void sumAndMeanIgnoreMissingNumericValues() {
        var df = SharedPandasSession.SESSION.fromRows(List.of(
                new NullableInt(10),
                new NullableInt(null),
                new NullableInt(30)
        ), NullableInt.class);

        assertEquals(40, df.sumColumn("b"));
        assertEquals(20.0, df.meanColumn("b"));
    }

    @Test
    void describeEmptyTableReturnsEmptyStatistics() {
        var df = SharedPandasSession.SESSION.fromRows(List.of(), EmptyRow.class);

        var result = df.describe();

        assertTrue(result.numericColumns().isEmpty());
        assertTrue(result.categoricalColumns().isEmpty());
    }

    @Test
    void describeWithMissingValuesStillProducesNumericAndCategoricalStatistics() {
        var df = SharedPandasSession.SESSION.fromRows(List.of(
                new NullableIntWithGroup(1, "x"),
                new NullableIntWithGroup(null, "x"),
                new NullableIntWithGroup(3, null)
        ), NullableIntWithGroup.class);

        var result = df.describe();

        assertEquals(1, result.numericColumns().size());
        assertEquals(1, result.categoricalColumns().size());
        assertEquals("a", result.numericColumns().getFirst().column());
        assertEquals(2.0, result.numericColumns().getFirst().count());
        assertEquals("group", result.categoricalColumns().getFirst().column());
        assertEquals(2.0, result.categoricalColumns().getFirst().count());
    }

    @Test
    void describeEmptyNumericColumnSetDoesNotThrow() {
        var df = SharedPandasSession.SESSION.fromRows(List.of(
                new SingleGroup("x"),
                new SingleGroup("y")
        ), SingleGroup.class);

        var result = df.describe();

        assertTrue(result.numericColumns().isEmpty());
        assertEquals(1, result.categoricalColumns().size());
    }

    @Test
    void describeEmptyCategoricalColumnSetDoesNotThrow() {
        var df = SharedPandasSession.SESSION.fromRows(List.of(
                new SingleInt(1),
                new SingleInt(2)
        ), SingleInt.class);

        var result = df.describe();

        assertEquals(1, result.numericColumns().size());
        assertTrue(result.categoricalColumns().isEmpty());
    }
}
