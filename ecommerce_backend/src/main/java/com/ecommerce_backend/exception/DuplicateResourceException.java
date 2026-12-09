package com.ecommerce_backend.exception;



//Custom exception class that is thrown when a duplicate resource is found in the database. For example, if a user tries to register with an email that is already in use, this exception will be thrown.
public class DuplicateResourceException extends RuntimeException {
    public DuplicateResourceException(String message) {
        super(message);
    }
}
