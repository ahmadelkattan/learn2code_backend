// src/main/java/org/ntg/learn2code/web/MyCoursesController.java
package org.ntg.learn2code.web;

import org.ntg.learn2code.dto.CourseDto;
import org.ntg.learn2code.repository.UserCourseRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = {"http://localhost:3000"})
public class MyCoursesController {

    private final UserCourseRepository userCourses;

    public MyCoursesController(UserCourseRepository userCourses) {
        this.userCourses = userCourses;
    }

    // "My Courses" — return DTOs that include imageUrl
    @GetMapping("/me/courses")
    public List<CourseDto> myCourses(@RequestHeader("X-User-Id") Long userId,
                                     @RequestParam(value = "studentId", required = false) Long studentId) {
        if (studentId != null) {
            return userCourses.findCourseDtosByUserIdAndStudentId(userId, studentId);
        }
        return userCourses.findCourseDtosByUserId(userId);
    }
}
