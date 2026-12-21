package com.pacsonmusicschool.backend.user.account.DTOs;
import lombok.Data;

import java.time.Instant;

@Data
public class AccountRequestDTO {
    private String firstName;
    private String lastName;
    private String email;
    private String telephone;
    private String role;
    private Boolean privacyPolicyAcceptedAt;
    private String privacyPolicyVersion;
}
