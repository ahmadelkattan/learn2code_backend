package org.ntg.learn2code.repository;

import org.ntg.learn2code.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    //Optional<Payment> findByReceiptNumber(String receiptNumber);
    List<Payment> findByUserIdOrderByCreatedAtDesc(Long userId);
}
