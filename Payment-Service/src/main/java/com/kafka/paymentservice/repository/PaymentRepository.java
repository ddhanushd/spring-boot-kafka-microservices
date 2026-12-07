package com.kafka.paymentservice.repository;

import com.kafka.paymentservice.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByEventId(String eventId);

    @Modifying
    @Transactional
    @Query(value = """
        INSERT INTO payments
        (event_id, order_id, amount, status, created_at)
        VALUES
        (:eventId, :orderId, :amount, 'SUCCESS', CURRENT_TIMESTAMP)
        ON CONFLICT (event_id) DO NOTHING
        """, nativeQuery = true)
    int insertIfAbsent(
            @Param("eventId") String eventId,
            @Param("orderId") String orderId,
            @Param("amount") BigDecimal amount
    );
}
