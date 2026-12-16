package com.fundquest.digitalbanking.account.controller;

import static com.fundquest.digitalbanking.common.constant.AppConstants.ACCOUNT_BASE_PATH;
import static com.fundquest.digitalbanking.common.constant.AppConstants.ACCOUNT_GOALVEST_CLOSURE_ENDPOINT;
import static com.fundquest.digitalbanking.common.constant.AppConstants.ACCOUNT_GOALVEST_ENDPOINT;
import static com.fundquest.digitalbanking.common.constant.AppConstants.ACCOUNT_GOALVEST_PROTECTION_ENDPOINT;
import static com.fundquest.digitalbanking.common.constant.AppConstants.ACCOUNT_QUESTPAY_CLOSURE_ENDPOINT;
import static com.fundquest.digitalbanking.common.constant.AppConstants.ACCOUNT_QUESTPAY_ENDPOINT;
import static com.fundquest.digitalbanking.common.constant.AppConstants.ACCOUNT_STATEMENT_ENDPOINT;
import static com.fundquest.digitalbanking.common.constant.AppConstants.MSG_ACCOUNT_STATEMENT;
import static com.fundquest.digitalbanking.common.constant.AppConstants.MSG_GOALVEST_CLOSURE_REQUESTED;
import static com.fundquest.digitalbanking.common.constant.AppConstants.MSG_GOALVEST_PROTECTION_REQUESTED;
import static com.fundquest.digitalbanking.common.constant.AppConstants.MSG_GOALVEST_REQUESTED;
import static com.fundquest.digitalbanking.common.constant.AppConstants.MSG_QUESTPAY_CLOSURE_REQUESTED;
import static com.fundquest.digitalbanking.common.constant.AppConstants.MSG_QUESTPAY_REQUESTED;
import static com.fundquest.digitalbanking.common.constant.AppConstants.OP_ACCOUNT_STATEMENT_DESCRIPTION;
import static com.fundquest.digitalbanking.common.constant.AppConstants.OP_ACCOUNT_STATEMENT_SUMMARY;
import static com.fundquest.digitalbanking.common.constant.AppConstants.OP_GOALVEST_CLOSURE_DESCRIPTION;
import static com.fundquest.digitalbanking.common.constant.AppConstants.OP_GOALVEST_CLOSURE_SUMMARY;
import static com.fundquest.digitalbanking.common.constant.AppConstants.OP_GOALVEST_DESCRIPTION;
import static com.fundquest.digitalbanking.common.constant.AppConstants.OP_GOALVEST_PROTECTION_DESCRIPTION;
import static com.fundquest.digitalbanking.common.constant.AppConstants.OP_GOALVEST_PROTECTION_SUMMARY;
import static com.fundquest.digitalbanking.common.constant.AppConstants.OP_GOALVEST_SUMMARY;
import static com.fundquest.digitalbanking.common.constant.AppConstants.OP_QUESTPAY_CLOSURE_DESCRIPTION;
import static com.fundquest.digitalbanking.common.constant.AppConstants.OP_QUESTPAY_CLOSURE_SUMMARY;
import static com.fundquest.digitalbanking.common.constant.AppConstants.OP_QUESTPAY_DESCRIPTION;
import static com.fundquest.digitalbanking.common.constant.AppConstants.OP_QUESTPAY_SUMMARY;
import static com.fundquest.digitalbanking.common.constant.AppConstants.TAG_ACCOUNT;
import static com.fundquest.digitalbanking.common.constant.AppConstants.TAG_ACCOUNT_DESCRIPTION;

import com.fundquest.digitalbanking.account.dto.AccountClosureRequest;
import com.fundquest.digitalbanking.account.dto.AccountClosureResponse;
import com.fundquest.digitalbanking.account.dto.GoalVestAccountRequest;
import com.fundquest.digitalbanking.account.dto.GoalVestAccountResponse;
import com.fundquest.digitalbanking.account.dto.GoalVestProtectionUpdateRequest;
import com.fundquest.digitalbanking.account.dto.GoalVestProtectionUpdateResponse;
import com.fundquest.digitalbanking.account.dto.QuestPayAccountRequest;
import com.fundquest.digitalbanking.account.dto.QuestPayAccountResponse;
import com.fundquest.digitalbanking.account.service.AccountClosureService;
import com.fundquest.digitalbanking.account.service.AccountStatementService;
import com.fundquest.digitalbanking.account.service.GoalVestAccountService;
import com.fundquest.digitalbanking.account.service.GoalVestProtectionService;
import com.fundquest.digitalbanking.account.service.QuestPayAccountService;
import com.fundquest.digitalbanking.common.dto.ApiResponseJson;
import com.fundquest.digitalbanking.models.enumeration.AccountType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping(ACCOUNT_BASE_PATH)
@Tag(name = TAG_ACCOUNT, description = TAG_ACCOUNT_DESCRIPTION)
public class AccountController {

