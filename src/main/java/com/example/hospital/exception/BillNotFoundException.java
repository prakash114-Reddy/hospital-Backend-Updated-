package com.example.hospital.exception;

public class BillNotFoundException extends RuntimeException {
    
    public BillNotFoundException(String message) {
        super(message);
    }
}
