package com.courseprogress.tracker.exception;

public class SetupAlreadyCompletedException extends RuntimeException {

    public SetupAlreadyCompletedException(String message) {
        super(message);
    }
}
