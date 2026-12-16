package com.fundquest.digitalbanking.usermanagement.service;

import static com.fundquest.digitalbanking.common.constant.ErrorConstants.BENEFICIARY_NOT_FOUND;
import static com.fundquest.digitalbanking.common.constant.ErrorConstants.DUPLICATE_BENEFICIARY;
import static com.fundquest.digitalbanking.common.constant.ErrorConstants.MSG_BENEFICIARY_NOT_FOUND;
import static com.fundquest.digitalbanking.common.constant.ErrorConstants.MSG_DUPLICATE_BENEFICIARY;
import static com.fundquest.digitalbanking.util.SecurityUtil.getCurrentUserId;

import com.fundquest.digitalbanking.exception.BadRequestException;
import com.fundquest.digitalbanking.exception.ResourceNotFoundException;
import com.fundquest.digitalbanking.models.entity.UserBeneficiary;
import com.fundquest.digitalbanking.repository.UserBeneficiaryRepository;
import com.fundquest.digitalbanking.usermanagement.dto.request.AddBeneficiaryRequest;
import com.fundquest.digitalbanking.usermanagement.dto.response.BeneficiaryResponse;
import com.fundquest.digitalbanking.usermanagement.mapper.BeneficiaryMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class BeneficiaryService {

  private static final int PAGE_SIZE = 10;

  private final UserBeneficiaryRepository userBeneficiaryRepository;

  @Transactional
  public void addBeneficiary(AddBeneficiaryRequest request) {
    String userId = getCurrentUserId();

    UserBeneficiary beneficiary = BeneficiaryMapper.toEntity(request, userId);

    boolean exists =
        userBeneficiaryRepository.existsByUserIdAndAccountNumberAndBankName(
            userId, beneficiary.getAccountNumber(), beneficiary.getBankName());

    if (exists) {
      throw new BadRequestException(MSG_DUPLICATE_BENEFICIARY, DUPLICATE_BENEFICIARY);
    }

    UserBeneficiary saved = userBeneficiaryRepository.save(beneficiary);
    log.info(
        "Beneficiary added for user {}: account {} at {}",
        userId,
        saved.getAccountNumber(),
        saved.getBankName());
  }

  @Transactional
  public void deleteBeneficiary(String id) {
    String userId = getCurrentUserId();

    UserBeneficiary beneficiary =
        userBeneficiaryRepository
            .findByIdAndUserId(id, userId)
            .orElseThrow(
                () ->
                    new ResourceNotFoundException(
                        MSG_BENEFICIARY_NOT_FOUND, BENEFICIARY_NOT_FOUND));

    userBeneficiaryRepository.delete(beneficiary);
    log.info("Beneficiary {} soft-deleted for user {}", id, userId);
  }

  @Transactional
  public void toggleFavourite(String id) {
    String userId = getCurrentUserId();

    UserBeneficiary beneficiary =
        userBeneficiaryRepository
            .findByIdAndUserId(id, userId)
            .orElseThrow(
                () ->
                    new ResourceNotFoundException(
                        MSG_BENEFICIARY_NOT_FOUND, BENEFICIARY_NOT_FOUND));

    beneficiary.setFavourite(!beneficiary.getFavourite());
    userBeneficiaryRepository.save(beneficiary);

    log.info(
        "Beneficiary {} favourite status toggled to {} for user {}",
        id,
        beneficiary.getFavourite(),
        userId);
  }

  @Transactional(readOnly = true)
  public Page<BeneficiaryResponse> getBeneficiaries(int page, String search, Boolean favourite) {
    String userId = getCurrentUserId();

    PageRequest pageable = PageRequest.of(page, PAGE_SIZE);

    String searchTerm = (search != null && !search.isBlank()) ? search.trim() : null;

    return userBeneficiaryRepository
        .searchByUserId(userId, searchTerm, favourite, pageable)
        .map(BeneficiaryMapper::toResponse);
  }

  @Transactional(readOnly = true)
  public List<BeneficiaryResponse> getBeneficiariesForUser(
      String userId, String search, Boolean favourite) {
    String searchTerm = (search != null && !search.isBlank()) ? search.trim() : null;

    return userBeneficiaryRepository
        .searchByUserId(userId, searchTerm, favourite, Pageable.unpaged())
        .map(BeneficiaryMapper::toResponse)
        .getContent();
  }
}
