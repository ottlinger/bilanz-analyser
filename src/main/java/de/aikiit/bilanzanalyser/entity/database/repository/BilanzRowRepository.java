package de.aikiit.bilanzanalyser.entity.database.repository;

import de.aikiit.bilanzanalyser.entity.database.BilanzRowEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface BilanzRowRepository extends JpaRepository<BilanzRowEntity, Long> {

    @Query("SELECT DISTINCT YEAR(b.date), MONTH(b.date) FROM BilanzRowEntity b WHERE b.date IS NOT NULL ORDER BY YEAR(b.date) DESC, MONTH(b.date) DESC")
    List<Object[]> findDistinctYearAndMonth();

    @Query("SELECT COALESCE(c.name, '<empty>'), SUM(b.amount) FROM BilanzRowEntity b LEFT JOIN b.category c WHERE b.date >= :startDate AND b.date <= :endDate GROUP BY c.name ORDER BY SUM(b.amount) DESC")
    List<Object[]> sumAmountByCategoryBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT b FROM BilanzRowEntity b LEFT JOIN FETCH b.shop LEFT JOIN FETCH b.payment LEFT JOIN FETCH b.category c WHERE b.date >= :startDate AND b.date <= :endDate AND COALESCE(c.name, '<empty>') = :category ORDER BY b.date DESC, b.id DESC")
    List<BilanzRowEntity> findByMonthAndCategory(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate, @Param("category") String category);
}