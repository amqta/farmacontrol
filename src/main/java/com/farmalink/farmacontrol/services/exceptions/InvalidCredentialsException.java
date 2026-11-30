package com.farmalink.farmacontrol.services.exceptions;

public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException() {
        super("Invalid login or password.");
    }
}
