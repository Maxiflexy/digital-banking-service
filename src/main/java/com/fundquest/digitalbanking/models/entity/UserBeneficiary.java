package com.fundquest.digitalbanking.models.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fundquest.digitalbanking.common.entity.BaseEntity;
import com.fundquest.digitalbanking.models.enumeration.BeneficiaryProductType;
import com.fundquest.digitalbanking.models.enumeration.Currency;
import com.fundquest.digitalbanking.models.enumeration.converter.BeneficiaryProductTypeConverter;
import com.fundquest.digitalbanking.models.enumeration.converter.CurrencyConverter;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

@Entity
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
@Table(name = "user_beneficiaries")
@EqualsAndHashCode(callSuper = false)
@SQLRestriction("deleted = false")
@SQLDelete(sql = "UPDATE user_beneficiaries SET deleted = true WHERE id=? AND version=?")
public class UserBeneficiary extends BaseEntity {

  @NotNull @Column(name = "user_id", nullable = false, length = 26)
  private String userId;

  @NotNull @Column(name = "account_number", nullable = false, length = 20)
  private String accountNumber;

  @NotNull @Column(name = "account_name", nullable = false, length = 200)
  private String accountName;

  @NotNull @Convert(converter = BeneficiaryProductTypeConverter.class)
  @Column(name = "product_type", nullable = false, length = 20)
  private BeneficiaryProductType productType = BeneficiaryProductType.SAVINGS;

  @NotNull @Convert(converter = CurrencyConverter.class)
  @Column(name = "currency", nullable = false, length = 10)
  private Currency currency = Currency.NGN;

  @NotNull @Column(name = "bank_name", nullable = false, length = 100)
  private String bankName = "FundQuest";

  @NotNull @Column(nullable = false)
  private Boolean favourite = false;
}
