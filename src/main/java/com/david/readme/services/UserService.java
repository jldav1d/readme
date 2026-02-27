package com.david.readme.services;


import com.david.readme.dtos.AddUserRequest;
import com.david.readme.models.User;
import com.david.readme.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public Long addUser(AddUserRequest addUserRequest) {
        if(this.userRepository.existsByUsername(addUserRequest.username())){
            throw new IllegalArgumentException("Username already exists");
        }

        User user = new User();
        user.setUsername(addUserRequest.username());
        user.setPassword(passwordEncoder.encode(addUserRequest.password()));
        user.setRole(addUserRequest.role());
        userRepository.save(user);
        return user.getId();
    }
}
