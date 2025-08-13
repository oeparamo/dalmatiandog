package com.topbloc.codechallenge.exception;


/**
 * Another overkill to mock the jackson Json processing exception
 */

public class JsonProcessingException extends Throwable {

    String message;

    public JsonProcessingException(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

}
