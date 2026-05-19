package com.example.demo.coursecatalog.repository;

import com.example.demo.coursecatalog.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository extends JpaRepository<Course, Long> {
}