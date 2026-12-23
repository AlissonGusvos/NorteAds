package com.norteads.NorteAds.Campaign.Results;

import com.norteads.NorteAds.Campaign.Campaign;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "results")
@Getter
@Setter
public class Results {

    @Id
    @Column(name = "result_id")
    private Long resultId;

    @ManyToOne
    @JoinColumn(name = "camp_id")
    private Campaign campaignId;

    private int leads;
    private int reach;
    private BigDecimal spend;
    private int views;
    private int clicks;

}
