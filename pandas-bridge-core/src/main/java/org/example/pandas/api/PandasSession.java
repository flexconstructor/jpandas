package org.example.pandas.api;

import java.util.List;

public interface PandasSession extends AutoCloseable {
    <T> DataFrame<T> fromRows(List<T> rows, Class<T> type);

    @Override
    void close();
}
