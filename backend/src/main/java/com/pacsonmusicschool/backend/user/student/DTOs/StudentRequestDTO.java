package com.pacsonmusicschool.backend.user.student.DTOs;

import com.pacsonmusicschool.backend.user.student.AgeGroup;
import com.pacsonmusicschool.backend.user.student.Relationship;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record StudentRequestDTO(

    @NotBlank
    @Size(max = 100)
    String firstName, 

    @NotBlank
    @Size(max = 100)
    String lastName, 

    @NotNull
    Relationship relationship, 

    @NotNull
    AgeGroup ageGroup
) {
}
