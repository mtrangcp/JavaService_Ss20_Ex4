package com.btvn.ss20ex4.controller;

import com.btvn.ss20ex4.dto.CertificateResponse;
import com.btvn.ss20ex4.dto.ProgressSummaryDTO;
import com.btvn.ss20ex4.service.StudyService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/elearning/study")
public class StudyController {

    private final StudyService studyService;

    public StudyController(StudyService studyService) {
        this.studyService = studyService;
    }

    @GetMapping("/my-progress")
    public ResponseEntity<ProgressSummaryDTO> getMyProgress() {
        return ResponseEntity.ok(studyService.getMyProgress());
    }

    @PostMapping("/{courseId}/claim-certificate")
    public ResponseEntity<CertificateResponse> claimCertificate(@PathVariable Long courseId) {
        return ResponseEntity.ok(studyService.claimCertificate(courseId));
    }
}
