package com.pacsonmusicschool.backend.catalog.theme.DTOs;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ThemeUpdateDTO {
    @NotNull
    private Long id;
    private String name;
    private Long subjectId;
    private String description;
    private Integer position;
    private Boolean active;
}
