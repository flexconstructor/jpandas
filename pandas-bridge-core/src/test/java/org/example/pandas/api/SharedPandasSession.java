package org.example.pandas.api;

final class SharedPandasSession {
    static final PandasSession SESSION = PandasClients.createDefault().openSession();

    private SharedPandasSession() {
    }
}
