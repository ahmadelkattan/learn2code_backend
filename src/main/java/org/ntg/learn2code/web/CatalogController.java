package org.ntg.learn2code.web;

import lombok.RequiredArgsConstructor;
import org.ntg.learn2code.model.Course;
import org.ntg.learn2code.repository.CourseRepository;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(origins = { "http://localhost:3000" })
public class CatalogController {

  private final CourseRepository courseRepo;

  // Public storefront — return Course entities (includes imageUrl) for the frontend
  @GetMapping(value = "/courses", produces = MediaType.APPLICATION_JSON_VALUE)
  public List<Course> listAllActive() {
    // either call the ordered one if present, or fallback to the simple one
    List<Course> active = courseRepo.findAllByIsActiveTrueOrderByIdAsc();
    return active.isEmpty() ? courseRepo.findByIsActiveTrue() : active;
  }
}
