package com.travel.platform.security;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserDetailsDTO {

    private Long userId;

    private String username;

    private String role;
}
