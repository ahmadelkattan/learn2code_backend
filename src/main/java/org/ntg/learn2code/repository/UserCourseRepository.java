package org.ntg.learn2code.repository;

import org.ntg.learn2code.model.UserCourse;
import org.ntg.learn2code.model.Course;
import org.ntg.learn2code.dto.CourseDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface UserCourseRepository extends JpaRepository<UserCourse, Long> {

  // Already had this:
  @Query("select uc.course from UserCourse uc where uc.user.id = :userId")
  List<Course> findCoursesByUserId(@Param("userId") Long userId);

  // Add a straight entity finder if you need the whole link rows:
  List<UserCourse> findByUserId(Long userId);

  // Optional: return DTOs directly (saves mapping in controller)
  @Query("""
         select new org.ntg.learn2code.dto.CourseDto(c.id, c.title, c.description, c.price)
         from UserCourse uc join uc.course c
         where uc.user.id = :userId
         """)
  List<CourseDto> findCourseDtosByUserId(@Param("userId") Long userId);

  boolean existsByUserIdAndCourseId(Long userId, Long courseId);
}
