package com.fundquest.digitalbanking.investment.repository;

import com.fundquest.digitalbanking.investment.entity.InvestmentPartialWithdrawal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvestmentPartialWithdrawalRepository
    extends JpaRepository<InvestmentPartialWithdrawal, String> {

  List<InvestmentPartialWithdrawal> findByInvestmentId(String investmentId);
}