  private final AccountStatementService accountStatementService;
  private final GoalVestAccountService goalVestAccountService;
  private final AccountClosureService accountClosureService;
  private final GoalVestProtectionService goalVestProtectionService;
  private final QuestPayAccountService questPayAccountService;

  @PostMapping(ACCOUNT_GOALVEST_CLOSURE_ENDPOINT)
  @Operation(summary = OP_GOALVEST_CLOSURE_SUMMARY, description = OP_GOALVEST_CLOSURE_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<AccountClosureResponse>> requestGoalVestClosure(
      @Valid @RequestBody AccountClosureRequest request) {
    return ResponseEntity.ok(
        new ApiResponseJson<>(
            accountClosureService.requestClosure(AccountType.GOAL_VEST, request),
            MSG_GOALVEST_CLOSURE_REQUESTED));
  }

  @PostMapping(ACCOUNT_QUESTPAY_ENDPOINT)
  @Operation(summary = OP_QUESTPAY_SUMMARY, description = OP_QUESTPAY_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<QuestPayAccountResponse>> requestQuestPayAccount(
      @Valid @RequestBody QuestPayAccountRequest request) {
    return ResponseEntity.ok(
        new ApiResponseJson<>(
            questPayAccountService.requestQuestPayAccount(request), MSG_QUESTPAY_REQUESTED));
  }

  @PostMapping(ACCOUNT_QUESTPAY_CLOSURE_ENDPOINT)
  @Operation(summary = OP_QUESTPAY_CLOSURE_SUMMARY, description = OP_QUESTPAY_CLOSURE_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<AccountClosureResponse>> requestQuestPayClosure(
      @Valid @RequestBody AccountClosureRequest request) {
    return ResponseEntity.ok(
        new ApiResponseJson<>(
            accountClosureService.requestClosure(AccountType.QUEST_PAY, request),
            MSG_QUESTPAY_CLOSURE_REQUESTED));
  }

  @PutMapping(ACCOUNT_GOALVEST_PROTECTION_ENDPOINT)
  @Operation(
      summary = OP_GOALVEST_PROTECTION_SUMMARY,
      description = OP_GOALVEST_PROTECTION_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<GoalVestProtectionUpdateResponse>> updateGoalVestProtection(
      @Valid @RequestBody GoalVestProtectionUpdateRequest request) {
    return ResponseEntity.ok(
        new ApiResponseJson<>(
            goalVestProtectionService.requestUpdate(request), MSG_GOALVEST_PROTECTION_REQUESTED));
  }

  @PostMapping(ACCOUNT_GOALVEST_ENDPOINT)
  @Operation(summary = OP_GOALVEST_SUMMARY, description = OP_GOALVEST_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<GoalVestAccountResponse>> requestGoalVestAccount(
      @Valid @RequestBody GoalVestAccountRequest request) {
    return ResponseEntity.ok(
        new ApiResponseJson<>(
            goalVestAccountService.requestGoalVestAccount(request), MSG_GOALVEST_REQUESTED));
  }

  @GetMapping(ACCOUNT_STATEMENT_ENDPOINT)
  @Operation(summary = OP_ACCOUNT_STATEMENT_SUMMARY, description = OP_ACCOUNT_STATEMENT_DESCRIPTION)
  public ResponseEntity<ApiResponseJson<Void>> requestStatement(
      @RequestParam String startDate, @RequestParam String endDate) {

    accountStatementService.sendStatementByEmail(startDate, endDate);

    return ResponseEntity.ok(new ApiResponseJson<>(null, MSG_ACCOUNT_STATEMENT));
  }
}
