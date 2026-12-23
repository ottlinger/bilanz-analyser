package de.aikiit.bilanzanalyser.api;

import de.aikiit.bilanzanalyser.entity.database.repository.BilanzRowRepository;
import de.aikiit.bilanzanalyser.entity.database.repository.CategoryRepository;
import de.aikiit.bilanzanalyser.entity.database.repository.PaymentRepository;
import de.aikiit.bilanzanalyser.entity.database.repository.ShopRepository;
import de.aikiit.bilanzanalyser.entity.database.repository.SourceRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

@RestController
public final class EntityController {

    private final BilanzRowRepository bilanzRowRepository;
    private final CategoryRepository categoryRepository;
    private final PaymentRepository paymentRepository;
    private final ShopRepository shopRepository;
    private final SourceRepository sourceRepository;

    public EntityController(final BilanzRowRepository bilanzRowRepository,
                            final CategoryRepository categoryRepository,
                            final PaymentRepository paymentRepository,
                            final ShopRepository shopRepository,
                            final SourceRepository sourceRepository) {
        this.bilanzRowRepository = bilanzRowRepository;
        this.categoryRepository = categoryRepository;
        this.paymentRepository = paymentRepository;
        this.shopRepository = shopRepository;
        this.sourceRepository = sourceRepository;
    }

    @GetMapping("/entities")
    public ModelAndView entitiesPage(@RequestParam(value = "type", defaultValue = "bilanz-rows") final String type) {
        EntityType entityType = EntityType.fromString(type).orElse(EntityType.BILANZ_ROWS);
        ModelAndView mav = new ModelAndView("entities");
        mav.addObject("entityType", entityType.getKey());
        mav.addObject("entityLabel", entityType.getLabel());
        return mav;
    }

    @GetMapping("/api/entities")
    public ResponseEntity<List<?>> getEntities(@RequestParam(value = "type", defaultValue = "bilanz-rows") final String type) {
        var parsedType = EntityType.fromString(type);
        if (parsedType.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        List<?> result = switch (parsedType.get()) {
            case BILANZ_ROWS -> bilanzRowRepository.findAllWithRelations().stream()
                    .map(row -> new BilanzRowOverview(
                            row.getId(),
                            row.getDate(),
                            row.getAmount(),
                            row.getDescription() != null ? row.getDescription() : "",
                            row.getCategory() != null ? row.getCategory().getName() : "<empty>",
                            row.getShop() != null ? row.getShop().getName() : "<empty>",
                            row.getPayment() != null ? row.getPayment().getName() : "<empty>",
                            row.getSource() != null ? row.getSource().getName() : "<empty>"
                    ))
                    .toList();
            case CATEGORIES -> categoryRepository.findAll().stream()
                    .map(c -> new NamedEntityItem(c.getId(), c.getName()))
                    .toList();
            case PAYMENT -> paymentRepository.findAll().stream()
                    .map(p -> new NamedEntityItem(p.getId(), p.getName()))
                    .toList();
            case SHOP -> shopRepository.findAll().stream()
                    .map(s -> new NamedEntityItem(s.getId(), s.getName()))
                    .toList();
            case SOURCE -> sourceRepository.findAll().stream()
                    .map(s -> new NamedEntityItem(s.getId(), s.getName()))
                    .toList();
        };

        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/api/entities/bilanz-rows/{id}")
    public ResponseEntity<Void> deleteBilanzRow(@PathVariable("id") final Long id) {
        if (!bilanzRowRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        bilanzRowRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
