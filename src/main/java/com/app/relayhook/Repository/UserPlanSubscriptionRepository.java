package com.app.relayhook.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.app.relayhook.Models.UserPlanSubscription;

@Repository
public interface UserPlanSubscriptionRepository extends JpaRepository<UserPlanSubscription, Long> {

    List<UserPlanSubscription> findByUser_IdOrderByCreatedAtDesc(Long userId);

    Optional<UserPlanSubscription> findByIdAndUser_Id(Long id, Long userId);

    Optional<UserPlanSubscription> findByRazorpayOrderId(String razorpayOrderId);

    Optional<UserPlanSubscription> findByRazorpayPaymentId(String razorpayPaymentId);

    Optional<UserPlanSubscription> findByRazorpaySubscriptionId(String razorpaySubscriptionId);
}
