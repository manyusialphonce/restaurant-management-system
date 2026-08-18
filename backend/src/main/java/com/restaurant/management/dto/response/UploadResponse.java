package com.restaurant.management.dto.response;

/** Returned after a successful image upload; the URL can be stored directly as a MenuItem's imageUrl. */
public class UploadResponse {

    private final String url;

    public UploadResponse(String url) {
        this.url = url;
    }

    public String getUrl() {
        return url;
    }
}
