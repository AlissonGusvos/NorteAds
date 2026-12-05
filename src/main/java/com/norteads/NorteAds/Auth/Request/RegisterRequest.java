package com.norteads.NorteAds.Auth.Request;

import com.norteads.NorteAds.User.Type.UserLevel;

public record RegisterRequest(
        String username,
        String email,
        String password,
        UserLevel userLevel
) {
}
