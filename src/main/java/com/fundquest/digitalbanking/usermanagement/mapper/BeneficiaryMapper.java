package com.fundquest.digitalbanking.usermanagement.mapper;

import static com.fundquest.digitalbanking.common.constant.AppConstants.DEFAULT_BANK_NAME;

import com.fundquest.digitalbanking.models.entity.UserBeneficiary;
import com.fundquest.digitalbanking.models.enumeration.BeneficiaryProductType;
import com.fundquest.digitalbanking.models.enumeration.Currency;
import com.fundquest.digitalbanking.usermanagement.dto.request.AddBeneficiaryRequest;
import com.fundquest.digitalbanking.usermanagement.dto.response.BeneficiaryResponse;
import lombok.experimental.UtilityClass;

@UtilityClass
public class BeneficiaryMapper {

  public static UserBeneficiary toEntity(AddBeneficiaryRequest request, String userId) {
    String bankName =
        (request.getBankName() != null && !request.getBankName().isBlank())
            ? request.getBankName()
            : DEFAULT_BANK_NAME;

    UserBeneficiary beneficiary = new UserBeneficiary();
    beneficiary.setUserId(userId);
    beneficiary.setAccountNumber(request.getAccountNumber());
    beneficiary.setAccountName(request.getAccountName());
    beneficiary.setProductType(
        request.getProductType() != null
            ? request.getProductType()
            : BeneficiaryProductType.SAVINGS);
    beneficiary.setCurrency(request.getCurrency() != null ? request.getCurrency() : Currency.NGN);
    beneficiary.setBankName(bankName);
    return beneficiary;
  }

  public static BeneficiaryResponse toResponse(UserBeneficiary beneficiary) {
    return BeneficiaryResponse.builder()
        .id(beneficiary.getId())
        .accountNumber(beneficiary.getAccountNumber())
        .accountName(beneficiary.getAccountName())
        .productType(beneficiary.getProductType())
        .currency(beneficiary.getCurrency())
        .bankName(beneficiary.getBankName())
        .favourite(beneficiary.getFavourite())
        .createdAt(beneficiary.getCreatedAt())
        .updatedAt(beneficiary.getUpdatedAt())
        .build();
  }
}
