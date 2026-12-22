package com.pacsonmusicschool.backend.user.account.DTOs;
import lombok.Data;


@Data
public class AccountRequestDTO {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private String telephone;
    private String profileUrl;
    private String role;
    private Boolean privacyPolicyAcceptedAt;
    private String privacyPolicyVersion;
}
