package com.skillforge.controller;

import com.skillforge.dto.ThemeDto;
import com.skillforge.service.ThemeService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/theme")
public class ThemeController {

    @Autowired
    private ThemeService themeService;

    @GetMapping
    public ResponseEntity<ThemeDto> getTheme() {
        return ResponseEntity.ok(themeService.getTheme());
    }

    @PutMapping
    public ResponseEntity<ThemeDto> updateTheme(@Valid @RequestBody ThemeDto themeDto) {
        return ResponseEntity.ok(themeService.updateTheme(themeDto));
    }
}
