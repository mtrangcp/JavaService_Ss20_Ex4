package com.btvn.ss20ex4.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data @Builder
public class ProgressSummaryDTO {
    private Integer totalLessonsCompleted;
    private List<String> graduatedCourses;
}
