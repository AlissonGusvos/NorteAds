package com.norteads.NorteAds.Campaign.Results.Request;

import java.math.BigDecimal;

public record ResultsRequest(
        int leads,
        int reach,
        BigDecimal spend,
        int views,
        int clicks
) {
}
