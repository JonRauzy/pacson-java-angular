package com.pacsonmusicschool.backend.user.student;

public record StudentResponseDTO(
    Long id,
    String firstName,
    String lastName,
    Relationship relationship,
    AgeGroup ageGroup,
    boolean active
) {
}