package org.example.pandas.model;

public record NumericColumnStatistics(
        String column,
        double count,
        double mean,
        double std,
        double min,
        double percentile25,
        double percentile50,
        double percentile75,
        double max
) {
}
