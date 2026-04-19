package org.example.pandas.model;

public record CategoricalColumnStatistics(
        String column,
        double count,
        long unique,
        String top,
        long frequency
) {
}
