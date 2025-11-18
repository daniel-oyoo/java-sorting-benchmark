package org.example.sortingbenchmark.web;

import org.example.sortingbenchmark.data.DataType;
import org.example.sortingbenchmark.model.BenchmarkResult;
import org.example.sortingbenchmark.storage.ResultRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

@Controller
@RequestMapping("/api/benchmark")
@CrossOrigin(origins = "*")
public class WebController {

    @Autowired
    private BenchmarkService benchmarkService;

    @Autowired
    private ResultRepository resultRepository;

    // REST API Endpoints - DTO versions
    @PostMapping("/run")
    public ResponseEntity<ResultDTO> runSingleBenchmark(
            @RequestParam String algorithm,
            @RequestParam String dataType,
            @RequestParam int size,
            @RequestParam(defaultValue = "10") int iterations) {

        try {
            DataType type = DataType.valueOf(dataType.toUpperCase());
            ResultDTO result = benchmarkService.runBenchmarkAndReturnDTO(algorithm, type, size, iterations);
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/run-dto")
    public ResponseEntity<ResultDTO> runSingleBenchmarkDTO(
            @RequestBody BenchmarkRequestDTO request) {

        try {
            DataType type = DataType.valueOf(request.getDataType().toUpperCase());
            ResultDTO result = benchmarkService.runBenchmarkAndReturnDTO(
                    request.getAlgorithm(), type, request.getSize(), request.getIterations());
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/comprehensive")
    public ResponseEntity<Map<String, Object>> runComprehensiveBenchmark(
            @RequestBody ComprehensiveBenchmarkRequest request) {

        CompletableFuture<List<ResultDTO>> future =
                benchmarkService.runComprehensiveBenchmarkDTO(
                        request.getAlgorithms(),
                        request.getDataTypes(),
                        request.getSizes(),
                        request.getIterations()
                );

        Map<String, Object> response = Map.of(
                "status", "started",
                "message", "Comprehensive benchmark started in background",
                "expectedResults", request.getAlgorithms().size() * request.getDataTypes().size() * request.getSizes().size()
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/results")
    public ResponseEntity<List<ResultDTO>> getAllResults() {
        return ResponseEntity.ok(benchmarkService.getAllResultsDTO());
    }

    @GetMapping("/results/dto")
    public ResponseEntity<List<ResultDTO>> getAllResultsDTO() {
        return ResponseEntity.ok(benchmarkService.getAllResultsDTO());
    }

    @GetMapping("/results/algorithm/{algorithm}")
    public ResponseEntity<List<ResultDTO>> getResultsByAlgorithm(
            @PathVariable String algorithm) {
        return ResponseEntity.ok(benchmarkService.getResultsByAlgorithmDTO(algorithm));
    }

    @GetMapping("/results/{id}")
    public ResponseEntity<ResultDTO> getResultById(@PathVariable Long id) {
        Optional<ResultDTO> result = benchmarkService.getResultByIdDTO(id);
        return result.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/results/grouped")
    public ResponseEntity<Map<String, List<ResultDTO>>> getResultsGroupedByAlgorithm() {
        return ResponseEntity.ok(benchmarkService.getResultsGroupedByAlgorithm());
    }

    @GetMapping("/summary")
    public ResponseEntity<Map<String, Object>> getSummary() {
        return ResponseEntity.ok(benchmarkService.getBenchmarkSummary());
    }

    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getAdvancedStatistics() {
        return ResponseEntity.ok(benchmarkService.getAdvancedStatistics());
    }

    @GetMapping("/rankings")
    public ResponseEntity<List<Map<String, Object>>> getPerformanceRankings() {
        return ResponseEntity.ok(benchmarkService.getPerformanceRankings());
    }

    @PostMapping("/generate-report")
    public ResponseEntity<Map<String, String>> generateReport() {
        String reportPath = benchmarkService.generateComprehensiveReport();
        return ResponseEntity.ok(Map.of(
                "status", "success",
                "message", "Report generated successfully",
                "path", reportPath
        ));
    }

    @DeleteMapping("/results")
    public ResponseEntity<Map<String, String>> clearResults() {
        long countBefore = resultRepository.count();
        resultRepository.deleteAll();
        long countAfter = resultRepository.count();

        return ResponseEntity.ok(Map.of(
                "status", "success",
                "message", "All results cleared successfully",
                "deletedCount", String.valueOf(countBefore - countAfter)
        ));
    }

    @DeleteMapping("/results/{id}")
    public ResponseEntity<Map<String, String>> deleteResult(@PathVariable Long id) {
        if (resultRepository.existsById(id)) {
            resultRepository.deleteById(id);
            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "Result deleted successfully"
            ));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // Web UI Endpoints
    @GetMapping("/dashboard")
    public String showDashboard(Model model) {
        model.addAttribute("algorithms", resultRepository.findDistinctAlgorithms());
        model.addAttribute("dataTypes", resultRepository.findDistinctDataTypes());
        model.addAttribute("totalRuns", resultRepository.count());

        List<ResultDTO> latestResults = benchmarkService.getAllResultsDTO().stream()
                .limit(10)
                .toList();
        model.addAttribute("latestResults", latestResults);

        Map<String, Object> statistics = benchmarkService.getAdvancedStatistics();
        model.addAttribute("statistics", statistics);

        return "dashboard";
    }

    @GetMapping("/reports")
    public String showReports(Model model) {
        model.addAttribute("performanceRankings", benchmarkService.getPerformanceRankings());
        model.addAttribute("algorithmStats", benchmarkService.getAdvancedStatistics().get("algorithmStatistics"));
        return "reports";
    }

    @GetMapping("/results-view")
    public String showResultsView(Model model) {
        List<ResultDTO> allResults = benchmarkService.getAllResultsDTO();
        model.addAttribute("results", allResults);
        model.addAttribute("totalResults", allResults.size());
        return "results";
    }

    // Request DTOs
    public static class ComprehensiveBenchmarkRequest {
        private List<String> algorithms;
        private List<DataType> dataTypes;
        private List<Integer> sizes;
        private int iterations = 10;

        // Getters and setters
        public List<String> getAlgorithms() { return algorithms; }
        public void setAlgorithms(List<String> algorithms) { this.algorithms = algorithms; }

        public List<DataType> getDataTypes() { return dataTypes; }
        public void setDataTypes(List<DataType> dataTypes) { this.dataTypes = dataTypes; }

        public List<Integer> getSizes() { return sizes; }
        public void setSizes(List<Integer> sizes) { this.sizes = sizes; }

        public int getIterations() { return iterations; }
        public void setIterations(int iterations) { this.iterations = iterations; }
    }

    public static class BenchmarkRequestDTO {
        private String algorithm;
        private String dataType;
        private int size;
        private int iterations = 10;

        // Getters and setters
        public String getAlgorithm() { return algorithm; }
        public void setAlgorithm(String algorithm) { this.algorithm = algorithm; }

        public String getDataType() { return dataType; }
        public void setDataType(String dataType) { this.dataType = dataType; }

        public int getSize() { return size; }
        public void setSize(int size) { this.size = size; }

        public int getIterations() { return iterations; }
        public void setIterations(int iterations) { this.iterations = iterations; }
    }
}