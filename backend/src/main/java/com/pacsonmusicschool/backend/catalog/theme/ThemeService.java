package com.pacsonmusicschool.backend.catalog.theme;

import com.pacsonmusicschool.backend.catalog.theme.DTOs.ThemeResponseDTO;
import com.pacsonmusicschool.backend.catalog.theme.DTOs.ThemeUpdateDTO;
import com.pacsonmusicschool.backend.common.exception.BusinessRuleException;
import lombok.extern.log4j.Log4j2;
import org.springframework.util.StringUtils;
import com.pacsonmusicschool.backend.catalog.subject.Subject;
import com.pacsonmusicschool.backend.catalog.subject.SubjectService;
import com.pacsonmusicschool.backend.catalog.theme.DTOs.ThemeRequestDTO;
import com.pacsonmusicschool.backend.common.exception.NotFoundException;
import com.pacsonmusicschool.backend.common.exception.builder.ErrorCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Log4j2
@Service
public class ThemeService {
    private final ThemeRepository repo;
    private final SubjectService subjectService;
    private final ThemeMapper mapper;

    public ThemeService(ThemeRepository repo, SubjectService subjectService, ThemeMapper mapper) {
        this.repo = repo;
        this.subjectService = subjectService;
        this.mapper = mapper;
    }

    // GET ALL
    public List<ThemeResponseDTO> findAllThemes() {
        List<Theme> themes = repo.findAll();
        return themes.stream().map(mapper::toResponseDTO).collect(Collectors.toList());
    }

    // GET BY ID => ThemeResponseDTO
    public ThemeResponseDTO findThemeById(Long id) {
        Theme theme = repo.findById(id).orElseThrow(() -> new NotFoundException(ErrorCode.ENTITY_NOT_FOUND, "Theme not found: " + id));
        return mapper.toResponseDTO(theme);
    }
    // GET BY ID => Theme
    private Theme findThemeEntityById(Long id) {
        Theme theme = repo.findById(id).orElseThrow(() -> new NotFoundException(ErrorCode.ENTITY_NOT_FOUND, "Theme not found: " + id));
        return theme;
    }

    // GET BY NAME
    public ThemeResponseDTO findThemeByName(String name) {
        Theme theme = repo.findByName(name).orElseThrow(() -> new NotFoundException(ErrorCode.ENTITY_NOT_FOUND, "Theme not found: " + name));
        return mapper.toResponseDTO(theme);
    }

    // GET BY SUBJECT => ThemeResponseDTO
    public List<ThemeResponseDTO> findThemeBySubject(long subjectId) {
        List<Theme> themes = repo.findBySubjectId(subjectId);
        return themes.stream().map(mapper::toResponseDTO).collect(Collectors.toList());
    }

    // GET BY SUBJECT ENTITY => Theme
    private List<Theme> findThemeEntityBySubject(long subjectId) {
        return repo.findBySubjectId(subjectId);
    }

    // CREATE
    @Transactional
    public ThemeResponseDTO createTheme(ThemeRequestDTO themeDTO) {
        Long subjectId = themeDTO.getSubjectId();
        Subject subject = subjectService.findSubjectEntityById(subjectId);
        log.info("Subject id = " + subjectId);
        // Exactly 4 themes per subject.
        List<Theme> themes = this.findThemeEntityBySubject(subjectId);
        // TODO Retrieve 4 from school settings.
        if (themes.size() >= 4) {
            throw new BusinessRuleException(ErrorCode.SUBJECT_THEME_LIMIT_REACHED, subject.getName() + " has already " + themes.size() + " themes.");
        }
        // Position range/uniqueness rules.
        if (themes.stream().anyMatch(theme -> theme.getPosition() == themeDTO.getPosition())) {
            throw new BusinessRuleException(ErrorCode.THEME_UNIQUE_CONSTRAINT, themeDTO.getPosition() + " is already taken.");
        }

        Theme theme = new Theme(
                themeDTO.getName(),
                subject
        );

        if (StringUtils.hasText(themeDTO.getDescription())) {
            theme.setDescription(themeDTO.getDescription());
        }
        theme.setPosition(themeDTO.getPosition());
        theme.setActive(true);
        Theme createdTheme = repo.save(theme);
        return mapper.toResponseDTO(createdTheme);
    }

    // UPDATE
    public ThemeResponseDTO updateTheme(ThemeUpdateDTO themeDTO) {
        Long id = themeDTO.getId();
        Theme theme = this.findThemeEntityById(id);
        if (themeDTO.getSubjectId() != null) {
            Subject subject = subjectService.findSubjectEntityById(themeDTO.getSubjectId());
            theme.setSubject(subject);
        }
        if (StringUtils.hasText(themeDTO.getDescription())) {
            theme.setDescription(themeDTO.getDescription());
        }
        if (themeDTO.getName() != null) {
            theme.setName(themeDTO.getName());
        }
        if (themeDTO.getPosition() != null) {
            theme.setPosition(themeDTO.getPosition());
        }
        if (themeDTO.getActive() != null) {
            theme.setActive(themeDTO.getActive());
        }
        Theme updatedTheme = repo.save(theme);
        return mapper.toResponseDTO(updatedTheme);
    }

    // PATCH SWITCH ACTIVE / INACTIVE
    public ThemeResponseDTO switchThemeActive(Long id, Boolean active) {
        Theme theme = this.findThemeEntityById(id);
        theme.setActive(active);
        Theme updatedTheme = repo.save(theme);
        return mapper.toResponseDTO(updatedTheme);
    }
}
