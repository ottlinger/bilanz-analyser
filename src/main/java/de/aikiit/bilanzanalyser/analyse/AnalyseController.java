package de.aikiit.bilanzanalyser.analyse;

import de.aikiit.bilanzanalyser.entity.AnalysisType;
import de.aikiit.bilanzanalyser.entity.database.CategoryEntity;
import de.aikiit.bilanzanalyser.entity.database.repository.CategoryRepository;
import de.aikiit.bilanzanalyser.upload.SourceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.ModelAndView;

import java.time.format.DateTimeParseException;
import java.util.List;

@RestController
@CrossOrigin // allow frontend access
public final class AnalyseController {
    private final CategoryRepository categoryRepository;
    private final SourceService sourceService;
    private final AnalyseService analyseService;

    public AnalyseController(final CategoryRepository categoryRepository, final SourceService sourceService, final AnalyseService analyseService) {
        this.categoryRepository = categoryRepository;
        this.sourceService = sourceService;
        this.analyseService = analyseService;
    }

    @GetMapping({"/analyse", "/analyse.html"})
    public ModelAndView analyse() {
        ModelAndView mav = new ModelAndView("analyse");
        mav.addObject("sources", sourceService.getSources());
        mav.addObject("months", analyseService.getAvailableMonthsByAnalysisType(AnalysisType.EXPENSE));
        return mav;
    }

    @GetMapping({"/analyse-income", "/analyse-income.html"})
    public ModelAndView analyseIncome() {
        ModelAndView mav = new ModelAndView("analyse-income");
        mav.addObject("sources", sourceService.getSources());
        mav.addObject("months", analyseService.getAvailableMonthsByAnalysisType(AnalysisType.INCOME));
        return mav;
    }

    @GetMapping({"/yearly-analyse", "/yearly-analyse.html"})
    public ModelAndView yearlyAnalyse() {
        return new ModelAndView("yearly-analyse");
    }

    @GetMapping({"/yearly-analyse-income", "/yearly-analyse-income.html"})
    public ModelAndView yearlyAnalyseIncome() {
        return new ModelAndView("yearly-analyse-income");
    }

    @GetMapping({"/monthly-overview", "/monthly-overview.html"})
    public ModelAndView monthlyOverview() {
        return new ModelAndView("monthly-overview");
    }

    @RequestMapping("/api/categories")
    public List<CategoryEntity> getCategories() {
        return categoryRepository.findAll();
    }

    @GetMapping("/api/analyse/yearly")
    public YearlyAnalysisData getYearlyAnalysis() {
        return analyseService.getYearlyAnalysisByAnalysisType(AnalysisType.EXPENSE);
    }

    @GetMapping("/api/analyse-income/yearly")
    public YearlyAnalysisData getYearlyAnalysisIncome() {
        return analyseService.getYearlyAnalysisByAnalysisType(AnalysisType.INCOME);
    }

    @GetMapping("/api/analyse/categories")
    public ResponseEntity<List<CategoryAmount>> getCategoryAmountsByMonth(@RequestParam("month") final String month) {
        return getSummaryByMonthAndDimension(month, AnalyseDimension.CATEGORY.name());
    }

    @GetMapping("/api/analyse/entries")
    public ResponseEntity<List<CategoryEntry>> getEntriesByMonthAndCategory(
            @RequestParam("month") final String month,
            @RequestParam("category") final String category) {
        return getDetailsByMonthDimensionAndValue(month, AnalyseDimension.CATEGORY.name(), category);
    }

    @GetMapping("/api/analyse/summary")
    public ResponseEntity<List<CategoryAmount>> getSummaryByMonthAndDimension(
            @RequestParam("month") final String month,
            @RequestParam(value = "dimension", defaultValue = "CATEGORY") final String dimension) {
        var parsedDimension = AnalyseDimension.fromString(dimension);
        if (month == null || month.isBlank() || parsedDimension.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        try {
            return ResponseEntity.ok(analyseService.getAmountsForMonthByAnalysisType(month.trim(), parsedDimension.get(), AnalysisType.EXPENSE));
        } catch (DateTimeParseException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/api/analyse-income/summary")
    public ResponseEntity<List<CategoryAmount>> getSummaryIncomeByMonthAndDimension(
            @RequestParam("month") final String month,
            @RequestParam(value = "dimension", defaultValue = "CATEGORY") final String dimension) {
        var parsedDimension = AnalyseDimension.fromString(dimension);
        if (month == null || month.isBlank() || parsedDimension.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        try {
            return ResponseEntity.ok(analyseService.getAmountsForMonthByAnalysisType(month.trim(), parsedDimension.get(), AnalysisType.INCOME));
        } catch (DateTimeParseException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/api/analyse/details")
    public ResponseEntity<List<CategoryEntry>> getDetailsByMonthDimensionAndValue(
            @RequestParam("month") final String month,
            @RequestParam(value = "dimension", defaultValue = "CATEGORY") final String dimension,
            @RequestParam("value") final String value) {
        var parsedDimension = AnalyseDimension.fromString(dimension);
        if (month == null || month.isBlank() || value == null || value.isBlank() || parsedDimension.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        try {
            return ResponseEntity.ok(analyseService.getEntriesForMonthAndValueByAnalysisType(month.trim(), parsedDimension.get(), value.trim(), AnalysisType.EXPENSE));
        } catch (DateTimeParseException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/api/analyse-income/details")
    public ResponseEntity<List<CategoryEntry>> getDetailsIncomeByMonthDimensionAndValue(
            @RequestParam("month") final String month,
            @RequestParam(value = "dimension", defaultValue = "CATEGORY") final String dimension,
            @RequestParam("value") final String value) {
        var parsedDimension = AnalyseDimension.fromString(dimension);
        if (month == null || month.isBlank() || value == null || value.isBlank() || parsedDimension.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        try {
            return ResponseEntity.ok(analyseService.getEntriesForMonthAndValueByAnalysisType(month.trim(), parsedDimension.get(), value.trim(), AnalysisType.INCOME));
        } catch (DateTimeParseException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/api/monthly-overview")
    public ResponseEntity<List<MonthlyOverviewData>> getMonthlyOverview() {
        return ResponseEntity.ok(analyseService.getMonthlyOverview());
    }
}
