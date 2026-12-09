package com.skillforge.controller;

import com.skillforge.dto.StudentProfileDto;
import com.skillforge.service.StudentProfileService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    @Autowired
    private StudentProfileService studentProfileService;

    @GetMapping
    public ResponseEntity<StudentProfileDto> getProfile() {
        StudentProfileDto dto = studentProfileService.getProfile();
        return ResponseEntity.ok(dto);
    }

    @PutMapping
    public ResponseEntity<StudentProfileDto> updateProfile(@Valid @RequestBody StudentProfileDto dto) {
        StudentProfileDto updatedDto = studentProfileService.updateProfile(dto);
        return ResponseEntity.ok(updatedDto);
    }
}
