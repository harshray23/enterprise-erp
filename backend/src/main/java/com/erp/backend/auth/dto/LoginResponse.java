package com.erp.backend.auth.dto;

import java.util.List;

public record LoginResponse(

        String token,

        String tokenType,

        Long userId,

        String username,

        String firstName,

        String lastName,

        List<String> roles

) {
}