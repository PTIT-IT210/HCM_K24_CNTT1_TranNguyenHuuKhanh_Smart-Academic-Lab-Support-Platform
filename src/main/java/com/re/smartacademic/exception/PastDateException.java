package com.re.smartacademic.exception;

public class PastDateException extends RuntimeException {
    public PastDateException(String message) { super(message); }
}