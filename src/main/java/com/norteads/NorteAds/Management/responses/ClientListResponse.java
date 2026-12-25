package com.norteads.NorteAds.Management.responses;

import com.norteads.NorteAds.Client.Client;

import java.util.Objects;

public record ClientListResponse(
        String clientName,
        String clientEmail,
        String enterpriseName
) {

    public static ClientListResponse fromEntity(Client client){
        return new ClientListResponse(
                client.getClientName(),
                client.getClientUserEmail(),
                client.getEnterpriseName()
        );
    }

}
