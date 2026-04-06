package com.example.demo.dto;

public class AccountBindingRequest {
    private String linkedinUrl;
    private String naukriUrl;

    public AccountBindingRequest() {
    }

    public AccountBindingRequest(String linkedinUrl, String naukriUrl) {
        this.linkedinUrl = linkedinUrl;
        this.naukriUrl = naukriUrl;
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
