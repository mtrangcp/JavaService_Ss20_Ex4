package com.btvn.ss20ex4.config;

import com.btvn.ss20ex4.entity.Course;
import com.btvn.ss20ex4.repository.CourseRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final CourseRepository courseRepository;

    public DataInitializer(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        if (courseRepository.count() == 0) {
            Course c1 = new Course(); c1.setTitle("Lập trình Java BootCamp"); c1.setTotalLessons(40);
            Course c2 = new Course(); c2.setTitle("Cấu trúc dữ liệu & Giải thuật"); c2.setTotalLessons(25);
            courseRepository.saveAll(List.of(c1, c2));
        }
    }
}