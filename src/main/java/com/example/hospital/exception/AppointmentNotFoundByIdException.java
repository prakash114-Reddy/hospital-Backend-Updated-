package com.example.hospital.exception;

public class AppointmentNotFoundByIdException extends RuntimeException {
    public AppointmentNotFoundByIdException(String message) {
        super(message);
    }
}
