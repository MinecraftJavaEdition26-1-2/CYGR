package com.example.demo.exception.exception;

import com.example.demo.exception.BusinessRuleException;

// pour les erreur 404
public class ResourceNotFoundException extends BusinessRuleException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}