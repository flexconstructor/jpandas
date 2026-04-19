package org.example.pandas.internal.python;

import org.graalvm.polyglot.Context;
import org.graalvm.polyglot.Value;

public final class PandasPythonBridge {
    public Value loadModule(Context context) {
        return context.eval("python", String.join("\n",
                "import json",
                "from pandas_bridge import api as pandas_api",
                "pandas_api"
        ));
    }
}
