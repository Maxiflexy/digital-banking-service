package com.fundquest.digitalbanking.vas.entity;

import com.fundquest.digitalbanking.common.entity.BaseEntity;
import com.fundquest.digitalbanking.vas.enumeration.VasTransactionStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Table(name = "vas_transactions")
@Getter
@Setter
@SQLRestriction("deleted = false")
@SQLDelete(sql = "UPDATE vas_transactions SET deleted = true WHERE id=? AND version=?")
public class VasTransaction extends BaseEntity {

  @Column(name = "user_id", nullable = false, length = 26)
  private String userId;

  @Column(name = "payment_reference", nullable = false, length = 60, unique = true)
  private String paymentReference;

  @Column(name = "transaction_id", length = 100)
  private String transactionId;

  @Column(name = "biller_group_slug", length = 50)
  private String billerGroupSlug;

  @Column(name = "biller_slug", length = 100)
  private String billerSlug;

  @Column(name = "biller_name", length = 150)
  private String billerName;

  @Column(name = "package_slug", length = 100)
  private String packageSlug;

  @Column(name = "package_name", length = 150)
  private String packageName;

  @Column(name = "customer_id", nullable = false, length = 100)
  private String customerId;

  @Column(name = "customer_name", length = 200)
  private String customerName;

  @Column(name = "customer_address", length = 500)
  private String customerAddress;

  @Column(name = "phone_number", length = 20)
  private String phoneNumber;

  @Column(name = "amount", nullable = false, precision = 19, scale = 4)
  private BigDecimal amount;

  @Column(name = "convenience_fee", precision = 19, scale = 4)
  private BigDecimal convenienceFee;

  @Enumerated(EnumType.STRING)
  @Column(name = "status", nullable = false, length = 20)
  private VasTransactionStatus status = VasTransactionStatus.PENDING;

  @Column(name = "status_code", length = 10)
  private String statusCode;

  @Column(name = "narration", length = 500)
  private String narration;

  @Column(name = "customer_message", length = 500)
  private String customerMessage;

  @Column(name = "token", length = 100)
  private String token;

  @Column(name = "units_purchased", length = 20)
  private String unitsPurchased;

  @Column(name = "cba_reference", length = 100)
  private String cbaReference;

  @Column(name = "bypass", nullable = false)
  private boolean bypass = false;
}
