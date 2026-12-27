package com.pacsonmusicschool.backend.catalog.theme.DTOs;
import lombok.Data;

@Data
public class ThemeRequestDTO {
    private String name;
    private Long subjectId;
    private String description;
    private Integer position;
}
