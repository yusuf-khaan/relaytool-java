package com.app.relayhook.Models;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.UpdateTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.vladmihalcea.hibernate.type.json.JsonType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserPlanSubscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnore
    private Users user;

    @ManyToOne(fetch = FetchType.EAGER)
    private MasterPlan masterPlan;

    @Column(nullable = false)
    private String status = "INITIATED";

    @Column(nullable = false)
    private String paymentStatus = "CREATED";

    @Column(nullable = false)
    private String type = "RECURRING";

    @Column(nullable = false)
    private String billingCycleUnit = "MONTH";

    @Column(nullable = false)
    private Integer billingCycleCount = 1;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false)
    private String currency = "INR";

    private LocalDateTime startDate;

    private LocalDateTime endDate;

    private LocalDateTime nextBillingDate;

    private LocalDateTime trialStartDate;

    private LocalDateTime trialEndDate;

    private LocalDateTime cancelledAt;

    private LocalDateTime lastPaymentAt;

    @Column(unique = true)
    private String razorpayOrderId;

    private String razorpayPaymentId;

    private String razorpaySubscriptionId;

    private String razorpayInvoiceId;

    private String razorpaySignature;

    private String externalCustomerId;

    private String source = "RAZORPAY";

    @Column(columnDefinition = "TEXT")
    private String remarks;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> metadata;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
