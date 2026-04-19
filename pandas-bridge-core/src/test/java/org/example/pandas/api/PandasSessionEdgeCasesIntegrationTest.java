package org.example.pandas.api;

import org.example.pandas.exception.PandasErrorCategory;
import org.example.pandas.exception.PandasException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PandasSessionEdgeCasesIntegrationTest {

    record IntPair(int a, int b) {}

    record IntWithGroup(int a, String group) {}

    @Test
    void fromRowsReturnsEmptyResultForEmptyTable() {
        var df = SharedPandasSession.SESSION.fromRows(List.of(), IntPair.class);

        assertTrue(df.columns().isEmpty());
        assertEquals(0, df.size());
        assertTrue(df.toList().isEmpty());
    }

    @Test
    void headZeroReturnsNoRows() {
        var df = SharedPandasSession.SESSION.fromRows(List.of(
                new IntPair(1, 10),
                new IntPair(2, 20)
        ), IntPair.class);

        var result = df.head(0);

        assertEquals(2, result.columns().size());
        assertTrue(result.columns().contains("a"));
        assertTrue(result.columns().contains("b"));
        assertTrue(result.toList().isEmpty());
    }

    @Test
    void filterEqualsReturnsEmptyResultWhenThereAreNoMatches() {
        var df = SharedPandasSession.SESSION.fromRows(List.of(
                new IntWithGroup(1, "x"),
                new IntWithGroup(2, "y")
        ), IntWithGroup.class);

        var result = df.filterEquals("group", "missing");

        assertEquals(2, result.columns().size());
        assertTrue(result.columns().contains("a"));
        assertTrue(result.columns().contains("group"));
        assertTrue(result.toList().isEmpty());
    }

    @Test
    void filterEqualsThrowsPandasExceptionForUnknownColumn() {
        var df = SharedPandasSession.SESSION.fromRows(List.of(
                new IntPair(1, 10)
        ), IntPair.class);

        var error = assertThrows(PandasException.class,
                () -> df.filterEquals("missing", 1));

        assertEquals("filterEquals", error.operation());
        assertEquals(PandasErrorCategory.EXECUTION, error.category());
        assertEquals("Pandas operation could not be completed.", error.userMessage());
        assertEquals("Pandas execution failed for operation: filterEquals", error.technicalMessage());
        assertNotNull(error.getCause());
    }

    @Test
    void sortByThrowsPandasExceptionForUnknownColumn() {
        var df = SharedPandasSession.SESSION.fromRows(List.of(
                new IntPair(1, 10)
        ), IntPair.class);

        var error = assertThrows(PandasException.class,
                () -> df.sortBy("missing", true));

        assertEquals("sortBy", error.operation());
        assertEquals(PandasErrorCategory.EXECUTION, error.category());
        assertEquals("Pandas operation could not be completed.", error.userMessage());
        assertEquals("Pandas execution failed for operation: sortBy", error.technicalMessage());
        assertNotNull(error.getCause());
    }

    @Test
    void sumColumnThrowsPandasExceptionForUnknownColumn() {
        var df = SharedPandasSession.SESSION.fromRows(List.of(
                new IntPair(1, 10)
        ), IntPair.class);

        var error = assertThrows(PandasException.class,
                () -> df.sumColumn("missing"));

        assertEquals("sumColumn", error.operation());
        assertEquals(PandasErrorCategory.EXECUTION, error.category());
        assertEquals("Pandas operation could not be completed.", error.userMessage());
        assertEquals("Pandas execution failed for operation: sumColumn", error.technicalMessage());
        assertNotNull(error.getCause());
    }

    @Test
    void meanColumnThrowsPandasExceptionForUnknownColumn() {
        var df = SharedPandasSession.SESSION.fromRows(List.of(
                new IntPair(1, 10)
        ), IntPair.class);

        var error = assertThrows(PandasException.class,
                () -> df.meanColumn("missing"));

        assertEquals("meanColumn", error.operation());
        assertEquals(PandasErrorCategory.EXECUTION, error.category());
        assertEquals("Pandas operation could not be completed.", error.userMessage());
        assertEquals("Pandas execution failed for operation: meanColumn", error.technicalMessage());
        assertNotNull(error.getCause());
    }
}
