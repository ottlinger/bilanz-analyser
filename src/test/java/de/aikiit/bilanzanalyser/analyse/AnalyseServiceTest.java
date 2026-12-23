package de.aikiit.bilanzanalyser.analyse;

import de.aikiit.bilanzanalyser.entity.AnalysisType;
import de.aikiit.bilanzanalyser.entity.database.BilanzRowEntity;
import de.aikiit.bilanzanalyser.entity.database.CategoryEntity;
import de.aikiit.bilanzanalyser.entity.database.PaymentEntity;
import de.aikiit.bilanzanalyser.entity.database.ShopEntity;
import de.aikiit.bilanzanalyser.entity.database.repository.BilanzRowRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AnalyseServiceTest {

    @Mock
    private BilanzRowRepository bilanzRowRepository;

    @InjectMocks
    private AnalyseService analyseService;

    @Test
    void getAvailableMonthsByAnalysisTypeFormatsAsYearMonth() {
        when(bilanzRowRepository.findDistinctYearAndMonthByAnalysisType(AnalysisType.EXPENSE)).thenReturn(List.of(
                new Object[]{2025, 3},
                new Object[]{2024, 12}
        ));

        List<String> months = analyseService.getAvailableMonthsByAnalysisType(AnalysisType.EXPENSE);

        assertThat(months).containsExactly("2025-03", "2024-12");
    }

    @Test
    void getCategoryAmountsForMonthQueriesDateRangeAndMapsResults() {
        LocalDate start = LocalDate.of(2024, 2, 1);
        LocalDate end = LocalDate.of(2024, 2, 29);
        when(bilanzRowRepository.sumAmountByCategoryBetween(start, end)).thenReturn(List.of(
                new Object[]{"Medien", new BigDecimal("49.98")},
                new Object[]{"Lebensmittel", new BigDecimal("120.50")}
        ));

        List<CategoryAmount> result = analyseService.getCategoryAmountsForMonth("2024-02");

        verify(bilanzRowRepository).sumAmountByCategoryBetween(start, end);
        assertThat(result).containsExactly(
                new CategoryAmount("Medien", new BigDecimal("49.98")),
                new CategoryAmount("Lebensmittel", new BigDecimal("120.50"))
        );
    }

    @Test
    void getCategoryAmountsForInvalidMonthThrowsException() {
        assertThatThrownBy(() -> analyseService.getCategoryAmountsForMonth("2025-13"))
                .isInstanceOf(DateTimeParseException.class);
    }

    @Test
    void getEntriesForMonthAndCategoryMapsEntitiesToDto() {
        LocalDate start = LocalDate.of(2025, 3, 1);
        LocalDate end = LocalDate.of(2025, 3, 31);

        ShopEntity shop = new ShopEntity();
        shop.setName("Rewe");
        PaymentEntity payment = new PaymentEntity();
        payment.setName("EC");
        CategoryEntity category = new CategoryEntity();
        category.setName("Medien");

        BilanzRowEntity entity = new BilanzRowEntity();
        entity.setDate(LocalDate.of(2025, 3, 15));
        entity.setAmount(new BigDecimal("19.99"));
        entity.setDescription("Zeitschrift");
        entity.setShop(shop);
        entity.setPayment(payment);
        entity.setCategory(category);

        when(bilanzRowRepository.findByMonthAndCategory(start, end, "Medien")).thenReturn(List.of(entity));

        List<CategoryEntry> entries = analyseService.getEntriesForMonthAndCategory("2025-03", "Medien");

        verify(bilanzRowRepository).findByMonthAndCategory(start, end, "Medien");
        assertThat(entries).containsExactly(new CategoryEntry(
                LocalDate.of(2025, 3, 15),
                new BigDecimal("19.99"),
                "Zeitschrift",
                "Rewe",
                "EC",
                "Medien"
        ));
    }

    @Test
    void getAmountsForMonthSupportsShopAndPaymentDimensions() {
        LocalDate start = LocalDate.of(2025, 3, 1);
        LocalDate end = LocalDate.of(2025, 3, 31);

        when(bilanzRowRepository.sumAmountByShopBetween(start, end)).thenReturn(List.<Object[]>of(
                new Object[]{"Rewe", new BigDecimal("75.39")}
        ));
        when(bilanzRowRepository.sumAmountByPaymentBetween(start, end)).thenReturn(List.<Object[]>of(
                new Object[]{"EC", new BigDecimal("75.39")}
        ));

        assertThat(analyseService.getAmountsForMonth("2025-03", AnalyseDimension.SHOP))
                .containsExactly(new CategoryAmount("Rewe", new BigDecimal("75.39")));
        assertThat(analyseService.getAmountsForMonth("2025-03", AnalyseDimension.PAYMENT))
                .containsExactly(new CategoryAmount("EC", new BigDecimal("75.39")));
    }

    @Test
    void getEntriesForMonthAndValueSupportsShopAndPaymentDimensions() {
        LocalDate start = LocalDate.of(2025, 3, 1);
        LocalDate end = LocalDate.of(2025, 3, 31);

        ShopEntity shop = new ShopEntity();
        shop.setName("Aldi");
        PaymentEntity payment = new PaymentEntity();
        payment.setName("Bar");
        CategoryEntity category = new CategoryEntity();
        category.setName("Lebensmittel");

        BilanzRowEntity entity = new BilanzRowEntity();
        entity.setDate(LocalDate.of(2025, 3, 10));
        entity.setAmount(new BigDecimal("12.34"));
        entity.setDescription("Obst");
        entity.setShop(shop);
        entity.setPayment(payment);
        entity.setCategory(category);

        when(bilanzRowRepository.findByMonthAndShop(start, end, "Aldi")).thenReturn(List.of(entity));
        when(bilanzRowRepository.findByMonthAndPayment(start, end, "Bar")).thenReturn(List.of(entity));

        assertThat(analyseService.getEntriesForMonthAndValue("2025-03", AnalyseDimension.SHOP, "Aldi"))
                .hasSize(1)
                .first()
                .extracting(CategoryEntry::shop, CategoryEntry::amount)
                .containsExactly("Aldi", new BigDecimal("12.34"));

        assertThat(analyseService.getEntriesForMonthAndValue("2025-03", AnalyseDimension.PAYMENT, "Bar"))
                .hasSize(1)
                .first()
                .extracting(CategoryEntry::payment, CategoryEntry::amount)
                .containsExactly("Bar", new BigDecimal("12.34"));
    }

    @Test
    void getAmountsAndEntriesSupportDescriptionDimension() {
        LocalDate start = LocalDate.of(2025, 3, 1);
        LocalDate end = LocalDate.of(2025, 3, 31);

        when(bilanzRowRepository.sumAmountByDescriptionBetween(start, end)).thenReturn(List.<Object[]>of(
                new Object[]{"Obst", new BigDecimal("12.34")}
        ));

        BilanzRowEntity entity = new BilanzRowEntity();
        entity.setDate(LocalDate.of(2025, 3, 10));
        entity.setAmount(new BigDecimal("12.34"));
        entity.setDescription("Obst");
        when(bilanzRowRepository.findByMonthAndDescription(start, end, "Obst")).thenReturn(List.of(entity));

        assertThat(analyseService.getAmountsForMonth("2025-03", AnalyseDimension.DESCRIPTION))
                .containsExactly(new CategoryAmount("Obst", new BigDecimal("12.34")));

        assertThat(analyseService.getEntriesForMonthAndValue("2025-03", AnalyseDimension.DESCRIPTION, "Obst"))
                .hasSize(1)
                .first()
                .extracting(CategoryEntry::description, CategoryEntry::amount)
                .containsExactly("Obst", new BigDecimal("12.34"));
    }

    @Test
    void getYearlyAnalysisGroupsByMonthAndCategoryWithZeroFill() {
        when(bilanzRowRepository.sumAmountByMonthAndCategory()).thenReturn(List.of(
                new Object[]{2025, 1, "Lebensmittel", new BigDecimal("100.00")},
                new Object[]{2025, 2, "Lebensmittel", new BigDecimal("120.00")},
                new Object[]{2025, 2, "Medien", new BigDecimal("25.50")}
        ));

        YearlyAnalysisData result = analyseService.getYearlyAnalysis();

        assertThat(result.months()).containsExactly("2025-01", "2025-02");
        assertThat(result.series()).containsExactly(
                new YearlyAnalysisData.CategorySeries("Lebensmittel", List.of(new BigDecimal("100.00"), new BigDecimal("120.00"))),
                new YearlyAnalysisData.CategorySeries("Medien", List.of(BigDecimal.ZERO, new BigDecimal("25.50")))
        );
    }

    @Test
    void getMonthlyOverviewAggregatesIncomeAndExpenseByMonth() {
        when(bilanzRowRepository.sumAmountByMonthAndAnalysisTypeAndCategory()).thenReturn(List.of(
                new Object[]{2025, 1, AnalysisType.INCOME, "Gehalt", new BigDecimal("1000.00")},
                new Object[]{2025, 1, AnalysisType.EXPENSE, "Lebensmittel", new BigDecimal("350.00")},
                new Object[]{2025, 1, AnalysisType.EXPENSE, "Medien", new BigDecimal("150.00")},
                new Object[]{2025, 2, AnalysisType.INCOME, "Gehalt", new BigDecimal("1200.00")},
                new Object[]{2025, 2, AnalysisType.EXPENSE, "Lebensmittel", new BigDecimal("600.00")}
        ));

        List<MonthlyOverviewData> result = analyseService.getMonthlyOverview();

        assertThat(result)
                .hasSize(2)
                .containsExactly(
                        new MonthlyOverviewData(
                                "2025-01",
                                new BigDecimal("1000.00"),
                                new BigDecimal("500.00"),
                                new BigDecimal("500.00"),
                                List.of(new CategoryAmount("Gehalt", new BigDecimal("1000.00"))),
                                List.of(
                                        new CategoryAmount("Lebensmittel", new BigDecimal("350.00")),
                                        new CategoryAmount("Medien", new BigDecimal("150.00"))
                                )
                        ),
                        new MonthlyOverviewData(
                                "2025-02",
                                new BigDecimal("1200.00"),
                                new BigDecimal("600.00"),
                                new BigDecimal("600.00"),
                                List.of(new CategoryAmount("Gehalt", new BigDecimal("1200.00"))),
                                List.of(new CategoryAmount("Lebensmittel", new BigDecimal("600.00")))
                        )
                );
    }

    @Test
    void getMonthlyOverviewHandlesPartialDataAndNegativeSaldo() {
        when(bilanzRowRepository.sumAmountByMonthAndAnalysisTypeAndCategory()).thenReturn(List.of(
                new Object[]{2025, 1, AnalysisType.INCOME, "Gehalt", new BigDecimal("1000.00")},
                new Object[]{2025, 2, AnalysisType.EXPENSE, "Lebensmittel", new BigDecimal("600.00")}
        ));

        List<MonthlyOverviewData> result = analyseService.getMonthlyOverview();

        assertThat(result)
                .hasSize(2)
                .containsExactly(
                        new MonthlyOverviewData(
                                "2025-01",
                                new BigDecimal("1000.00"),
                                BigDecimal.ZERO,
                                new BigDecimal("1000.00"),
                                List.of(new CategoryAmount("Gehalt", new BigDecimal("1000.00"))),
                                List.of()
                        ),
                        new MonthlyOverviewData(
                                "2025-02",
                                BigDecimal.ZERO,
                                new BigDecimal("600.00"),
                                new BigDecimal("-600.00"),
                                List.of(),
                                List.of(new CategoryAmount("Lebensmittel", new BigDecimal("600.00")))
                        )
                );
    }
}
