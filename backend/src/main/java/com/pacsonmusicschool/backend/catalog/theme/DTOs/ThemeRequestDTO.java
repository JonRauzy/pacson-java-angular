package com.pacsonmusicschool.backend.catalog.theme.DTOs;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ThemeRequestDTO {
    @NotBlank
    private String name;
    @NotNull
    private Long subjectId;
    private String description;
    @NotNull
    @Min(1)
    @Max(4)
    private Integer position;
}
