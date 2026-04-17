package com.althaf.solvit.payment.repository;
import com.althaf.solvit.payment.entity.SolvitPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface SolvitPaymentRepository extends JpaRepository<SolvitPayment, String> {
    Optional<SolvitPayment> findByRazorpayOrderId(String razorpayOrderId);
    List<SolvitPayment> findByProblemId(String problemId);
    List<SolvitPayment> findBySolverId(String solverId);
}
