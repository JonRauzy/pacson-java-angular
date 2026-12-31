package com.pacsonmusicschool.backend.catalog.theme.DTOs;
import com.pacsonmusicschool.backend.catalog.subject.Subject;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ThemeResponseDTO {
    private Long id;
    private Long subjectId;
    private String subjectName;
    private Integer position;
    private String name;
    private String description;
    private Boolean active;
}
