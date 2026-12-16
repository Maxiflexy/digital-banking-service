package com.fundquest.digitalbanking.gateway;

import com.fundquest.digitalbanking.gateway.dto.BillPaymentDebitRequest;
import com.fundquest.digitalbanking.gateway.dto.CreateMoneyMarketDealRequest;
import com.fundquest.digitalbanking.gateway.dto.CustomerInvestmentsResponse;
import com.fundquest.digitalbanking.gateway.dto.DailyAccrualsResponse;
import com.fundquest.digitalbanking.gateway.dto.FullLiquidationRequest;
import com.fundquest.digitalbanking.gateway.dto.FullLiquidationSimulationResponse;
import com.fundquest.digitalbanking.gateway.dto.MoneyMarketDealDetailResponse;
import com.fundquest.digitalbanking.gateway.dto.MoneyMarketDealResponse;
import com.fundquest.digitalbanking.gateway.dto.MoneyMarketTrailResponse;
import com.fundquest.digitalbanking.gateway.dto.PartialLiquidationRequest;
import com.fundquest.digitalbanking.gateway.dto.PartialWithdrawalResponse;
import com.fundquest.digitalbanking.gateway.dto.SimulateMoneyMarketDealRequest;
import com.fundquest.digitalbanking.gateway.dto.SimulateMoneyMarketDealResponse;
import com.fundquest.digitalbanking.gateway.dto.SimulateTopUpRequest;
import com.fundquest.digitalbanking.gateway.dto.SimulateTopUpResponse;
import com.fundquest.digitalbanking.gateway.dto.TopUpMoneyMarketDealRequest;
import java.math.BigDecimal;

public interface CbaInvestmentGateway {

  SimulateMoneyMarketDealResponse simulateDeal(SimulateMoneyMarketDealRequest request);

  SimulateMoneyMarketDealResponse simulateLiability(SimulateMoneyMarketDealRequest request);

  MoneyMarketDealResponse createDeal(CreateMoneyMarketDealRequest request);

  MoneyMarketDealDetailResponse getMoneyMarketDealDetail(String dealId);

  DailyAccrualsResponse getDailyAccruals(String dealId, int page, int size);

  SimulateTopUpResponse simulateTopUp(SimulateTopUpRequest request);

  CustomerInvestmentsResponse getCustomerInvestments(String cpId, int page, int size);

  MoneyMarketTrailResponse getDealTrail(String cpId);

  boolean approveDeal(String dealId, String coreBankingRef);

  MoneyMarketDealResponse topUpDeal(TopUpMoneyMarketDealRequest request);

  boolean approveTopUpDeal(String dealId, String topUpRef);

  MoneyMarketDealResponse partialLiquidateDeal(PartialLiquidationRequest request);

  boolean approvePartialLiquidation(String dealId, String ref);

  PartialWithdrawalResponse validatePartialWithdrawal(String dealId, BigDecimal withdrawalAmount);

  MoneyMarketDealResponse fullLiquidateDeal(FullLiquidationRequest request);

  boolean approveFullLiquidation(String dealId, String ref);

  FullLiquidationSimulationResponse simulateFullLiquidation(String dealId);

  String debitForBillPayment(BillPaymentDebitRequest request);
}
