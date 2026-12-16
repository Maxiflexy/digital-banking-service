package com.fundquest.digitalbanking.investment.repository;

import com.fundquest.digitalbanking.investment.entity.InvestmentTopUp;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvestmentTopUpRepository extends JpaRepository<InvestmentTopUp, String> {

  List<InvestmentTopUp> findByInvestmentId(String investmentId);
}
