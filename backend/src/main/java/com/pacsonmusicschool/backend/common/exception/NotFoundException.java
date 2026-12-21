package com.pacsonmusicschool.backend.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.NoSuchElementException;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class NotFoundException extends NoSuchElementException {
    // By Id
    public NotFoundException(String entity, Long id){
        super(entity + " with id: " + id +" does not exist.");
    }
    public NotFoundException(String entity, String email){
        super(entity + " with email: " + email +" does not exist.");
    }
}
