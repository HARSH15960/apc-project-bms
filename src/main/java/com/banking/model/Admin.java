package com.banking.model;

public class Admin extends User {
    private String username;

    public Admin() {
        super();
    }

    public Admin(String username, String fullName, String email, String passwordHash) {
        super(fullName, email, passwordHash);
        this.username = username;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    @Override
    public String toString() {
        return "Admin{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", fullName='" + fullName + '\'' +
                ", email='" + email + '\'' +
                ", isActive=" + isActive +
                ", createdAt=" + createdAt +
                '}';
    }
}
