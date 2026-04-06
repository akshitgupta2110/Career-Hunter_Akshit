package com.example.demo.dto;

public class UserResponse {
    private Long id;
    private String name;
    private String email;
    private Boolean linkedinConnected;
    private Boolean naukriConnected;
    private String linkedinUrl;
    private String naukriUrl;

    public UserResponse() {
    }

    public UserResponse(Long id, String name, String email, Boolean linkedinConnected,
                        Boolean naukriConnected, String linkedinUrl, String naukriUrl) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.linkedinConnected = linkedinConnected;
        this.naukriConnected = naukriConnected;
        this.linkedinUrl = linkedinUrl;
        this.naukriUrl = naukriUrl;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Boolean getLinkedinConnected() {
        return linkedinConnected;
    }

    public void setLinkedinConnected(Boolean linkedinConnected) {
        this.linkedinConnected = linkedinConnected;
    }

    public Boolean getNaukriConnected() {
        return naukriConnected;
    }

    public void setNaukriConnected(Boolean naukriConnected) {
        this.naukriConnected = naukriConnected;
    }

    public String getLinkedinUrl() {
        return linkedinUrl;
    }

    public void setLinkedinUrl(String linkedinUrl) {
        this.linkedinUrl = linkedinUrl;
    }

    public String getNaukriUrl() {
        return naukriUrl;
    }

    public void setNaukriUrl(String naukriUrl) {
        this.naukriUrl = naukriUrl;
    }
}
