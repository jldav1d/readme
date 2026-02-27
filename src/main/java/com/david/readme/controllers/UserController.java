package com.david.readme.controllers;

import com.david.readme.dtos.AddUserRequest;
import com.david.readme.models.User;
import com.david.readme.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@CrossOrigin
public class UserController {
    @Autowired
    private UserService userService;

    @PostMapping("/add")
    public ResponseEntity<Long> addUser(@RequestBody AddUserRequest user){
        return ResponseEntity.ok(userService.addUser(user));
    }
}
