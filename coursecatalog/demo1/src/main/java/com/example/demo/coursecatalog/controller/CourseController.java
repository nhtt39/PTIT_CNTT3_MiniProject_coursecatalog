package com.example.demo.coursecatalog.controller;

import com.example.demo.coursecatalog.dto.CourseRequestDTO;
import com.example.demo.coursecatalog.entity.Course;
import com.example.demo.coursecatalog.service.CourseService;
import com.example.demo.coursecatalog.service.FileStorageService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    @Autowired
    private CourseService courseService;

    @Autowired
    private FileStorageService fileStorageService;

    @GetMapping
    public ResponseEntity<Page<Course>> getAllCourses(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id,asc") String sort
    ) {

        return ResponseEntity.ok(
                courseService.getAllCourses(page, size, sort)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<Course> getCourseById(@PathVariable Long id) {

        return ResponseEntity.ok(
                courseService.getCourseById(id)
        );
    }

    @PostMapping
    public ResponseEntity<Course> createCourse(
            @Valid @RequestBody CourseRequestDTO dto
    ) {

        return new ResponseEntity<>(
                courseService.createCourse(dto),
                HttpStatus.CREATED
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<Course> updateCourse(
            @PathVariable Long id,
            @Valid @RequestBody CourseRequestDTO dto
    ) {

        return ResponseEntity.ok(
                courseService.updateCourse(id, dto)
        );
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Course> patchCourse(
            @PathVariable Long id,
            @RequestBody Map<String, Object> updates
    ) {

        return ResponseEntity.ok(
                courseService.patchCourse(id, updates)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCourse(@PathVariable Long id) {

        Course course = courseService.getCourseById(id);

        if (course.getImageUrl() != null) {
            fileStorageService.deleteFile(course.getImageUrl());
        }

        courseService.deleteCourse(id);

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/upload")
    public ResponseEntity<Course> uploadImage(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file
    ) {

        Course course = courseService.getCourseById(id);

        if (course.getImageUrl() != null) {
            fileStorageService.deleteFile(course.getImageUrl());
        }

        String fileName = fileStorageService.storeFile(file);

        course.setImageUrl(fileName);

        return ResponseEntity.ok(course);
    }

    @DeleteMapping("/{id}/image")
    public ResponseEntity<String> deleteImage(@PathVariable Long id) {

        Course course = courseService.getCourseById(id);

        if (course.getImageUrl() == null) {
            return ResponseEntity.badRequest()
                    .body("Course has no image");
        }

        fileStorageService.deleteFile(course.getImageUrl());

        course.setImageUrl(null);

        return ResponseEntity.ok("Image deleted successfully");
    }
}