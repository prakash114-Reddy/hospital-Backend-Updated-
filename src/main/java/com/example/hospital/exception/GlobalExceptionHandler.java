package com.example.hospital.exception;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.example.hospital.utility.ResponseStructure;

@RestControllerAdvice
public class GlobalExceptionHandler {

   

    // 1. Handle User Not Found
    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ResponseStructure<String>> handleUserNotFound(UserNotFoundException ex) {
        ResponseStructure<String> rs = new ResponseStructure<>();
        rs.setStatuscode(HttpStatus.NOT_FOUND.value());
        rs.setMessage("User Not Found");
        rs.setData(ex.getMessage());
        return new ResponseEntity<>(rs, HttpStatus.NOT_FOUND);
    }

    // 2. Handle No Data Found in Database
    @ExceptionHandler(NoDataFoundInDatabaseException.class)
    public ResponseEntity<ResponseStructure<String>> handleNoDataFound(NoDataFoundInDatabaseException ex) {
        ResponseStructure<String> rs = new ResponseStructure<>();
        rs.setStatuscode(HttpStatus.NOT_FOUND.value());
        rs.setMessage("No Data Found in Database");
        rs.setData(ex.getMessage());
        return new ResponseEntity<>(rs, HttpStatus.NOT_FOUND);
    }

    // 3. Handle Doctor Not Found
    @ExceptionHandler(DoctorNotFoundException.class)
    public ResponseEntity<ResponseStructure<String>> handleDoctorNotFound(DoctorNotFoundException ex) {
        ResponseStructure<String> rs = new ResponseStructure<>();
        rs.setStatuscode(HttpStatus.NOT_FOUND.value());
        rs.setMessage("Doctor Not Found");
        rs.setData(ex.getMessage());
        return new ResponseEntity<>(rs, HttpStatus.NOT_FOUND);
    }
    // 3. Handle Patient Not Found
    @ExceptionHandler(PatientNotFoundException.class)
    public ResponseEntity<ResponseStructure<String>> handlePatientNotFound(PatientNotFoundException ex) {
        ResponseStructure<String> rs = new ResponseStructure<>();
        rs.setStatuscode(HttpStatus.NOT_FOUND.value());
        rs.setMessage("Patient Not Found");
        rs.setData(ex.getMessage());
        return new ResponseEntity<>(rs, HttpStatus.NOT_FOUND);
    }

    // 4. Handle Bill Not Found
    @ExceptionHandler(BillNotFoundException.class)
    public ResponseEntity<ResponseStructure<String>> handleBillNotFound(BillNotFoundException ex) {
        ResponseStructure<String> rs = new ResponseStructure<>();
        rs.setStatuscode(HttpStatus.NOT_FOUND.value());
        rs.setMessage("Bill Not Found");
        rs.setData(ex.getMessage());
        return new ResponseEntity<>(rs, HttpStatus.NOT_FOUND);
    }

    // 5. Handle any unexpected exceptions
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ResponseStructure<String>> handleGeneralException(Exception ex) {
        ResponseStructure<String> rs = new ResponseStructure<>();
        rs.setStatuscode(HttpStatus.INTERNAL_SERVER_ERROR.value());
        rs.setMessage("Something went wrong");
        rs.setData(ex.getMessage());
        return new ResponseEntity<>(rs, HttpStatus.INTERNAL_SERVER_ERROR);
    }
    @ExceptionHandler(org.springframework.web.bind.MethodArgumentNotValidException.class)
    public ResponseEntity<ResponseStructure<String>> handleValidationErrors(org.springframework.web.bind.MethodArgumentNotValidException ex) {
        StringBuilder errors = new StringBuilder();

        ex.getBindingResult().getFieldErrors().forEach(error ->
            errors.append(error.getField()).append(": ").append(error.getDefaultMessage()).append("; ")
        );

        ResponseStructure<String> rs = new ResponseStructure<>();
        rs.setStatuscode(HttpStatus.BAD_REQUEST.value());
        rs.setMessage("Validation Failed");
        rs.setData(errors.toString());

        return new ResponseEntity<>(rs, HttpStatus.BAD_REQUEST);
    }

}
