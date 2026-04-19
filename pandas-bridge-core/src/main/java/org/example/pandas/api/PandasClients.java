package org.example.pandas.api;

import org.example.pandas.internal.DefaultPandasClient;

public final class PandasClients {
    private PandasClients() {
    }

    public static PandasClient createDefault() {
        return new DefaultPandasClient();
    }
}
