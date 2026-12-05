package com.norteads.NorteAds.Auth.Request;

public record LoginRequest(
        String email,
        String password
) {
}
