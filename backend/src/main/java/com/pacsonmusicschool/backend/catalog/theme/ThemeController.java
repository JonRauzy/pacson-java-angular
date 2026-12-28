package com.pacsonmusicschool.backend.catalog.theme;

import com.pacsonmusicschool.backend.catalog.theme.DTOs.ThemeRequestDTO;
import com.pacsonmusicschool.backend.catalog.theme.DTOs.ThemeResponseDTO;
import com.pacsonmusicschool.backend.catalog.theme.DTOs.ThemeUpdateDTO;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/theme")
public class ThemeController {

    private final ThemeService service;

    public ThemeController(ThemeService service) {
        this.service = service;
    }

    // GET ALL THEMES
    @GetMapping
    public ResponseEntity<List<ThemeResponseDTO>> findAllThemes() {
        List<ThemeResponseDTO> themes = service.findAllThemes();
        return ResponseEntity.ok().body(themes);
    }

    // GET THEME BY ID (id)
    @GetMapping("/{id}")
    public ResponseEntity<ThemeResponseDTO> findThemeById(@PathVariable Long id) {
        ThemeResponseDTO theme = service.findThemeById(id);
        return ResponseEntity.ok().body(theme);
    }
     // GET THEMES BY SUBJECT ID
    @GetMapping("/search")
    public List<ThemeResponseDTO> findThemeBySubjectId(@RequestParam Long subject) {
        List<ThemeResponseDTO> themes = service.findThemeBySubject(subject);
        return themes;
    }

    // CREATE THEME (object)
    @PostMapping()
    public ResponseEntity<ThemeResponseDTO> createTheme(@Valid @RequestBody ThemeRequestDTO themeDTO) {
        ThemeResponseDTO newTheme = service.createTheme(themeDTO);
        return ResponseEntity.created(URI.create("/api/v1/theme/" + newTheme.getId())).body(newTheme);
    }

    // UPDATE THEME (object)
    @PutMapping()
    public ResponseEntity<ThemeResponseDTO> updateTheme(@Valid @RequestBody ThemeUpdateDTO themeDTO) {
        ThemeResponseDTO updatedTheme = service.updateTheme(themeDTO);
        return ResponseEntity.ok().body(updatedTheme);
    }

    // ACTIVE / INACTIVE
    @PatchMapping()
    ResponseEntity<ThemeResponseDTO> switchThemeActive(@RequestParam Long id, @RequestParam Boolean active) {
        ThemeResponseDTO theme = service.switchThemeActive(id, active);
        return ResponseEntity.ok().body(theme);
    }
}

