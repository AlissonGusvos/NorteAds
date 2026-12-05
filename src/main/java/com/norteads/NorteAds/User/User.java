package com.norteads.NorteAds.User;

import com.norteads.NorteAds.User.Type.UserLevel;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "users")
@Getter
@Setter
public class User {

    @Id
    private Long id;

    @Column(name = "user_name")
    private String userName;

    private String email;

    @Column(name = "pass_hash")
    private String passHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "user_level")
    private UserLevel userLevel;
}
