package com.skillforge.controller;

import com.skillforge.dto.CareerRequiredSkillDto;
import com.skillforge.dto.CareerRoleDto;
import com.skillforge.entity.CareerRole;
import com.skillforge.repository.CareerRequiredSkillRepository;
import com.skillforge.repository.CareerRoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/careers")
public class CareerController {

    @Autowired
    private CareerRoleRepository careerRoleRepository;

    @Autowired
    private CareerRequiredSkillRepository careerRequiredSkillRepository;

    @GetMapping
    public ResponseEntity<List<CareerRoleDto>> getAllCareers() {
        List<CareerRoleDto> list = careerRoleRepository.findAll().stream()
                .map(cr -> CareerRoleDto.builder()
                        .id(cr.getId())
                        .title(cr.getTitle())
                        .description(cr.getDescription())
                        .build())
                .collect(Collectors.toList());
        return ResponseEntity.ok(list);
    }

    @GetMapping("/{id}/required-skills")
    public ResponseEntity<?> getRequiredSkills(@PathVariable("id") Long id) {
        CareerRole career = careerRoleRepository.findById(id).orElse(null);
        if (career == null) {
            return ResponseEntity.notFound().build();
        }
        
        List<CareerRequiredSkillDto> list = careerRequiredSkillRepository.findByCareerRoleId(id).stream()
                .map(crs -> CareerRequiredSkillDto.builder()
                        .skillName(crs.getSkill().getName())
                        .category(crs.getSkill().getCategory())
                        .expectedProficiency(crs.getExpectedProficiency().name())
                        .importance(crs.getImportance().name())
                        .build())
                .collect(Collectors.toList());
        return ResponseEntity.ok(list);
    }

    @Autowired
    private com.skillforge.service.SkillGapService skillGapService;

    @PostMapping("/select-career")
    public ResponseEntity<?> selectCareer(@RequestParam("title") String title) {
        try {
            com.skillforge.dto.MessageResponse msg = new com.skillforge.dto.MessageResponse("Career target updated");
            java.util.List<com.skillforge.dto.SkillGapDto> gaps = skillGapService.selectCareerTarget(title);
            return ResponseEntity.ok(gaps);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new com.skillforge.dto.MessageResponse(e.getMessage()));
        }
    }
}
