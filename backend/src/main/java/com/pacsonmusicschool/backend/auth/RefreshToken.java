package com.pacsonmusicschool.backend.auth;

import com.pacsonmusicschool.backend.user.account.Account;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Getter
@Setter
@Table(name = "refresh_tokens")
public class RefreshToken {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

   @ManyToOne
   @JoinColumn(name = "user_id", nullable = false)
   private Account user;

   @Column(nullable = false, unique = true)
   private String token;

   @Column(nullable = false)
   private Instant expiresAt;

   @Column(name = "is_revoked", nullable = false)
   private boolean revoked = false;

}
