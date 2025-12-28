package com.example.demo.exception;

public class UsernameExistedException extends RuntimeException{
    public UsernameExistedException(String name){
        super("Already existed username: "+name);
    }
}
