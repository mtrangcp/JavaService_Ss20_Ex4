package com.btvn.ss20ex4.repository;

import com.btvn.ss20ex4.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
public interface CourseRepository extends JpaRepository<Course, Long> {}