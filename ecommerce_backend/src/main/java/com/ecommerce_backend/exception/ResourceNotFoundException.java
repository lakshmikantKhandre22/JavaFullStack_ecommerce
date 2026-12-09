package com.ecommerce_backend.exception;


//Custom exception class that is thrown when a resource is not found in the database. For example, if a user tries to access a product that does not exist, this exception will be thrown.
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}



