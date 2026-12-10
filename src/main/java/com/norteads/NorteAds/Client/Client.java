package com.norteads.NorteAds.Client;

import com.norteads.NorteAds.User.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "clients")
@Getter
@Setter
public class Client {

    @Id
    @Column(name = "client_id")
    private Long clientId;

    @Column(name = "client_name")
    private String clientName;

    @Column(name = "client_email")
    private String clientUserEmail;

    @Column(name = "enterprise_name")
    private String enterpriseName;

    @ManyToOne
    @JoinColumn(name = "manager_id")
    private User managerId;

    @OneToOne
    @JoinColumn(name = "client_user")
    private User clientUserId;


}
