package com.fundquest.digitalbanking.investment.activity;

import com.fundquest.digitalbanking.investment.entity.FixedDepositInvestment;
import java.util.List;

public interface ActivitySource {

  String name();

  List<ActivityEntry> fetch(FixedDepositInvestment investment);
}
