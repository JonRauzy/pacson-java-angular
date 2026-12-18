package com.pacsonmusicschool.backend.user.student.DTOs;

import com.pacsonmusicschool.backend.user.student.AgeGroup;
import com.pacsonmusicschool.backend.user.student.Relationship;

public record StudentResponseDTO(
    Integer id,
    String firstName,
    String lastName,
    Relationship relationship,
    AgeGroup ageGroup,
    boolean active
) {
}