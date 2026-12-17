package de.aikiit.bilanzanalyser.analyse;

import de.aikiit.bilanzanalyser.entity.database.BilanzRowEntity;
import de.aikiit.bilanzanalyser.entity.database.repository.BilanzRowRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
public class AnalyseService {

    private final BilanzRowRepository bilanzRowRepository;

    public AnalyseService(final BilanzRowRepository bilanzRowRepository) {
        this.bilanzRowRepository = bilanzRowRepository;
    }

    public List<String> getAvailableMonths() {
        return bilanzRowRepository.findDistinctYearAndMonth().stream()
                .map(row -> YearMonth.of(((Number) row[0]).intValue(), ((Number) row[1]).intValue()).toString())
                .toList();
    }

    public List<CategoryAmount> getCategoryAmountsForMonth(final String month) {
        return getAmountsForMonth(month, AnalyseDimension.CATEGORY);
    }

    public List<CategoryAmount> getAmountsForMonth(final String month, final AnalyseDimension dimension) {
        YearMonth yearMonth = YearMonth.parse(month);
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();

        List<Object[]> rows = switch (dimension) {
            case CATEGORY -> bilanzRowRepository.sumAmountByCategoryBetween(startDate, endDate);
            case SHOP -> bilanzRowRepository.sumAmountByShopBetween(startDate, endDate);
            case PAYMENT -> bilanzRowRepository.sumAmountByPaymentBetween(startDate, endDate);
            case DESCRIPTION -> bilanzRowRepository.sumAmountByDescriptionBetween(startDate, endDate);
        };

        return rows.stream()
                .map(row -> new CategoryAmount(
                        (String) row[0],
                        row[1] instanceof BigDecimal bd ? bd : new BigDecimal(row[1].toString())
                ))
                .toList();
    }

    public List<CategoryEntry> getEntriesForMonthAndCategory(final String month, final String category) {
        return getEntriesForMonthAndValue(month, AnalyseDimension.CATEGORY, category);
    }

    public List<CategoryEntry> getEntriesForMonthAndValue(final String month, final AnalyseDimension dimension, final String value) {
        YearMonth yearMonth = YearMonth.parse(month);
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();

        List<BilanzRowEntity> entities = switch (dimension) {
            case CATEGORY -> bilanzRowRepository.findByMonthAndCategory(startDate, endDate, value);
            case SHOP -> bilanzRowRepository.findByMonthAndShop(startDate, endDate, value);
            case PAYMENT -> bilanzRowRepository.findByMonthAndPayment(startDate, endDate, value);
            case DESCRIPTION -> bilanzRowRepository.findByMonthAndDescription(startDate, endDate, value);
        };

        return entities.stream()
                .map(row -> new CategoryEntry(
                        row.getDate(),
                        row.getAmount(),
                        row.getDescription() != null ? row.getDescription() : "",
                        row.getShop() != null ? row.getShop().getName() : "",
                        row.getPayment() != null ? row.getPayment().getName() : "",
                        row.getCategory() != null ? row.getCategory().getName() : "<empty>"
                ))
                .toList();
    }
}
