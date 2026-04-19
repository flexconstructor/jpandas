# CLAUDE.md

## Project overview

GraalPyPet -- Java library that wraps Python pandas via GraalPy, providing a Java-native API for tabular data operations. The idea is to expose pandas functionality through a clean Java facade so consumers never touch GraalPy/Polyglot directly.

## Tech stack

- Java 21, Gradle (Groovy DSL)
- GraalPy 25.0.2 (embedded Python runtime via GraalVM Polyglot)
- Python: pandas 2.2.3, numpy, requests, PyYAML, jsonschema
- Jackson for JSON serialization between Java and Python
- JUnit 5 for integration tests

## Project structure

```
GraalPyPet/
  build.gradle              # root build: Java 21 toolchain, JUnit 5, graalpyVenvLauncher property
  settings.gradle           # includes: pandas-bridge-core, demo-app
  pandas-bridge-core/       # the reusable library
    build.gradle            # graalPy plugin, python packages, jackson dependency
    src/main/java/org/example/pandas/
      api/                  # public interfaces: PandasClient, PandasSession, PandasClients
      model/                # TableResult, DescriptiveStatisticsResult, NumericColumnStatistics, CategoricalColumnStatistics
      exception/            # PandasException, PandasErrorCategory
      internal/             # DefaultPandasClient, DefaultPandasSession
        python/             # PandasPythonBridge (loads Python module into Polyglot context)
        runtime/            # PythonRuntimeManager (creates GraalPy context with VirtualFileSystem)
    src/main/resources/GRAALPY-VFS/org.example/pandas-bridge-core/src/pandas_bridge/
      api.py                # Python functions that do the actual pandas work
      __init__.py
    src/test/java/          # integration tests + SharedPandasSession
  demo-app/                 # demo consumer app
    src/main/java/org/example/demo/Main.java
```

## Architecture

Java <-> Python bridge works via JSON serialization:
1. `DefaultPandasSession` serializes Java `List<Map<String, Object>>` to JSON string via Jackson
2. Calls Python function through GraalPy Polyglot (`Value.getMember(...).execute(...)`)
3. Python `api.py` deserializes JSON, does pandas operations, serializes result back to JSON string
4. `DefaultPandasSession` deserializes the JSON string back to Java objects

Key classes:
- `PandasSession` -- main API interface with operations: fromRows, selectColumns, head, filterEquals, sortBy, describe, sumColumn, meanColumn
- `PandasClients.createDefault()` -- factory entry point
- `PandasPythonBridge` -- loads the `pandas_bridge.api` Python module
- `PythonRuntimeManager` -- creates GraalPy `Context` with VirtualFileSystem

## Build and run

Requires external GraalPy 25.0.2 launcher on macOS (Gatekeeper issues with internal launcher).

```bash
# Run demo
./gradlew :demo-app:run -PgraalpyVenvLauncher=/path/to/graalpy-25.0.2-macos-aarch64/bin/graalpy

# Run tests
./gradlew :pandas-bridge-core:test -PgraalpyVenvLauncher=/path/to/graalpy-25.0.2-macos-aarch64/bin/graalpy

# Regenerate lock file after changing python packages
./gradlew :pandas-bridge-core:graalPyLockPackages -PgraalpyVenvLauncher=/path/to/graalpy-25.0.2-macos-aarch64/bin/graalpy
```

## Testing notes

- All tests are integration tests (require GraalPy context with real pandas)
- Tests share a single `PandasSession` via `SharedPandasSession` because GraalPy native modules don't support repeated loading across multiple contexts in one JVM
- Test classes: PandasSessionOperationsIntegrationTest, PandasSessionDescribeIntegrationTest, PandasSessionNullAndEmptyIntegrationTest, PandasSessionEdgeCasesIntegrationTest

## Conventions

- Public API in `org.example.pandas.api` -- interfaces only, no implementation details
- Internal code in `org.example.pandas.internal` -- not for consumers
- All Python interactions go through JSON strings (no direct Polyglot object passing)
- `PandasException` wraps all errors with category (EXECUTION, SERIALIZATION, DESERIALIZATION), operation name, user-friendly message, and technical message
- Python functions in `api.py` follow the pattern: receive JSON string args, return JSON string or primitive
- Language: project README and comments are in English
