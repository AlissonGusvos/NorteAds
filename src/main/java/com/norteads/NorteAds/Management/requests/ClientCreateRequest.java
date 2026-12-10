package com.norteads.NorteAds.Management.requests;

public record ClientCreateRequest(
        String clientName,
        String enterpriseName,
        String clientEmail
) {
}
