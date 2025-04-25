package ece651.FactorySimulator.Networking.DTOs;

import com.fasterxml.jackson.annotation.JsonProperty;

public class UserRegistrationDTO {
    @JsonProperty("username")
    private String username;

    @JsonProperty("password")
    private String password;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public UserRegistrationDTO() {
    }

    public UserRegistrationDTO(String username, String password) {
        this.username = username;
        this.password = password;
    }
}
