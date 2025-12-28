package com.example.demo.exception;

public class FailedAuthException extends RuntimeException{
    public FailedAuthException(){
        super("Wrong username or password");
    }
}
