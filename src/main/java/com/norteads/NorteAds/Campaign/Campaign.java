package com.norteads.NorteAds.Campaign;

import com.norteads.NorteAds.Campaign.Enums.CampStatus;
import com.norteads.NorteAds.Campaign.Enums.CampType;
import com.norteads.NorteAds.Client.Client;
import com.norteads.NorteAds.User.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "campaign")
@Getter
@Setter
public class Campaign {

    @Id
    @Column(name = "camp_id")
    private Long campaignId;

    @ManyToOne
    @JoinColumn(name = "client_id")
    private Client clientId;

    @ManyToOne
    @JoinColumn(name = "manager_id")
    private User managerId;

    @Enumerated(EnumType.STRING)
    @Column(name = "camp_status")
    private CampStatus campStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "camp_type")
    private CampType campType;

    @Column(name = "created_date")
    private LocalDate createdDate;

    @Column(name = "final_date")
    private LocalDate finalDate;

    @Column(name = "camp_name")
    private String campName;

    private BigDecimal budget;
}
