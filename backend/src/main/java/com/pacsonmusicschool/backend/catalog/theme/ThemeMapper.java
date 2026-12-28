package com.pacsonmusicschool.backend.catalog.theme;

import com.pacsonmusicschool.backend.catalog.theme.DTOs.ThemeResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ThemeMapper {
    @Mapping(source = "subject.id", target="subjectId")
    @Mapping(source = "subject.name", target="subjectName")
    ThemeResponseDTO toResponseDTO(Theme theme);
}
