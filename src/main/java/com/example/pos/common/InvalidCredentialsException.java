package com.example.pos.common;

public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException() { super("Usuario o contraseña incorrectos"); }
}