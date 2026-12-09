package com.ecommerce_backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class PasswordConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

//  Used to store the password in the database in an encrypted format.
//  BCryptPasswordEncoder is a password hashing function that is used to securely store passwords.
//  It applies a one-way hashing algorithm to the password, making it difficult for attackers to retrieve the original password even if they gain access to the hashed value.


}
