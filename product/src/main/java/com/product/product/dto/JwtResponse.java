package com.product.product.dto;

import com.product.product.models.Users.UserType;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class JwtResponse {
    private String token;
    private String type = "Bearer";
    private Long id;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private String phone;
    private UserType userType;
    private List<String> roles;

    public JwtResponse(String accessToken, Long id, String username, String email, 
                      String firstName, String lastName, String phone, UserType userType, List<String> roles) {
        this.token = accessToken;
        this.id = id;
        this.username = username;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
        this.userType = userType;
        this.roles = roles;
    }
}
