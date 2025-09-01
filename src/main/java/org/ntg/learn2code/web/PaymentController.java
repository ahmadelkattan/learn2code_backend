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

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@CrossOrigin(
        origins = { "http://localhost:3000" },
        methods = { RequestMethod.GET, RequestMethod.POST, RequestMethod.OPTIONS },
        allowedHeaders = { "Content-Type", "X-User-Id", "Authorization" },
        exposedHeaders = { "Location" }
)
public class PaymentController {

  private final PaymentRepository payments;
  private final UserCourseRepository userCourses;
  private final CourseRepository courses;
  private final UserRepository users;

  // ---------- DTOs ----------

  public record CheckoutRequest(
          List<Long> courseIds,
          BigDecimal amount,
          BigDecimal taxAmount,
          BigDecimal totalAmount,
          String currency,
          String method,
          String provider,
          String providerTxnId,
          String status,
          String receiptNumber,
          String cardBrand,
          String cardLast4,
          String billingName,
          String billingEmail,
          Map<String, Object> billingAddress
  ) {}

  public record CheckoutResponse(Long paymentId, String receiptNumber) {}

  // ---------- POST /api/payments/checkout ----------
  @PostMapping("/checkout")
  @Transactional
  public ResponseEntity<?> checkout(@RequestHeader("X-User-Id") Long userId,
                                    @RequestBody CheckoutRequest req) {

    if (req == null || req.courseIds() == null || req.courseIds().isEmpty()) {
      return ResponseEntity.badRequest().body(Map.of("message", "No courses provided"));
    }

    User user = users.findById(userId).orElse(null);
    if (user == null) {
      return ResponseEntity.badRequest().body(Map.of("message", "Invalid user"));
    }

    // Defaults and safety
    BigDecimal amount     = Optional.ofNullable(req.amount()).orElse(BigDecimal.ZERO);
    BigDecimal taxAmount  = Optional.ofNullable(req.taxAmount()).orElse(BigDecimal.ZERO);
    BigDecimal total      = Optional.ofNullable(req.totalAmount()).orElse(amount.add(taxAmount));
    String currency       = Optional.ofNullable(req.currency()).orElse("USD");
    String status         = Optional.ofNullable(req.status()).orElse("completed");
    String receiptNumber  = Optional.ofNullable(req.receiptNumber()).filter(s -> !s.isBlank())
            .orElseGet(() -> "LC" + UUID.randomUUID().toString().replace("-", "").substring(0, 9).toUpperCase());

    // Save payment
    Payment p = new Payment();
    p.setUser(user);
    p.setAmount(amount);
    p.setTaxAmount(taxAmount);
    p.setTotalAmount(total);
    p.setCurrency(currency);
    p.setMethod(req.method());
    p.setProvider(req.provider());
    p.setProviderTxnId(req.providerTxnId());
    p.setStatus(status);
    p.setReceiptNumber(receiptNumber);
    p.setCardBrand(req.cardBrand());
    p.setCardLast4(req.cardLast4());
    p.setBillingName(req.billingName());
    p.setBillingEmail(req.billingEmail());
    p.setBillingAddress(req.billingAddress());
    p = payments.save(p);

    // Enroll user in each purchased course (if not already)
    for (Long courseId : req.courseIds()) {
      if (courseId == null) continue;
      if (!userCourses.existsByUserIdAndCourseId(user.getId(), courseId)) {
        Course c = courses.findById(courseId).orElse(null);
        if (c != null) {
          UserCourse uc = new UserCourse();
          uc.setUser(user);
          uc.setCourse(c);
          uc.setPayment(p);
          userCourses.save(uc);
        }
      }
    }

    return ResponseEntity.ok(new CheckoutResponse(p.getId(), p.getReceiptNumber()));
  }

  // ---------- GET /api/payments/user/{userId} ----------
  // Used by the Receipts page to list a user's payments
  @GetMapping("/user/{userId}")
  public ResponseEntity<?> listUserPayments(@PathVariable Long userId) {
    if (userId == null || users.findById(userId).isEmpty()) {
      return ResponseEntity.badRequest().body(Map.of("message", "Invalid user"));
    }
    // Return as-is; shape it on the client (or add a projection DTO if you prefer)
    return ResponseEntity.ok(payments.findByUserIdOrderByCreatedAtDesc(userId));
  }
}
