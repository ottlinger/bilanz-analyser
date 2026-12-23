package de.aikiit.bilanzanalyser.analyse;

import de.aikiit.bilanzanalyser.entity.AnalysisType;
import de.aikiit.bilanzanalyser.entity.database.BilanzRowEntity;
import de.aikiit.bilanzanalyser.entity.database.CategoryEntity;
import de.aikiit.bilanzanalyser.entity.database.PaymentEntity;
import de.aikiit.bilanzanalyser.entity.database.ShopEntity;
import de.aikiit.bilanzanalyser.entity.database.SourceEntity;
import de.aikiit.bilanzanalyser.entity.database.repository.BilanzRowRepository;
import de.aikiit.bilanzanalyser.entity.database.repository.CategoryRepository;
import de.aikiit.bilanzanalyser.entity.database.repository.PaymentRepository;
import de.aikiit.bilanzanalyser.entity.database.repository.ShopRepository;
import de.aikiit.bilanzanalyser.entity.database.repository.SourceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
class AnalyseControllerITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private BilanzRowRepository bilanzRowRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ShopRepository shopRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private SourceRepository sourceRepository;

    @BeforeEach
    void setUp() {
        bilanzRowRepository.deleteAll();
        categoryRepository.deleteAll();
        shopRepository.deleteAll();
        paymentRepository.deleteAll();
        sourceRepository.deleteAll();

        SourceEntity ausgaben = new SourceEntity();
        ausgaben.setName("Ausgaben");
        ausgaben.setAnalysisType(AnalysisType.EXPENSE);
        ausgaben = sourceRepository.save(ausgaben);

        SourceEntity einnahmen = new SourceEntity();
        einnahmen.setName("Einnahmen");
        einnahmen.setAnalysisType(AnalysisType.INCOME);
        einnahmen = sourceRepository.save(einnahmen);

        ShopEntity rewe = new ShopEntity();
        rewe.setName("Rewe");
        rewe = shopRepository.save(rewe);

        PaymentEntity ec = new PaymentEntity();
        ec.setName("EC");
        ec = paymentRepository.save(ec);

        CategoryEntity medien = new CategoryEntity();
        medien.setName("Medien");
        medien = categoryRepository.save(medien);

        CategoryEntity lebensmittel = new CategoryEntity();
        lebensmittel.setName("Lebensmittel");
        lebensmittel = categoryRepository.save(lebensmittel);

        // Ausgaben-Datensätze
        saveRow(LocalDate.of(2025, 3, 5), new BigDecimal("19.99"), "Buch", rewe, ec, medien, ausgaben);
        saveRow(LocalDate.of(2025, 3, 20), new BigDecimal("10.00"), "Zeitschrift", rewe, ec, medien, ausgaben);
        saveRow(LocalDate.of(2025, 3, 12), new BigDecimal("55.40"), "Einkauf", rewe, ec, lebensmittel, ausgaben);
        saveRow(LocalDate.of(2025, 2, 14), new BigDecimal("100.00"), "Abo", rewe, ec, medien, ausgaben);

        // Einnahmen-Datensätze - sollten NICHT in der Ausgabenanalyse erscheinen
        saveRow(LocalDate.of(2025, 3, 10), new BigDecimal("500.00"), "Gehalt", null, ec, lebensmittel, einnahmen);
        saveRow(LocalDate.of(2025, 3, 25), new BigDecimal("50.00"), "Bonus", null, ec, medien, einnahmen);
    }

    private void saveRow(LocalDate date, BigDecimal amount, String description, ShopEntity shop, PaymentEntity payment, CategoryEntity category, SourceEntity source) {
        BilanzRowEntity row = new BilanzRowEntity();
        row.setDate(date);
        row.setAmount(amount);
        row.setDescription(description);
        row.setShop(shop);
        row.setPayment(payment);
        row.setCategory(category);
        row.setSource(source);
        bilanzRowRepository.save(row);
    }

    @Test
    void analysePageContainsMonthsDropdown() throws Exception {
        for (String path : List.of("/analyse", "/analyse.html")) {
            String html = mockMvc.perform(get(path))
                    .andExpect(status().isOk())
                    .andExpect(view().name("analyse"))
                    .andExpect(model().attribute("months", List.of("2025-03", "2025-02")))
                    .andReturn()
                    .getResponse()
                    .getContentAsString();

            assertThat(html)
                    .contains("id=\"monthSelect\"")
                    .contains("2025-03")
                    .contains("2025-02");
        }
    }

    @Test
    void apiCategoriesReturnsSummedAmountsForSelectedMonth() throws Exception {
        String response = mockMvc.perform(get("/api/analyse/categories").param("month", "2025-03"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        List<CategoryAmount> result = objectMapper.readValue(response, new TypeReference<>() {
        });

        assertThat(result).hasSize(2);
        assertThat(result.get(0).name()).isEqualTo("Lebensmittel");
        assertThat(result.get(0).value()).isEqualByComparingTo("55.40");
        assertThat(result.get(1).name()).isEqualTo("Medien");
        assertThat(result.get(1).value()).isEqualByComparingTo("29.99");
    }

    @Test
    void apiCategoriesReturnsBadRequestForInvalidMonth() throws Exception {
        mockMvc.perform(get("/api/analyse/categories").param("month", "invalid"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/analyse/categories").param("month", ""))
                .andExpect(status().isBadRequest());
    }

    @Test
    void apiEntriesReturnsEntriesForMonthAndCategory() throws Exception {
        String response = mockMvc.perform(get("/api/analyse/entries")
                        .param("month", "2025-03")
                        .param("category", "Medien"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        List<CategoryEntry> entries = objectMapper.readValue(response, new TypeReference<>() {
        });

        assertThat(entries).hasSize(2);
        assertThat(entries.get(0).date()).isEqualTo(LocalDate.of(2025, 3, 20));
        assertThat(entries.get(0).description()).isEqualTo("Zeitschrift");
        assertThat(entries.get(0).amount()).isEqualByComparingTo("10.00");
        assertThat(entries.get(0).shop()).isEqualTo("Rewe");
        assertThat(entries.get(0).payment()).isEqualTo("EC");
        assertThat(entries.get(1).date()).isEqualTo(LocalDate.of(2025, 3, 5));
        assertThat(entries.get(1).description()).isEqualTo("Buch");
    }

    @Test
    void apiEntriesReturnsBadRequestForInvalidParameters() throws Exception {
        mockMvc.perform(get("/api/analyse/entries").param("month", "invalid").param("category", "Medien"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/analyse/entries").param("month", "2025-03").param("category", ""))
                .andExpect(status().isBadRequest());
    }

    @Test
    void apiSummaryAndDetailsSupportShopAndPaymentDimensions() throws Exception {
        String shopSummaryResponse = mockMvc.perform(get("/api/analyse/summary")
                        .param("month", "2025-03")
                        .param("dimension", "SHOP"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        List<CategoryAmount> shopSummary = objectMapper.readValue(shopSummaryResponse, new TypeReference<>() {
        });
        assertThat(shopSummary).containsExactly(new CategoryAmount("Rewe", new BigDecimal("85.39")));

        String paymentSummaryResponse = mockMvc.perform(get("/api/analyse/summary")
                        .param("month", "2025-03")
                        .param("dimension", "PAYMENT"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        List<CategoryAmount> paymentSummary = objectMapper.readValue(paymentSummaryResponse, new TypeReference<>() {
        });
        assertThat(paymentSummary).containsExactly(new CategoryAmount("EC", new BigDecimal("85.39")));

        String shopDetailsResponse = mockMvc.perform(get("/api/analyse/details")
                        .param("month", "2025-03")
                        .param("dimension", "SHOP")
                        .param("value", "Rewe"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        List<CategoryEntry> shopDetails = objectMapper.readValue(shopDetailsResponse, new TypeReference<>() {
        });
        assertThat(shopDetails).hasSize(3);

        String paymentDetailsResponse = mockMvc.perform(get("/api/analyse/details")
                        .param("month", "2025-03")
                        .param("dimension", "PAYMENT")
                        .param("value", "EC"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        List<CategoryEntry> paymentDetails = objectMapper.readValue(paymentDetailsResponse, new TypeReference<>() {
        });
        assertThat(paymentDetails).hasSize(3);

        String descriptionSummaryResponse = mockMvc.perform(get("/api/analyse/summary")
                        .param("month", "2025-03")
                        .param("dimension", "DESCRIPTION"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        List<CategoryAmount> descriptionSummary = objectMapper.readValue(descriptionSummaryResponse, new TypeReference<>() {
        });
        assertThat(descriptionSummary).hasSize(3);

        String descriptionDetailsResponse = mockMvc.perform(get("/api/analyse/details")
                        .param("month", "2025-03")
                        .param("dimension", "DESCRIPTION")
                        .param("value", "Buch"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        List<CategoryEntry> descriptionDetails = objectMapper.readValue(descriptionDetailsResponse, new TypeReference<>() {
        });
        assertThat(descriptionDetails).hasSize(1);
        assertThat(descriptionDetails.get(0).description()).isEqualTo("Buch");
    }

    @Test
    void apiSummaryAndDetailsReturnBadRequestForInvalidDimension() throws Exception {
        mockMvc.perform(get("/api/analyse/summary").param("month", "2025-03").param("dimension", "UNKNOWN"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/analyse/details").param("month", "2025-03").param("dimension", "UNKNOWN").param("value", "Rewe"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void apiYearlyReturnsMonthlyCategoryTrends() throws Exception {
        String response = mockMvc.perform(get("/api/analyse/yearly"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        YearlyAnalysisData yearly = objectMapper.readValue(response, YearlyAnalysisData.class);

        assertThat(yearly.months()).containsExactly("2025-02", "2025-03");
        assertThat(yearly.series()).hasSize(2);
        assertThat(yearly.series().get(0).name()).isEqualTo("Lebensmittel");
        assertThat(yearly.series().get(0).data()).containsExactly(new BigDecimal("0"), new BigDecimal("55.40"));
        assertThat(yearly.series().get(1).name()).isEqualTo("Medien");
        assertThat(yearly.series().get(1).data()).containsExactly(new BigDecimal("100.00"), new BigDecimal("29.99"));
    }

    @Test
    void ausgabenAnalyseExcludesEinnahmen() throws Exception {
        // Überprüfe dass Ausgabenanalyse Einnahmen-Daten korrekt ausschließt
        String response = mockMvc.perform(get("/api/analyse/summary").param("month", "2025-03").param("dimension", "CATEGORY"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        List<CategoryAmount> result = objectMapper.readValue(response, new TypeReference<>() {
        });

        // Sollte 2 Kategorien haben (Lebensmittel: 55.40, Medien: 29.99)
        // Einnahmen (Gehalt: 500.00 in Lebensmittel, Bonus: 50.00 in Medien) sollten NICHT enthalten sein
        assertThat(result).hasSize(2);
        assertThat(result.get(0).name()).isEqualTo("Lebensmittel");
        assertThat(result.get(0).value()).isEqualByComparingTo("55.40");  // NUR Einkauf, nicht Gehalt
        assertThat(result.get(1).name()).isEqualTo("Medien");
        assertThat(result.get(1).value()).isEqualByComparingTo("29.99");  // Buch + Zeitschrift, nicht Bonus
    }

    @Test
    void einnahmenAnalyseExcludesAusgaben() throws Exception {
        // Überprüfe dass Einnahmenanalyse Ausgaben-Daten korrekt ausschließt
        String response = mockMvc.perform(get("/api/analyse-income/summary").param("month", "2025-03").param("dimension", "CATEGORY"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        List<CategoryAmount> result = objectMapper.readValue(response, new TypeReference<>() {
        });

        // Sollte 2 Kategorien haben (Lebensmittel: 500.00, Medien: 50.00)
        // Ausgaben (Einkauf: 55.40 in Lebensmittel, Buch+Zeitschrift: 29.99 in Medien) sollten NICHT enthalten sein
        assertThat(result).hasSize(2);
        assertThat(result.get(0).name()).isEqualTo("Lebensmittel");
        assertThat(result.get(0).value()).isEqualByComparingTo("500.00");  // NUR Gehalt, nicht Einkauf
        assertThat(result.get(1).name()).isEqualTo("Medien");
        assertThat(result.get(1).value()).isEqualByComparingTo("50.00");  // NUR Bonus, nicht Buch+Zeitschrift
    }

    @Test
    void yearlyAnalysePageRenders() throws Exception {
        for (String path : List.of("/yearly-analyse", "/yearly-analyse.html")) {
            String html = mockMvc.perform(get(path))
                    .andExpect(status().isOk())
                    .andExpect(view().name("yearly-analyse"))
                    .andReturn()
                    .getResponse()
                    .getContentAsString();

            assertThat(html).contains("id=\"yearlyChart\"");
        }
    }

    @Test
    void ausgabenAnalyseIncludesAllExpenseSources() throws Exception {
        SourceEntity hausNk = new SourceEntity();
        hausNk.setName("HausNK");
        hausNk.setAnalysisType(AnalysisType.EXPENSE);
        hausNk = sourceRepository.save(hausNk);

        CategoryEntity medien = categoryRepository.findByName("Medien").orElseThrow();

        BilanzRowEntity nkEntry = new BilanzRowEntity();
        nkEntry.setDate(LocalDate.of(2025, 3, 15));
        nkEntry.setAmount(new BigDecimal("100.00"));
        nkEntry.setDescription("Stromabschlag");
        nkEntry.setCategory(medien);
        nkEntry.setSource(hausNk);
        bilanzRowRepository.save(nkEntry);

        String response = mockMvc.perform(get("/api/analyse/summary").param("month", "2025-03").param("dimension", "CATEGORY"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        List<CategoryAmount> result = objectMapper.readValue(response, new TypeReference<>() {
        });

        assertThat(result).hasSize(2);
        assertThat(result.get(0).name()).isEqualTo("Medien");
        assertThat(result.get(0).value()).isEqualByComparingTo("129.99");
        assertThat(result.get(1).name()).isEqualTo("Lebensmittel");
        assertThat(result.get(1).value()).isEqualByComparingTo("55.40");
    }

    @Test
    void monthlyOverviewPageRenders() throws Exception {
        for (String path : List.of("/monthly-overview", "/monthly-overview.html")) {
            String html = mockMvc.perform(get(path))
                    .andExpect(status().isOk())
                    .andExpect(view().name("monthly-overview"))
                    .andReturn()
                    .getResponse()
                    .getContentAsString();

            assertThat(html).contains("id=\"monthlyChart\"");
            assertThat(html).contains("id=\"monthlyTableBody\"");
        }
    }

    @Test
    void monthlyOverviewApiReturnsCombinedIncomeAndExpenses() throws Exception {
        String response = mockMvc.perform(get("/api/monthly-overview"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        List<MonthlyOverviewData> result = objectMapper.readValue(response, new TypeReference<>() {
        });

        assertThat(result).isNotEmpty();
        MonthlyOverviewData marchData = result.stream()
                .filter(m -> m.month().equals("2025-03"))
                .findFirst()
                .orElseThrow();
        assertThat(marchData.income()).isEqualByComparingTo("550.00");
        assertThat(marchData.expense()).isEqualByComparingTo("85.39");
        assertThat(marchData.saldo()).isEqualByComparingTo("464.61");
        assertThat(marchData.incomeCategories()).isNotEmpty();
        assertThat(marchData.expenseCategories()).isNotEmpty();
    }
}
