package com.rv.task.exception;

public class TaskException extends RuntimeException{
    private final String errorCode;

    public TaskException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
