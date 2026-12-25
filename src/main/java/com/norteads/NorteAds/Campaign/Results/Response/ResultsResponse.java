package com.norteads.NorteAds.Campaign.Results.Response;

import java.math.BigDecimal;

public record ResultsResponse(
        int leads,
        int reach,
        BigDecimal spend,
        int views,
        int clicks
) {
}
