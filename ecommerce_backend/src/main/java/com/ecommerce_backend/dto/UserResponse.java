package com.ecommerce_backend.dto;



//Dtos are data transfer objects that are used to transfer data between different layers of the application. They are used to encapsulate the data and provide a way to transfer it between different layers of the application.

public record UserResponse(Long id, String firstName, String lastName, String email, String role) {


}


