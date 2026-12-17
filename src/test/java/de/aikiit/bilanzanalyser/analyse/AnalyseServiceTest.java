package de.aikiit.bilanzanalyser.analyse;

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
    void getAvailableMonthsFormatsAsYearMonth() {
        when(bilanzRowRepository.findDistinctYearAndMonth()).thenReturn(List.of(
                new Object[]{2025, 3},
                new Object[]{2024, 12}
        ));

        List<String> months = analyseService.getAvailableMonths();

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
}
