package org.example.authservice.dto.request;

public class RegisterRequest {
    private String identifier;
    private String password;

    public RegisterRequest() {

    }

    public String  getIdentifier() {
        return identifier;
    }
    public void setIdentifier(String identifier) {
        this.identifier = identifier;
    }

    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }
}
