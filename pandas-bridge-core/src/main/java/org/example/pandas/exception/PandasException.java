package org.example.pandas.exception;

public class PandasException extends RuntimeException {
    private final String operation;
    private final PandasErrorCategory category;
    private final String userMessage;
    private final String technicalMessage;

    public PandasException(
            String operation,
            PandasErrorCategory category,
            String message,
            String userMessage,
            String technicalMessage,
            Throwable cause
    ) {
        super(message, cause);
        this.operation = operation;
        this.category = category;
        this.userMessage = userMessage;
        this.technicalMessage = technicalMessage;
    }

    public String operation() {
        return operation;
    }

    public PandasErrorCategory category() {
        return category;
    }

    public String userMessage() {
        return userMessage;
    }

    public String technicalMessage() {
        return technicalMessage;
    }

    public static PandasException execution(String operation, Throwable cause) {
        String userMessage = "Pandas operation could not be completed.";
        String technicalMessage = "Pandas execution failed for operation: " + operation;
        return new PandasException(operation, PandasErrorCategory.EXECUTION, technicalMessage, userMessage, technicalMessage, cause);
    }

    public static PandasException serialization(String operation, Throwable cause) {
        String userMessage = "Input data could not be prepared for pandas processing.";
        String technicalMessage = "Failed to serialize value for operation: " + operation;
        return new PandasException(operation, PandasErrorCategory.SERIALIZATION, technicalMessage, userMessage, technicalMessage, cause);
    }

    public static PandasException deserialization(String operation, Throwable cause) {
        String userMessage = "Pandas result could not be converted back to Java.";
        String technicalMessage = "Failed to deserialize result for operation: " + operation;
        return new PandasException(operation, PandasErrorCategory.DESERIALIZATION, technicalMessage, userMessage, technicalMessage, cause);
    }
}
