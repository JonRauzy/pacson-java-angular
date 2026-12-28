package com.pacsonmusicschool.backend.catalog.theme;

import com.pacsonmusicschool.backend.catalog.theme.DTOs.ThemeUpdateDTO;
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
    // private final ThemeMapper mapper;
    // private final RoomService roomService;

    public ThemeService(ThemeRepository repo, SubjectService subjectService) {
        this.repo = repo;
        this.subjectService = subjectService;
        // this.mapper = mapper;
        // this.roomService = roomService;
    }

    // GET ALL
    public List<Theme> findAllThemes() {
        List<Theme> themes = repo.findAll();
        // return themes.stream().map(mapper::toResponseDTO).collect(Collectors.toList());
        return themes;
    }

    // GET BY ID
    public Theme findThemeById(Long id) {
        Theme theme = repo.findById(id).orElseThrow(() -> new NotFoundException(ErrorCode.ENTITY_NOT_FOUND, "Theme not found: " + id));
        return theme;
        //return mapper.toResponseDTO(theme);
    }

    // GET BY NAME
    public Theme findThemeByName(String name) {
        Theme theme = repo.findByName(name).orElseThrow(() -> new NotFoundException(ErrorCode.ENTITY_NOT_FOUND, "Theme not found: " + name));
        return theme;
        // return mapper.toResponseDTO(theme);
    }

    // GET BY SUBJECT
    public List<Theme> findThemeBySubject(long subjectId) {
       // Subject subject = subjectService.findSubjectEntityById(subjectId);
        return repo.findBySubjectId(subjectId);
        // return mapper.toResponseDTO(theme);
    }


    // CREATE
    @Transactional
    public Theme createTheme(ThemeRequestDTO themeDTO) {

        Subject subject = subjectService.findSubjectEntityById(themeDTO.getSubjectId());
        log.info(subject);

        Theme theme = new Theme(
                themeDTO.getName(),
                subject
        );
        log.info(theme);
        if (StringUtils.hasText(themeDTO.getDescription())) {
            theme.setDescription(themeDTO.getDescription());
        }
        theme.setPosition(themeDTO.getPosition());
        theme.setActive(true);
        Theme createdTheme = repo.save(theme);
        return createdTheme;
        // return mapper.toResponseDTO(createdTheme);
    }

    // UPDATE
    public Theme updateTheme(ThemeUpdateDTO themeDTO) {
        Theme theme = this.findThemeById(themeDTO.getId());
        Subject subject = subjectService.findSubjectEntityById(themeDTO.getSubjectId());
        if (StringUtils.hasText(themeDTO.getDescription())) {
            theme.setDescription(themeDTO.getDescription());
        }
        theme.setSubject(subject);
        theme.setName(themeDTO.getName());
        theme.setPosition(themeDTO.getPosition());
        theme.setActive(themeDTO.getActive());
        Theme updatedTheme = repo.save(theme);
        return updatedTheme;
    }

    // PATCH SWITCH ACTIVE / INACTIVE
    public Theme switchThemeActive(Long id, Boolean active) {
        Theme theme = this.findThemeById(id);
        theme.setActive(active);
        Theme updatedTheme = repo.save(theme);
        return updatedTheme;
    }

}
