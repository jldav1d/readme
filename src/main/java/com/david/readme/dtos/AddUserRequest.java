package com.david.readme.dtos;

public record AddUserRequest(
        String username,
        String password,
        String role
) {
}
