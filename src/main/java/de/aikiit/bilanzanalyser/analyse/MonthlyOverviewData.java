package de.aikiit.bilanzanalyser.analyse;

import java.math.BigDecimal;
import java.util.List;

public record MonthlyOverviewData(
        String month,
        BigDecimal income,
        BigDecimal expense,
        BigDecimal saldo,
        List<CategoryAmount> incomeCategories,
        List<CategoryAmount> expenseCategories
) {
}
