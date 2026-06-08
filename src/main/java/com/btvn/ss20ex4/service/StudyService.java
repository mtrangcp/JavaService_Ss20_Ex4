package com.btvn.ss20ex4.service;

import com.btvn.ss20ex4.client.CertificateClient;
import com.btvn.ss20ex4.dto.CertificateRequest;
import com.btvn.ss20ex4.dto.CertificateResponse;
import com.btvn.ss20ex4.dto.ProgressSummaryDTO;
import com.btvn.ss20ex4.entity.Enrollment;
import com.btvn.ss20ex4.exception.CourseNotCompletedException;
import com.btvn.ss20ex4.repository.EnrollmentRepository;
import com.btvn.ss20ex4.security.CustomStudentDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StudyService {

    private final EnrollmentRepository enrollmentRepository;
    private final CertificateClient certificateClient;

    private Long getCurrentStudentId() {
        CustomStudentDetails details = (CustomStudentDetails) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        return details.getStudent().getId();
    }

    public ProgressSummaryDTO getMyProgress() {
        Long studentId = getCurrentStudentId();
        List<Enrollment> enrollments = enrollmentRepository.findAllByStudentIdWithCourse(studentId);

        // Tính tổng số bài học đã hoàn thành trên tất cả các khóa
        int totalLessonsCompleted = enrollments.stream()
                .mapToInt(Enrollment::getLessonsCompleted)
                .sum();

        // Lọc ra những khóa đã hoàn thành 100% -> Lấy tên khóa học
        List<String> graduatedCourses = enrollments.stream()
                .filter(Enrollment::isCompleted)
                .map(enrollment -> enrollment.getCourse().getTitle())
                .toList();

        return new ProgressSummaryDTO(totalLessonsCompleted, graduatedCourses);
    }

    public CertificateResponse claimCertificate(Long courseId) {
        CustomStudentDetails details = (CustomStudentDetails) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();

        Enrollment enrollment = enrollmentRepository.findByStudentIdAndCourseId(details.getStudent().getId(), courseId)
                .orElseThrow(() -> new RuntimeException("Enrollment record not found"));

        if (!enrollment.isCompleted()) {
            throw new CourseNotCompletedException("Bạn chưa hoàn thành 100% khóa học này để nhận chứng chỉ!");
        }

        CertificateRequest request = new CertificateRequest(
                details.getStudent().getFullName(),
                enrollment.getCourse().getTitle()
        );

        return certificateClient.issueCertificate(request);
    }
}