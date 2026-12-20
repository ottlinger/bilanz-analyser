package de.aikiit.bilanzanalyser.entity.database;

import de.aikiit.bilanzanalyser.entity.Worksheet;
import de.aikiit.bilanzanalyser.entity.database.repository.PaymentRepository;
import de.aikiit.bilanzanalyser.entity.database.repository.SourceRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

import java.util.List;

@Configuration // must not be final
public class DataInitializer {

    @Bean
    @Order(0)
    CommandLineRunner initData(final PaymentRepository paymentRepository, final SourceRepository sourceRepository) {
        return args -> {

            // payment categories
            for (String category : List.of("KK", "Bar", "EC", "Überwiesen")) {
                paymentRepository.findByName(category).orElseGet(() -> {
                    PaymentEntity payment = new PaymentEntity();
                    payment.setName(category);
                    return paymentRepository.save(payment);
                });
            }

            // sources that can be used during upload as worksheet titles
            for (Worksheet worksheet : Worksheet.values()) {
                sourceRepository.findByName(worksheet.getSheetName()).orElseGet(() -> {
                    SourceEntity sourceEntity = new SourceEntity();
                    sourceEntity.setName(worksheet.getSheetName());
                    sourceEntity.setAnalysisType(worksheet.getAnalysisType());
                    return sourceRepository.save(sourceEntity);
                });
            }
        };
    }
}
