package org.example.pandas.internal.runtime;

import org.graalvm.polyglot.Context;
import org.graalvm.python.embedding.GraalPyResources;
import org.graalvm.python.embedding.VirtualFileSystem;

public final class PythonRuntimeManager {
    public Context createContext() {
        VirtualFileSystem virtualFileSystem = VirtualFileSystem.newBuilder()
                .resourceDirectory("GRAALPY-VFS/org.example/pandas-bridge-core")
                .build();
        return GraalPyResources.contextBuilder(virtualFileSystem)
                .allowAllAccess(true)
                .build();
    }
}
