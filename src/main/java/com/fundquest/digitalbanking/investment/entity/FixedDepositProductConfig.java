package com.fundquest.digitalbanking.investment.entity;

import com.fundquest.digitalbanking.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Table(name = "fixed_deposit_product_config")
@Getter
@Setter
@SQLRestriction("deleted = false")
public class FixedDepositProductConfig extends BaseEntity {

  @Column(name = "mm_deal_id", nullable = false, length = 50)
  private String mmDealId;

  @Column(name = "product_name", nullable = false, length = 100)
  private String productName;

  @Column(name = "pccode", nullable = false, length = 50)
  private String pccode;

  @Column(name = "interest_rate", nullable = false, precision = 7, scale = 4)
  private BigDecimal interestRate;

  @Column(name = "withholding_tax_rate", nullable = false, precision = 7, scale = 4)
  private BigDecimal withholdingTaxRate;

  @Column(name = "penal_rate", nullable = false, precision = 7, scale = 4)
  private BigDecimal penalRate = BigDecimal.ZERO;

  @Column(name = "min_amount", nullable = false, precision = 19, scale = 4)
  private BigDecimal minAmount;

  @Column(name = "max_amount", precision = 19, scale = 4)
  private BigDecimal maxAmount;

  @Column(name = "min_tenor_days", nullable = false)
  private Integer minTenorDays;

  @Column(name = "max_tenor_days", nullable = false)
  private Integer maxTenorDays;

  @Column(name = "is_active", nullable = false)
  private Boolean isActive = true;
}
