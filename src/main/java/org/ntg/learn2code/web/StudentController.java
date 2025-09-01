package org.ntg.learn2code.web;

import lombok.RequiredArgsConstructor;
import org.ntg.learn2code.model.Course;
import org.ntg.learn2code.model.Payment;
import org.ntg.learn2code.model.User;
import org.ntg.learn2code.model.UserCourse;
import org.ntg.learn2code.repository.CourseRepository;
import org.ntg.learn2code.repository.PaymentRepository;
import org.ntg.learn2code.repository.UserCourseRepository;
import org.ntg.learn2code.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.ntg.learn2code.model.StudentProfile;
import org.ntg.learn2code.repository.StudentProfileRepository;
import java.util.List;
import java.util.Map;
import java.util.Optional;



// StudentController.java
@RestController
@RequestMapping("/api/parents")
@CrossOrigin(origins = {"http://localhost:3000"})
@RequiredArgsConstructor
public class StudentController {

    private final UserRepository users;
    private final StudentProfileRepository students;

    public record CreateStudentReq(String name, Integer age, String avatarUrl) {}

    @GetMapping("/me/students")
    public List<StudentProfile> myStudents(@RequestHeader("X-User-Id") Long parentId) {
        return students.findByParentUserIdOrderByCreatedAtDesc(parentId);
    }

    @PostMapping("/me/students")
    public StudentProfile create(@RequestHeader("X-User-Id") Long parentId,
                                 @RequestBody CreateStudentReq req) {
        var parent = users.findById(parentId).orElseThrow();
        var s = new StudentProfile();
        s.setParentUser(parent);
        s.setName(req.name());
        s.setAge(req.age());
        s.setAvatarUrl(req.avatarUrl());
        return students.save(s);
    }
}
