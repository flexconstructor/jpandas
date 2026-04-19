package org.example.pandas.internal;

import org.example.pandas.api.Column;
import org.example.pandas.exception.PandasException;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.RecordComponent;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class RecordMapper<T> {
    private final Class<T> recordType;
    private final ComponentMapping[] mappings;
    private final Constructor<T> canonicalConstructor;

    public RecordMapper(Class<T> recordType) {
        if (!recordType.isRecord()) {
            throw new IllegalArgumentException(recordType.getName() + " is not a record type");
        }
        this.recordType = recordType;

        RecordComponent[] components = recordType.getRecordComponents();
        this.mappings = new ComponentMapping[components.length];
        for (int i = 0; i < components.length; i++) {
            RecordComponent component = components[i];
            Column column = component.getAnnotation(Column.class);
            String columnName = column != null ? column.value() : component.getName();
            this.mappings[i] = new ComponentMapping(columnName, component.getAccessor(), component.getType());
        }

        try {
            Class<?>[] paramTypes = Arrays.stream(components)
                    .map(RecordComponent::getType)
                    .toArray(Class[]::new);
            this.canonicalConstructor = recordType.getDeclaredConstructor(paramTypes);
            this.canonicalConstructor.setAccessible(true);
        } catch (NoSuchMethodException e) {
            throw new IllegalArgumentException("Cannot find canonical constructor for " + recordType.getName(), e);
        }
    }

    public List<Map<String, Object>> toRows(List<T> records) {
        return records.stream().map(this::toRow).toList();
    }

    public List<T> fromRows(List<Map<String, Object>> rows) {
        return rows.stream().map(this::fromRow).toList();
    }

    public T fromRow(Map<String, Object> row) {
        Object[] args = new Object[mappings.length];
        for (int i = 0; i < mappings.length; i++) {
            ComponentMapping mapping = mappings[i];
            Object raw = row.get(mapping.columnName());
            args[i] = coerce(raw, mapping.componentType(), mapping.columnName());
        }
        try {
            return canonicalConstructor.newInstance(args);
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException e) {
            throw PandasException.deserialization("fromRow",
                    new RuntimeException("Failed to instantiate " + recordType.getSimpleName(), e));
        }
    }

    private Map<String, Object> toRow(T record) {
        Map<String, Object> map = new LinkedHashMap<>();
        for (ComponentMapping mapping : mappings) {
            try {
                Object value = mapping.accessor().invoke(record);
                map.put(mapping.columnName(), value);
            } catch (IllegalAccessException | InvocationTargetException e) {
                throw PandasException.serialization("toRow",
                        new RuntimeException("Failed to read " + mapping.columnName() + " from " + recordType.getSimpleName(), e));
            }
        }
        return map;
    }

    private static Object coerce(Object raw, Class<?> targetType, String columnName) {
        if (raw == null) {
            if (targetType.isPrimitive()) {
                throw PandasException.deserialization("coerce",
                        new IllegalArgumentException(
                                "Cannot map null value to primitive type '" + targetType.getName()
                                        + "' for column '" + columnName + "'. Use "
                                        + boxedName(targetType) + " instead."));
            }
            return null;
        }

        if (targetType.isInstance(raw)) {
            return raw;
        }

        if (raw instanceof Number number) {
            if (targetType == int.class || targetType == Integer.class) return number.intValue();
            if (targetType == long.class || targetType == Long.class) return number.longValue();
            if (targetType == double.class || targetType == Double.class) return number.doubleValue();
            if (targetType == float.class || targetType == Float.class) return number.floatValue();
            if (targetType == short.class || targetType == Short.class) return number.shortValue();
            if (targetType == byte.class || targetType == Byte.class) return number.byteValue();
        }

        if (targetType == String.class) {
            return raw.toString();
        }

        return raw;
    }

    private static String boxedName(Class<?> primitiveType) {
        if (primitiveType == int.class) return "Integer";
        if (primitiveType == long.class) return "Long";
        if (primitiveType == double.class) return "Double";
        if (primitiveType == float.class) return "Float";
        if (primitiveType == short.class) return "Short";
        if (primitiveType == byte.class) return "Byte";
        if (primitiveType == boolean.class) return "Boolean";
        if (primitiveType == char.class) return "Character";
        return primitiveType.getName();
    }

    private record ComponentMapping(String columnName, Method accessor, Class<?> componentType) {
    }
}
