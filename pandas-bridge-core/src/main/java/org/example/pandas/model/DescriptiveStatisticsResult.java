package org.example.pandas.model;

import java.util.List;

public record DescriptiveStatisticsResult(
        List<NumericColumnStatistics> numericColumns,
        List<CategoricalColumnStatistics> categoricalColumns
) {
}
