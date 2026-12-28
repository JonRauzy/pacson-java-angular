package com.pacsonmusicschool.backend.catalog.theme;

import com.pacsonmusicschool.backend.catalog.theme.DTOs.ThemeRequestDTO;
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
    public ResponseEntity<List<Theme>> findAllThemes() {
        List<Theme> themes = service.findAllThemes();
        return ResponseEntity.ok().body(themes);
    }

    // GET THEME BY ID (id)
    @GetMapping("/{id}")
    public ResponseEntity<Theme> findThemeById(@PathVariable Long id) {
        Theme theme = service.findThemeById(id);
        return ResponseEntity.ok().body(theme);
    }
     // GET THEMES BY SUBJECT ID
    @GetMapping("/search")
    public List<Theme> findThemeBySubjectId(@RequestParam Long subject) {
        List<Theme> themes = service.findThemeBySubject(subject);
        return themes;
    }

    // CREATE THEME (object)
    @PostMapping()
    public ResponseEntity<Theme> createTheme(@Valid @RequestBody ThemeRequestDTO themeDTO) {
        Theme newTheme = service.createTheme(themeDTO);
        return ResponseEntity.created(URI.create("/api/v1/theme/" + newTheme.getId())).body(newTheme);
    }

    // UPDATE THEME (object)
    @PutMapping()
    public ResponseEntity<Theme> updateTheme(@Valid @RequestBody ThemeUpdateDTO themeDTO) {
        Theme updatedTheme = service.updateTheme(themeDTO);
        return ResponseEntity.ok().body(updatedTheme);
    }

    // ACTIVE / INACTIVE
    @PatchMapping()
    ResponseEntity<Theme> switchThemeActive(@RequestParam Long id, @RequestParam Boolean active) {
        Theme theme = service.switchThemeActive(id, active);
        return ResponseEntity.ok().body(theme);
    }
}

