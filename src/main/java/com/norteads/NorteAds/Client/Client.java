package com.norteads.NorteAds.Client;

import com.norteads.NorteAds.User.User;
import jakarta.persistence.*;

@Entity
public class Client {

    @Id
    @Column(name = "client_id")
    private Long clientId;

    @Column(name = "client_name")
    private String clientName;

    @Column(name = "enterprise_name")
    private String enterpriseName;

    @ManyToOne
    @JoinColumn(name = "manager_id")
    private User managerId;

    @OneToOne
    @JoinColumn(name = "client_user")
    private User clientUserId;

}
