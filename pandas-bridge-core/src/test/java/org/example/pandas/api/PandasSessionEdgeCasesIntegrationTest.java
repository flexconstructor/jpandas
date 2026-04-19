package org.example.pandas.api;

import org.example.pandas.exception.PandasErrorCategory;
import org.example.pandas.exception.PandasException;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PandasSessionEdgeCasesIntegrationTest {

    @Test
    void fromRowsReturnsEmptyResultForEmptyTable() {
        var result = SharedPandasSession.SESSION.fromRows(List.of());

        assertTrue(result.columns().isEmpty());
        assertTrue(result.rows().isEmpty());
    }

    @Test
    void headZeroReturnsNoRows() {
        List<Map<String, Object>> rows = List.of(
                Map.of("a", 1, "b", 10),
                Map.of("a", 2, "b", 20)
        );

        var result = SharedPandasSession.SESSION.head(rows, 0);

        assertEquals(2, result.columns().size());
        assertTrue(result.columns().contains("a"));
        assertTrue(result.columns().contains("b"));
        assertTrue(result.rows().isEmpty());
    }

    @Test
    void filterEqualsReturnsEmptyResultWhenThereAreNoMatches() {
        List<Map<String, Object>> rows = List.of(
                Map.of("a", 1, "group", "x"),
                Map.of("a", 2, "group", "y")
        );

        var result = SharedPandasSession.SESSION.filterEquals(rows, "group", "missing");

        assertEquals(2, result.columns().size());
        assertTrue(result.columns().contains("a"));
        assertTrue(result.columns().contains("group"));
        assertTrue(result.rows().isEmpty());
    }

    @Test
    void selectColumnsThrowsPandasExceptionForUnknownColumn() {
        List<Map<String, Object>> rows = List.of(
                Map.of("a", 1, "b", 10)
        );

        var error = assertThrows(PandasException.class,
                () -> SharedPandasSession.SESSION.selectColumns(rows, List.of("missing")));

        assertEquals("selectColumns", error.operation());
        assertEquals(PandasErrorCategory.EXECUTION, error.category());
        assertEquals("Pandas operation could not be completed.", error.userMessage());
        assertEquals("Pandas execution failed for operation: selectColumns", error.technicalMessage());
        assertNotNull(error.getCause());
    }

    @Test
    void filterEqualsThrowsPandasExceptionForUnknownColumn() {
        List<Map<String, Object>> rows = List.of(
                Map.of("a", 1, "b", 10)
        );

        var error = assertThrows(PandasException.class,
                () -> SharedPandasSession.SESSION.filterEquals(rows, "missing", 1));

        assertEquals("filterEquals", error.operation());
        assertEquals(PandasErrorCategory.EXECUTION, error.category());
        assertEquals("Pandas operation could not be completed.", error.userMessage());
        assertEquals("Pandas execution failed for operation: filterEquals", error.technicalMessage());
        assertNotNull(error.getCause());
    }

    @Test
    void sortByThrowsPandasExceptionForUnknownColumn() {
        List<Map<String, Object>> rows = List.of(
                Map.of("a", 1, "b", 10)
        );

        var error = assertThrows(PandasException.class,
                () -> SharedPandasSession.SESSION.sortBy(rows, "missing", true));

        assertEquals("sortBy", error.operation());
        assertEquals(PandasErrorCategory.EXECUTION, error.category());
        assertEquals("Pandas operation could not be completed.", error.userMessage());
        assertEquals("Pandas execution failed for operation: sortBy", error.technicalMessage());
        assertNotNull(error.getCause());
    }

    @Test
    void sumColumnThrowsPandasExceptionForUnknownColumn() {
        List<Map<String, Object>> rows = List.of(
                Map.of("a", 1, "b", 10)
        );

        var error = assertThrows(PandasException.class,
                () -> SharedPandasSession.SESSION.sumColumn(rows, "missing"));

        assertEquals("sumColumn", error.operation());
        assertEquals(PandasErrorCategory.EXECUTION, error.category());
        assertEquals("Pandas operation could not be completed.", error.userMessage());
        assertEquals("Pandas execution failed for operation: sumColumn", error.technicalMessage());
        assertNotNull(error.getCause());
    }

    @Test
    void meanColumnThrowsPandasExceptionForUnknownColumn() {
        List<Map<String, Object>> rows = List.of(
                Map.of("a", 1, "b", 10)
        );

        var error = assertThrows(PandasException.class,
                () -> SharedPandasSession.SESSION.meanColumn(rows, "missing"));

        assertEquals("meanColumn", error.operation());
        assertEquals(PandasErrorCategory.EXECUTION, error.category());
        assertEquals("Pandas operation could not be completed.", error.userMessage());
        assertEquals("Pandas execution failed for operation: meanColumn", error.technicalMessage());
        assertNotNull(error.getCause());
    }
}
