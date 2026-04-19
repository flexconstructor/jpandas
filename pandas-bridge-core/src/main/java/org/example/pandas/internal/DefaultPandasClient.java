package org.example.pandas.internal;

import org.example.pandas.api.PandasClient;
import org.example.pandas.api.PandasSession;

public final class DefaultPandasClient implements PandasClient {
    @Override
    public PandasSession openSession() {
        return new DefaultPandasSession();
    }
}
