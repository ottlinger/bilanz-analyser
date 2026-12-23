package de.aikiit.bilanzanalyser.analyse;

import de.aikiit.bilanzanalyser.entity.AnalysisType;
import de.aikiit.bilanzanalyser.entity.database.BilanzRowEntity;
import de.aikiit.bilanzanalyser.entity.database.repository.BilanzRowRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

@Service
public class AnalyseService {

    private final BilanzRowRepository bilanzRowRepository;

    public AnalyseService(final BilanzRowRepository bilanzRowRepository) {
        this.bilanzRowRepository = bilanzRowRepository;
    }

    public List<String> getAvailableMonthsByAnalysisType(final AnalysisType analysisType) {
        return bilanzRowRepository.findDistinctYearAndMonthByAnalysisType(analysisType).stream()
                .map(row -> YearMonth.of(((Number) row[0]).intValue(), ((Number) row[1]).intValue()).toString())
                .toList();
    }

    public YearlyAnalysisData getYearlyAnalysis() {
        List<Object[]> rows = bilanzRowRepository.sumAmountByMonthAndCategory();
        return buildYearlyAnalysisData(rows);
    }

    public YearlyAnalysisData getYearlyAnalysisByAnalysisType(final AnalysisType analysisType) {
        List<Object[]> rows = bilanzRowRepository.sumAmountByMonthAndCategoryByAnalysisType(analysisType);
        return buildYearlyAnalysisData(rows);
    }

    private YearlyAnalysisData buildYearlyAnalysisData(final List<Object[]> rows) {
        Set<String> monthsSet = new LinkedHashSet<>();
        Map<String, Map<String, BigDecimal>> categoryMonthMap = new TreeMap<>();

        for (Object[] row : rows) {
            String month = YearMonth.of(((Number) row[0]).intValue(), ((Number) row[1]).intValue()).toString();
            String category = (String) row[2];
            BigDecimal amount = row[3] instanceof BigDecimal bd ? bd : new BigDecimal(row[3].toString());

            monthsSet.add(month);
            categoryMonthMap
                    .computeIfAbsent(category, k -> new LinkedHashMap<>())
                    .put(month, amount);
        }

        List<String> months = new ArrayList<>(monthsSet);
        List<YearlyAnalysisData.CategorySeries> series = new ArrayList<>();
        for (Map.Entry<String, Map<String, BigDecimal>> entry : categoryMonthMap.entrySet()) {
            List<BigDecimal> values = months.stream()
                    .map(m -> entry.getValue().getOrDefault(m, BigDecimal.ZERO))
                    .toList();
            series.add(new YearlyAnalysisData.CategorySeries(entry.getKey(), values));
        }

        return new YearlyAnalysisData(months, series);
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

    public List<CategoryAmount> getAmountsForMonthByAnalysisType(final String month, final AnalyseDimension dimension, final AnalysisType analysisType) {
        YearMonth yearMonth = YearMonth.parse(month);
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();

        List<Object[]> rows = switch (dimension) {
            case CATEGORY -> bilanzRowRepository.sumAmountByCategoryBetweenByAnalysisType(startDate, endDate, analysisType);
            case SHOP -> bilanzRowRepository.sumAmountByShopBetweenByAnalysisType(startDate, endDate, analysisType);
            case PAYMENT -> bilanzRowRepository.sumAmountByPaymentBetweenByAnalysisType(startDate, endDate, analysisType);
            case DESCRIPTION -> bilanzRowRepository.sumAmountByDescriptionBetweenByAnalysisType(startDate, endDate, analysisType);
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

        return entitiesToCategoryEntries(entities);
    }

    public List<CategoryEntry> getEntriesForMonthAndValueByAnalysisType(final String month, final AnalyseDimension dimension, final String value, final AnalysisType analysisType) {
        YearMonth yearMonth = YearMonth.parse(month);
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();

        List<BilanzRowEntity> entities = switch (dimension) {
            case CATEGORY -> bilanzRowRepository.findByMonthAndCategoryByAnalysisType(startDate, endDate, analysisType, value);
            case SHOP -> bilanzRowRepository.findByMonthAndShopByAnalysisType(startDate, endDate, analysisType, value);
            case PAYMENT -> bilanzRowRepository.findByMonthAndPaymentByAnalysisType(startDate, endDate, analysisType, value);
            case DESCRIPTION -> bilanzRowRepository.findByMonthAndDescriptionByAnalysisType(startDate, endDate, analysisType, value);
        };

        return entitiesToCategoryEntries(entities);
    }

    private List<CategoryEntry> entitiesToCategoryEntries(final List<BilanzRowEntity> entities) {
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

    public List<MonthlyOverviewData> getMonthlyOverview() {
        List<Object[]> rows = bilanzRowRepository.sumAmountByMonthAndAnalysisTypeAndCategory();
        Map<String, BigDecimal> incomeMap = new LinkedHashMap<>();
        Map<String, BigDecimal> expenseMap = new LinkedHashMap<>();
        Map<String, List<CategoryAmount>> incomeCategoriesMap = new LinkedHashMap<>();
        Map<String, List<CategoryAmount>> expenseCategoriesMap = new LinkedHashMap<>();
        Set<String> allMonths = new LinkedHashSet<>();

        for (Object[] row : rows) {
            int year = ((Number) row[0]).intValue();
            int month = ((Number) row[1]).intValue();
            AnalysisType analysisType = (AnalysisType) row[2];
            String category = (String) row[3];
            BigDecimal amount = row[4] instanceof BigDecimal bd ? bd : new BigDecimal(row[4].toString());
            String monthKey = YearMonth.of(year, month).toString();

            allMonths.add(monthKey);
            if (analysisType == AnalysisType.INCOME) {
                incomeMap.merge(monthKey, amount, BigDecimal::add);
                incomeCategoriesMap
                        .computeIfAbsent(monthKey, k -> new ArrayList<>())
                        .add(new CategoryAmount(category, amount));
            } else if (analysisType == AnalysisType.EXPENSE) {
                expenseMap.merge(monthKey, amount, BigDecimal::add);
                expenseCategoriesMap
                        .computeIfAbsent(monthKey, k -> new ArrayList<>())
                        .add(new CategoryAmount(category, amount));
            }
        }

        return allMonths.stream()
                .sorted()
                .map(month -> {
                    BigDecimal income = incomeMap.getOrDefault(month, BigDecimal.ZERO);
                    BigDecimal expense = expenseMap.getOrDefault(month, BigDecimal.ZERO);
                    BigDecimal saldo = income.subtract(expense);
                    return new MonthlyOverviewData(
                            month,
                            income,
                            expense,
                            saldo,
                            incomeCategoriesMap.getOrDefault(month, List.of()),
                            expenseCategoriesMap.getOrDefault(month, List.of())
                    );
                })
                .toList();
    }
}
