package de.aikiit.bilanzanalyser.entity.database;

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
            for (String source : List.of("Ausgaben", "Einnahmen", "HausNK", "regelmäßige Ausgaben")) {
                sourceRepository.findByName(source).orElseGet(() -> {
                    SourceEntity sourceEntity = new SourceEntity();
                    sourceEntity.setName(source);
                    return sourceRepository.save(sourceEntity);
                });
            }
        };
    }
}
