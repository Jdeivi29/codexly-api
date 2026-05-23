package com.codexly.module.accounting.record;

import java.math.BigDecimal;
import java.util.UUID;

public interface TrialBalanceRow {
    UUID        getAccountId();
    BigDecimal  getTotalDebit();
    BigDecimal  getTotalCredit();
    BigDecimal  getNetBalance();
}
