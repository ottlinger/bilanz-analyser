package de.aikiit.bilanzanalyser.entity.database.repository;

import de.aikiit.bilanzanalyser.entity.AnalysisType;
import de.aikiit.bilanzanalyser.entity.database.BilanzRowEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface BilanzRowRepository extends JpaRepository<BilanzRowEntity, Long> {

    @Query("SELECT DISTINCT YEAR(b.date), MONTH(b.date) FROM BilanzRowEntity b WHERE b.date IS NOT NULL AND b.source.analysisType = :analysisType ORDER BY YEAR(b.date) DESC, MONTH(b.date) DESC")
    List<Object[]> findDistinctYearAndMonthByAnalysisType(@Param("analysisType") AnalysisType analysisType);

    @Query("SELECT COALESCE(c.name, '<empty>'), SUM(b.amount) FROM BilanzRowEntity b LEFT JOIN b.category c WHERE b.date >= :startDate AND b.date <= :endDate GROUP BY c.name ORDER BY SUM(b.amount) DESC")
    List<Object[]> sumAmountByCategoryBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT b FROM BilanzRowEntity b LEFT JOIN FETCH b.shop LEFT JOIN FETCH b.payment LEFT JOIN FETCH b.category c WHERE b.date >= :startDate AND b.date <= :endDate AND COALESCE(c.name, '<empty>') = :category ORDER BY b.date DESC, b.id DESC")
    List<BilanzRowEntity> findByMonthAndCategory(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate, @Param("category") String category);

    @Query("SELECT COALESCE(s.name, '<empty>'), SUM(b.amount) FROM BilanzRowEntity b LEFT JOIN b.shop s WHERE b.date >= :startDate AND b.date <= :endDate GROUP BY s.name ORDER BY SUM(b.amount) DESC")
    List<Object[]> sumAmountByShopBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT b FROM BilanzRowEntity b LEFT JOIN FETCH b.shop s LEFT JOIN FETCH b.payment LEFT JOIN FETCH b.category WHERE b.date >= :startDate AND b.date <= :endDate AND COALESCE(s.name, '<empty>') = :shop ORDER BY b.date DESC, b.id DESC")
    List<BilanzRowEntity> findByMonthAndShop(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate, @Param("shop") String shop);

    @Query("SELECT COALESCE(p.name, '<empty>'), SUM(b.amount) FROM BilanzRowEntity b LEFT JOIN b.payment p WHERE b.date >= :startDate AND b.date <= :endDate GROUP BY p.name ORDER BY SUM(b.amount) DESC")
    List<Object[]> sumAmountByPaymentBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT b FROM BilanzRowEntity b LEFT JOIN FETCH b.shop LEFT JOIN FETCH b.payment p LEFT JOIN FETCH b.category WHERE b.date >= :startDate AND b.date <= :endDate AND COALESCE(p.name, '<empty>') = :payment ORDER BY b.date DESC, b.id DESC")
    List<BilanzRowEntity> findByMonthAndPayment(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate, @Param("payment") String payment);

    @Query("SELECT COALESCE(b.description, '<empty>'), SUM(b.amount) FROM BilanzRowEntity b WHERE b.date >= :startDate AND b.date <= :endDate GROUP BY b.description ORDER BY SUM(b.amount) DESC")
    List<Object[]> sumAmountByDescriptionBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT b FROM BilanzRowEntity b LEFT JOIN FETCH b.shop LEFT JOIN FETCH b.payment LEFT JOIN FETCH b.category WHERE b.date >= :startDate AND b.date <= :endDate AND COALESCE(b.description, '<empty>') = :description ORDER BY b.date DESC, b.id DESC")
    List<BilanzRowEntity> findByMonthAndDescription(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate, @Param("description") String description);

    // AnalysisType-filtered queries for income/spending analysis
    @Query("SELECT COALESCE(c.name, '<empty>'), SUM(b.amount) FROM BilanzRowEntity b LEFT JOIN b.category c WHERE b.date >= :startDate AND b.date <= :endDate AND b.source.analysisType = :analysisType GROUP BY c.name ORDER BY SUM(b.amount) DESC")
    List<Object[]> sumAmountByCategoryBetweenByAnalysisType(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate, @Param("analysisType") AnalysisType analysisType);

    @Query("SELECT COALESCE(s.name, '<empty>'), SUM(b.amount) FROM BilanzRowEntity b LEFT JOIN b.shop s WHERE b.date >= :startDate AND b.date <= :endDate AND b.source.analysisType = :analysisType GROUP BY s.name ORDER BY SUM(b.amount) DESC")
    List<Object[]> sumAmountByShopBetweenByAnalysisType(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate, @Param("analysisType") AnalysisType analysisType);

    @Query("SELECT COALESCE(p.name, '<empty>'), SUM(b.amount) FROM BilanzRowEntity b LEFT JOIN b.payment p WHERE b.date >= :startDate AND b.date <= :endDate AND b.source.analysisType = :analysisType GROUP BY p.name ORDER BY SUM(b.amount) DESC")
    List<Object[]> sumAmountByPaymentBetweenByAnalysisType(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate, @Param("analysisType") AnalysisType analysisType);

    @Query("SELECT COALESCE(b.description, '<empty>'), SUM(b.amount) FROM BilanzRowEntity b WHERE b.date >= :startDate AND b.date <= :endDate AND b.source.analysisType = :analysisType GROUP BY b.description ORDER BY SUM(b.amount) DESC")
    List<Object[]> sumAmountByDescriptionBetweenByAnalysisType(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate, @Param("analysisType") AnalysisType analysisType);

    @Query("SELECT b FROM BilanzRowEntity b LEFT JOIN FETCH b.shop LEFT JOIN FETCH b.payment LEFT JOIN FETCH b.category c WHERE b.date >= :startDate AND b.date <= :endDate AND b.source.analysisType = :analysisType AND COALESCE(c.name, '<empty>') = :category ORDER BY b.date DESC, b.id DESC")
    List<BilanzRowEntity> findByMonthAndCategoryByAnalysisType(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate, @Param("analysisType") AnalysisType analysisType, @Param("category") String category);

    @Query("SELECT b FROM BilanzRowEntity b LEFT JOIN FETCH b.shop s LEFT JOIN FETCH b.payment LEFT JOIN FETCH b.category WHERE b.date >= :startDate AND b.date <= :endDate AND b.source.analysisType = :analysisType AND COALESCE(s.name, '<empty>') = :shop ORDER BY b.date DESC, b.id DESC")
    List<BilanzRowEntity> findByMonthAndShopByAnalysisType(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate, @Param("analysisType") AnalysisType analysisType, @Param("shop") String shop);

    @Query("SELECT b FROM BilanzRowEntity b LEFT JOIN FETCH b.shop LEFT JOIN FETCH b.payment p LEFT JOIN FETCH b.category WHERE b.date >= :startDate AND b.date <= :endDate AND b.source.analysisType = :analysisType AND COALESCE(p.name, '<empty>') = :payment ORDER BY b.date DESC, b.id DESC")
    List<BilanzRowEntity> findByMonthAndPaymentByAnalysisType(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate, @Param("analysisType") AnalysisType analysisType, @Param("payment") String payment);

    @Query("SELECT b FROM BilanzRowEntity b LEFT JOIN FETCH b.shop LEFT JOIN FETCH b.payment LEFT JOIN FETCH b.category WHERE b.date >= :startDate AND b.date <= :endDate AND b.source.analysisType = :analysisType AND COALESCE(b.description, '<empty>') = :description ORDER BY b.date DESC, b.id DESC")
    List<BilanzRowEntity> findByMonthAndDescriptionByAnalysisType(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate, @Param("analysisType") AnalysisType analysisType, @Param("description") String description);

    @Query("SELECT b FROM BilanzRowEntity b LEFT JOIN FETCH b.shop LEFT JOIN FETCH b.payment LEFT JOIN FETCH b.category LEFT JOIN FETCH b.source ORDER BY b.date DESC, b.id DESC")
    List<BilanzRowEntity> findAllWithRelations();

    @Query("SELECT YEAR(b.date), MONTH(b.date), SUM(b.amount) FROM BilanzRowEntity b WHERE b.date IS NOT NULL GROUP BY YEAR(b.date), MONTH(b.date) ORDER BY YEAR(b.date) ASC, MONTH(b.date) ASC")
    List<Object[]> sumAmountByMonth();

    @Query("SELECT YEAR(b.date), MONTH(b.date), COALESCE(c.name, '<empty>'), SUM(b.amount) FROM BilanzRowEntity b LEFT JOIN b.category c WHERE b.date IS NOT NULL GROUP BY YEAR(b.date), MONTH(b.date), c.name ORDER BY YEAR(b.date) ASC, MONTH(b.date) ASC, c.name ASC")
    List<Object[]> sumAmountByMonthAndCategory();

    @Query("SELECT YEAR(b.date), MONTH(b.date), COALESCE(c.name, '<empty>'), SUM(b.amount) FROM BilanzRowEntity b LEFT JOIN b.category c WHERE b.date IS NOT NULL AND b.source.analysisType = :analysisType GROUP BY YEAR(b.date), MONTH(b.date), c.name ORDER BY YEAR(b.date) ASC, MONTH(b.date) ASC, c.name ASC")
    List<Object[]> sumAmountByMonthAndCategoryByAnalysisType(@Param("analysisType") AnalysisType analysisType);

    @Query("SELECT YEAR(b.date), MONTH(b.date), b.source.analysisType, COALESCE(c.name, '<empty>'), SUM(b.amount) FROM BilanzRowEntity b LEFT JOIN b.category c WHERE b.date IS NOT NULL GROUP BY YEAR(b.date), MONTH(b.date), b.source.analysisType, c.name ORDER BY YEAR(b.date) ASC, MONTH(b.date) ASC, SUM(b.amount) DESC")
    List<Object[]> sumAmountByMonthAndAnalysisTypeAndCategory();
}
