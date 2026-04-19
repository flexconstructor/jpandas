package org.example.pandas.api;

import org.example.pandas.model.DescriptiveStatisticsResult;
import org.example.pandas.model.TableResult;

import java.util.List;
import java.util.Map;

public interface PandasSession extends AutoCloseable {
    TableResult fromRows(List<Map<String, Object>> rows);

    TableResult selectColumns(List<Map<String, Object>> rows, List<String> columns);

    TableResult head(List<Map<String, Object>> rows, int count);

    TableResult filterEquals(List<Map<String, Object>> rows, String column, Object value);

    TableResult sortBy(List<Map<String, Object>> rows, String column, boolean ascending);

    DescriptiveStatisticsResult describe(List<Map<String, Object>> rows);

    int sumColumn(List<Map<String, Object>> rows, String column);

    double meanColumn(List<Map<String, Object>> rows, String column);

    @Override
    void close();
}
