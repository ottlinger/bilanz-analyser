package de.aikiit.bilanzanalyser.api;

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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
class EntityControllerITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private BilanzRowRepository bilanzRowRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private ShopRepository shopRepository;

    @Autowired
    private SourceRepository sourceRepository;

    @BeforeEach
    void setUp() {
        bilanzRowRepository.deleteAll();
        categoryRepository.deleteAll();
        paymentRepository.deleteAll();
        shopRepository.deleteAll();
        sourceRepository.deleteAll();

        CategoryEntity category = new CategoryEntity();
        category.setName("Medien");
        category = categoryRepository.save(category);

        PaymentEntity payment = new PaymentEntity();
        payment.setName("EC");
        payment = paymentRepository.save(payment);

        ShopEntity shop = new ShopEntity();
        shop.setName("Rewe");
        shop = shopRepository.save(shop);

        SourceEntity source = new SourceEntity();
        source.setName("Ausgaben");
        source = sourceRepository.save(source);

        BilanzRowEntity row = new BilanzRowEntity();
        row.setDate(LocalDate.of(2025, 3, 15));
        row.setAmount(new BigDecimal("19.99"));
        row.setDescription("Zeitschrift");
        row.setCategory(category);
        row.setPayment(payment);
        row.setShop(shop);
        row.setSource(source);
        bilanzRowRepository.save(row);
    }

    @Test
    void entitiesPageRendersForAllEntityTypes() throws Exception {
        for (EntityType type : EntityType.values()) {
            mockMvc.perform(get("/entities").param("type", type.getKey()))
                    .andExpect(status().isOk())
                    .andExpect(view().name("entities"))
                    .andExpect(model().attribute("entityType", type.getKey()))
                    .andExpect(model().attribute("entityLabel", type.getLabel()));
        }
    }

    @Test
    void apiEntitiesReturnsBilanzRows() throws Exception {
        String response = mockMvc.perform(get("/api/entities").param("type", "bilanz-rows"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        List<BilanzRowOverview> rows = objectMapper.readValue(response, new TypeReference<>() {
        });

        assertThat(rows).hasSize(1);
        assertThat(rows.get(0).date()).isEqualTo(LocalDate.of(2025, 3, 15));
        assertThat(rows.get(0).amount()).isEqualByComparingTo("19.99");
        assertThat(rows.get(0).description()).isEqualTo("Zeitschrift");
        assertThat(rows.get(0).category()).isEqualTo("Medien");
        assertThat(rows.get(0).shop()).isEqualTo("Rewe");
        assertThat(rows.get(0).payment()).isEqualTo("EC");
        assertThat(rows.get(0).source()).isEqualTo("Ausgaben");
    }

    @Test
    void apiEntitiesReturnsNamedEntities() throws Exception {
        for (String type : List.of("categories", "payment", "shop", "source")) {
            String response = mockMvc.perform(get("/api/entities").param("type", type))
                    .andExpect(status().isOk())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();

            List<NamedEntityItem> items = objectMapper.readValue(response, new TypeReference<>() {
            });

            assertThat(items).hasSize(1);
            assertThat(items.get(0).name()).isNotBlank();
        }
    }

    @Test
    void apiEntitiesReturnsBadRequestForUnknownType() throws Exception {
        mockMvc.perform(get("/api/entities").param("type", "unknown"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deleteBilanzRowRemovesExistingRow() throws Exception {
        Long id = bilanzRowRepository.findAll().get(0).getId();

        mockMvc.perform(delete("/api/entities/bilanz-rows/{id}", id))
                .andExpect(status().isNoContent());

        assertThat(bilanzRowRepository.existsById(id)).isFalse();
    }

    @Test
    void deleteBilanzRowReturnsNotFoundForUnknownId() throws Exception {
        mockMvc.perform(delete("/api/entities/bilanz-rows/{id}", 999999L))
                .andExpect(status().isNotFound());
    }
}
