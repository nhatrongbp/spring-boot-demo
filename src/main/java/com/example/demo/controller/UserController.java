package com.example.demo.controller;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import javax.xml.bind.DatatypeConverter;

import com.example.demo.model.User;
import com.example.demo.repository.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;

@RestController
@CrossOrigin
public class UserController {
    @Autowired
    private UserRepo userRepo;

    public String hashPassword(String password) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("MD5");
        md.update(password.getBytes());
        byte[] digest = md.digest();
        return DatatypeConverter.printHexBinary(digest);
    }

    @PostMapping("/user")
    User newUser(@RequestBody User user) throws NoSuchAlgorithmException, ResponseStatusException {
        if(userRepo.findByName(user.getName()) != null) {
            throw new ResponseStatusException(
                    HttpStatus.FOUND,
                    String.format("Username \"%s\" is already existed", user.getName())
            );
        }
        else {
            user.setPassword(hashPassword(user.getPassword()));
            return userRepo.save(user);
        }
    }

    @GetMapping("/users")
    List<User> getAllUsers() throws ResponseStatusException{
        return userRepo.findAll();
    }

    @PostMapping("/userlogin")
    User getUser(@RequestBody User user) throws NoSuchAlgorithmException, ResponseStatusException {
        User u = userRepo.findByName(user.getName());
        if(u == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    String.format("Username \"%s\" is not existed", user.getName())
            );
        }
        else {
            if(!Objects.equals(u.getPassword(), hashPassword(user.getPassword()))){
                throw new ResponseStatusException(
                        HttpStatus.NOT_ACCEPTABLE,
                        "Wrong password"
                );
            }
            else return u;
        }
    }
}
