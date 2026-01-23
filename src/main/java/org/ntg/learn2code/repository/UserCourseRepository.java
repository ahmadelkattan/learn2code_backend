// src/main/java/org/ntg/learn2code/repository/UserCourseRepository.java
package org.ntg.learn2code.repository;

import org.ntg.learn2code.model.UserCourse;
import org.ntg.learn2code.model.Course;
import org.ntg.learn2code.dto.CourseDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface UserCourseRepository extends JpaRepository<UserCourse, Long> {

  // Return full Course entities (includes imageUrl)
  @Query("select uc.course from UserCourse uc where uc.user.id = :userId order by uc.course.id asc")
  List<Course> findCoursesByUserId(@Param("userId") Long userId);

  List<UserCourse> findByUserId(Long userId);

  // DTO projections — include imageUrl (5th arg)
  @Query("""
         select new org.ntg.learn2code.dto.CourseDto(
           c.id, c.title, c.description, c.price, c.imageUrl
         )
         from UserCourse uc join uc.course c
         where uc.user.id = :userId
         order by c.id asc
         """)
  List<CourseDto> findCourseDtosByUserId(@Param("userId") Long userId);

  // DTO projections filtered by student — include imageUrl (5th arg)
  @Query("""
         select new org.ntg.learn2code.dto.CourseDto(
           c.id, c.title, c.description, c.price, c.imageUrl
         )
         from UserCourse uc join uc.course c
         where uc.user.id = :userId and uc.student.id = :studentId
         order by c.id asc
         """)
  List<CourseDto> findCourseDtosByUserIdAndStudentId(@Param("userId") Long userId,
                                                     @Param("studentId") Long studentId);

  boolean existsByUserIdAndCourseId(Long userId, Long courseId);

  // idempotency per student
  boolean existsByUserIdAndCourseIdAndStudentId(Long userId, Long courseId, Long studentId);

  // per-student counts
  long countByStudentId(Long studentId);
}
