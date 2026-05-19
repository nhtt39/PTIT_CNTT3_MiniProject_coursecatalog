package com.example.demo.coursecatalog.service;

import com.example.demo.coursecatalog.dto.CourseRequestDTO;
import com.example.demo.coursecatalog.entity.Course;
import com.example.demo.coursecatalog.exception.ResourceNotFoundException;
import com.example.demo.coursecatalog.repository.CourseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class CourseService {

    @Autowired
    private CourseRepository courseRepository;

    public Page<Course> getAllCourses(int page, int size, String sort) {

        String[] sortParams = sort.split(",");

        Sort.Direction direction = sortParams[1].equalsIgnoreCase("desc")
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(direction, sortParams[0])
        );

        return courseRepository.findAll(pageable);
    }

    public Course getCourseById(Long id) {

        return courseRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Course not found"));
    }

    public Course createCourse(CourseRequestDTO dto) {

        Course course = new Course();

        course.setName(dto.getName());
        course.setDescription(dto.getDescription());
        course.setPrice(dto.getPrice());

        return courseRepository.save(course);
    }

    public Course updateCourse(Long id, CourseRequestDTO dto) {

        Course course = getCourseById(id);

        course.setName(dto.getName());
        course.setDescription(dto.getDescription());
        course.setPrice(dto.getPrice());

        return courseRepository.save(course);
    }

    public Course patchCourse(Long id, Map<String, Object> updates) {

        Course course = getCourseById(id);

        if (updates.containsKey("name")) {
            course.setName((String) updates.get("name"));
        }

        if (updates.containsKey("description")) {
            course.setDescription((String) updates.get("description"));
        }

        if (updates.containsKey("price")) {
            course.setPrice(Double.valueOf(updates.get("price").toString()));
        }

        return courseRepository.save(course);
    }

    public void deleteCourse(Long id) {

        Course course = getCourseById(id);

        courseRepository.delete(course);
    }
}