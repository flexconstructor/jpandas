package org.example.pandas.api;

import org.example.pandas.internal.DataFrameOperations;
import org.example.pandas.internal.RecordMapper;
import org.example.pandas.model.DescriptiveStatisticsResult;
import org.example.pandas.model.TableResult;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

public final class DataFrame<T> {
    private final DataFrameOperations operations;
    private final RecordMapper<T> mapper;
    private final List<String> columns;
    private final List<Map<String, Object>> rawRows;

    public DataFrame(DataFrameOperations operations, RecordMapper<T> mapper,
                     List<String> columns, List<Map<String, Object>> rawRows) {
        this.operations = operations;
        this.mapper = mapper;
        this.columns = columns;
        this.rawRows = rawRows;
    }

    public List<T> toList() {
        return mapper.fromRows(rawRows);
    }

    public T row(int index) {
        return mapper.fromRow(rawRows.get(index));
    }

    public int size() {
        return rawRows.size();
    }

    public Stream<T> stream() {
        return rawRows.stream().map(mapper::fromRow);
    }

    public List<String> columns() {
        return columns;
    }

    public DataFrame<T> head(int count) {
        TableResult result = operations.head(rawRows, count);
        return new DataFrame<>(operations, mapper, result.columns(), result.rows());
    }

    public DataFrame<T> filterEquals(String column, Object value) {
        TableResult result = operations.filterEquals(rawRows, column, value);
        return new DataFrame<>(operations, mapper, result.columns(), result.rows());
    }

    public DataFrame<T> sortBy(String column, boolean ascending) {
        TableResult result = operations.sortBy(rawRows, column, ascending);
        return new DataFrame<>(operations, mapper, result.columns(), result.rows());
    }

    public DescriptiveStatisticsResult describe() {
        return operations.describe(rawRows);
    }

    public int sumColumn(String column) {
        return operations.sumColumn(rawRows, column);
    }

    public double meanColumn(String column) {
        return operations.meanColumn(rawRows, column);
    }
}
