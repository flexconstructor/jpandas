package org.example.pandas.internal;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.pandas.api.DataFrame;
import org.example.pandas.api.PandasSession;
import org.example.pandas.exception.PandasException;
import org.example.pandas.internal.python.PandasPythonBridge;
import org.example.pandas.internal.runtime.PythonRuntimeManager;
import org.example.pandas.model.DescriptiveStatisticsResult;
import org.example.pandas.model.TableResult;
import org.graalvm.polyglot.Context;
import org.graalvm.polyglot.PolyglotException;
import org.graalvm.polyglot.Value;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public final class DefaultPandasSession implements PandasSession, DataFrameOperations {
    private static final TypeReference<Map<String, Object>> MAP_TYPE = new TypeReference<>() {
    };
    private static final TypeReference<DescriptiveStatisticsResult> DESCRIPTIVE_STATISTICS_TYPE = new TypeReference<>() {
    };

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Context context;
    private final Value module;

    public DefaultPandasSession() {
        this.context = new PythonRuntimeManager().createContext();
        this.module = executeWithHandling("initialize pandas bridge", () -> new PandasPythonBridge().loadModule(context));
    }

    @Override
    public <T> DataFrame<T> fromRows(List<T> rows, Class<T> type) {
        RecordMapper<T> mapper = new RecordMapper<>(type);
        List<Map<String, Object>> rawRows = mapper.toRows(rows);
        TableResult result = toTableResult("fromRows",
                executeWithHandling("fromRows",
                        () -> module.getMember("from_rows")
                                .execute(toJson("fromRows", rawRows))
                                .asString()));
        return new DataFrame<>(this, mapper, result.columns(), result.rows());
    }

    @Override
    public TableResult head(List<Map<String, Object>> rows, int count) {
        return toTableResult("head", executeWithHandling("head",
                () -> module.getMember("head_rows").execute(toJson("head", rows), count).asString()));
    }

    @Override
    public TableResult filterEquals(List<Map<String, Object>> rows, String column, Object value) {
        return toTableResult("filterEquals", executeWithHandling("filterEquals",
                () -> module.getMember("filter_equals").execute(toJson("filterEquals", rows), column, toJson("filterEquals", value)).asString()));
    }

    @Override
    public TableResult sortBy(List<Map<String, Object>> rows, String column, boolean ascending) {
        return toTableResult("sortBy", executeWithHandling("sortBy",
                () -> module.getMember("sort_by").execute(toJson("sortBy", rows), column, ascending).asString()));
    }

    @Override
    public DescriptiveStatisticsResult describe(List<Map<String, Object>> rows) {
        return toDescriptiveStatisticsResult("describe", executeWithHandling("describe",
                () -> module.getMember("describe_rows").execute(toJson("describe", rows)).asString()));
    }

    @Override
    public int sumColumn(List<Map<String, Object>> rows, String column) {
        return executeWithHandling("sumColumn",
                () -> module.getMember("sum_column").execute(toJson("sumColumn", rows), column).asInt());
    }

    @Override
    public double meanColumn(List<Map<String, Object>> rows, String column) {
        return executeWithHandling("meanColumn",
                () -> module.getMember("mean_column").execute(toJson("meanColumn", rows), column).asDouble());
    }

    @Override
    public void close() {
        context.close();
    }

    private TableResult toTableResult(String operation, String resultJson) {
        try {
            Map<String, Object> payload = objectMapper.readValue(resultJson, MAP_TYPE);
            List<String> columns = objectMapper.convertValue(payload.get("columns"), new TypeReference<>() {
            });
            List<Map<String, Object>> resultRows = objectMapper.convertValue(payload.get("rows"), new TypeReference<>() {
            });
            return new TableResult(columns, resultRows);
        } catch (JsonProcessingException e) {
            throw PandasException.deserialization(operation, e);
        }
    }

    private DescriptiveStatisticsResult toDescriptiveStatisticsResult(String operation, String resultJson) {
        try {
            return objectMapper.readValue(resultJson, DESCRIPTIVE_STATISTICS_TYPE);
        } catch (JsonProcessingException e) {
            throw PandasException.deserialization(operation, e);
        }
    }

    private String toJson(String operation, Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw PandasException.serialization(operation, e);
        }
    }

    private <R> R executeWithHandling(String operation, Supplier<R> action) {
        try {
            return action.get();
        } catch (PolyglotException e) {
            throw PandasException.execution(operation, e);
        }
    }
}
