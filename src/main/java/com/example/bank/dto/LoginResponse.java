package com.example.bank.dto;

import com.example.bank.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginResponse {

    private String token;
    private Long id;
    private String username;
    private String nickname;

    public static LoginResponse of(User user, String token) {
        return new LoginResponse(token, user.getId(), user.getUsername(), user.getNickname());
    }
}
