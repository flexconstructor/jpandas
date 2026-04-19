# GraalPyPet

Multi-module pet project that demonstrates how to hide GraalPy and pandas behind a reusable Java library.

## Modules

- `pandas-bridge-core`
  - Reusable Java library facade over embedded Python + pandas
  - Contains the GraalPy plugin setup, Python dependencies, `graalpy.lock`, Java API, and Python module resources
- `demo-app`
  - Small application that depends on `pandas-bridge-core`
  - Demonstrates how consumer projects would use the library

## System requirements

- Java 21
- macOS (Apple Silicon arm64) tested
- Internet access on first build
- A standalone GraalPy distribution matching the project GraalPy version
  - This project is configured for GraalPy / Oracle GraalVM **25.0.2**

## Why an external GraalPy launcher is required (macOS)

On macOS, package installation via the GraalPy Gradle plugin may fail or be blocked by Gatekeeper when using the internal launcher.
To make Python package installation reliable, this project uses an **external** `graalpy` launcher via the system property `graalpy.vfs.venvLauncher`.

## Download GraalPy 25.0.2 (macOS aarch64)

Download and unpack a GraalPy distribution matching `25.0.2`.
Example path:

- `/[path to project]/graalPyPet/graalpy-25.0.2-macos-aarch64`

The launcher path is typically:

- `.../bin/graalpy`

## Gatekeeper / quarantine

If macOS blocks the launcher, remove the quarantine attribute:

```bash
xattr -dr com.apple.quarantine /path/to/graalpy-25.0.2-macos-aarch64
```

Verify the launcher works:

```bash
/path/to/graalpy-25.0.2-macos-aarch64/bin/graalpy --version
/path/to/graalpy-25.0.2-macos-aarch64/bin/graalpy -c "print('ok')"
```

## Build and run

Always pass the external launcher path.

Run the demo app:

```bash
./gradlew :demo-app:run   -PgraalpyVenvLauncher=/path/to/graalpy-25.0.2-macos-aarch64/bin/graalpy
```

## Run tests

Run the integration test suite for `pandas-bridge-core`:

```bash
./gradlew :pandas-bridge-core:test \
  -PgraalpyVenvLauncher=/path/to/graalpy-25.0.2-macos-aarch64/bin/graalpy
```

The current test suite covers:

- `describe(...)` for numeric-only tables
- `describe(...)` for categorical-only tables
- `describe(...)` for mixed tables
- `selectColumns(...)`
- `head(...)`
- `filterEquals(...)`
- `sortBy(...)`
- `sumColumn(...)`
- `meanColumn(...)`
- edge cases like empty input, no matches, and unknown columns

Note: GraalPy native modules (`numpy`, `pandas`) are sensitive to repeated loading across multiple contexts in the same test JVM.
To keep the integration suite stable, tests reuse a shared `PandasSession` via `SharedPandasSession`.

## Regenerate Python lock file

Python dependencies are defined in `pandas-bridge-core/build.gradle` and locked in:

- `pandas-bridge-core/graalpy.lock`

If you change the package list in `pandas-bridge-core/build.gradle`, refresh the lock file:

```bash
./gradlew :pandas-bridge-core:graalPyLockPackages   -PgraalpyVenvLauncher=/path/to/graalpy-25.0.2-macos-aarch64/bin/graalpy
```

## Current reusable Java API

Public entrypoints live in `pandas-bridge-core`:

- `org.example.pandas.api.PandasClients`
- `org.example.pandas.api.PandasClient`
- `org.example.pandas.api.PandasSession`
- `org.example.pandas.exception.PandasException`
- `org.example.pandas.exception.PandasErrorCategory`
- `org.example.pandas.model.TableResult`

Current minimal capabilities:

- create a session
- convert Java rows into a pandas DataFrame
- return tabular data back to Java
- sum a numeric column

## Error handling model

`pandas-bridge-core` exposes a domain exception instead of leaking raw GraalPy / Polyglot exceptions to consumers:

- `org.example.pandas.exception.PandasException`

`PandasException` currently includes:

- `operation`
- `category`
- `userMessage`
- `technicalMessage`
- `cause`

`category` is represented by `PandasErrorCategory` and currently supports:

- `EXECUTION`
- `SERIALIZATION`
- `DESERIALIZATION`

Recommended consumer usage:

- use `userMessage` for UI messages or API responses
- use `technicalMessage` for logs and diagnostics
- use `operation` to identify which facade call failed
- use `category` to branch error handling logic when needed

## Python module layout

Embedded Python code lives in:

- `pandas-bridge-core/src/main/resources/GRAALPY-VFS/org.example/pandas-bridge-core/src/pandas_bridge/`

This is packaged into the core JAR and loaded through `GraalPyResources.contextBuilder(VirtualFileSystem)`.

## Consuming the library from another project

The intended long-term reusable artifact is `pandas-bridge-core`.
A consumer project would depend on that module as a normal Java dependency and use the public API, for example:

- create a client via `PandasClients.createDefault()`
- open a session
- call `fromRows(...)` or `sumColumn(...)`

The consumer does not need to call GraalPy APIs directly.

## Note about PyTorch on macOS arm64

Installing `torch` via `pip` in this setup may require building PyTorch from source because a compatible GraalPy wheel may not be available.
That is currently out of scope for this project.
