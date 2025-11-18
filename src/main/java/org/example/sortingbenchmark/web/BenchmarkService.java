package org.example.sortingbenchmark.web;

import org.example.sortingbenchmark.algorithms.*;
import org.example.sortingbenchmark.data.DataGenerator;
import org.example.sortingbenchmark.data.DataType;
import org.example.sortingbenchmark.model.BenchmarkResult;
import org.example.sortingbenchmark.model.MemoryStats;
import org.example.sortingbenchmark.model.StatisticalSummary;
import org.example.sortingbenchmark.storage.ResultRepository;
import org.example.sortingbenchmark.visualization.ChartGenerator;
import org.example.sortingbenchmark.visualization.ReportGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
public class BenchmarkService {

    @Autowired
    private ResultRepository resultRepository;

    private final Map<String, SortAlgorithm> algorithms = Map.of(
            "Bubble Sort", new BubbleSort(),
            "Selection Sort", new SelectionSort(),
            "Insertion Sort", new InsertionSort(),
            "Merge Sort", new MergeSort(),
            "Quick Sort", new QuickSort(),
            "Heap Sort", new HeapSort(),
            "Tim Sort", new TimSort()
    );

    public BenchmarkResult runBenchmark(String algorithmName, DataType dataType, int size, int iterations) {
        SortAlgorithm algorithm = algorithms.get(algorithmName);
        if (algorithm == null) {
            throw new IllegalArgumentException("Unknown algorithm: " + algorithmName);
        }

        List<Long> executionTimes = new ArrayList<>();
        List<Long> memoryUsage = new ArrayList<>();
        boolean allSortedCorrectly = true;

        for (int i = 0; i < iterations; i++) {
            int[] array = DataGenerator.generateArray(dataType, size);
            int[] arrayCopy = Arrays.copyOf(array, array.length);

            long memoryBefore = MemoryStats.getMemoryUsage();
            long startTime = System.nanoTime();

            algorithm.sort(arrayCopy);

            long endTime = System.nanoTime();
            long memoryAfter = MemoryStats.getMemoryUsage();

            executionTimes.add(endTime - startTime);
            memoryUsage.add(memoryAfter - memoryBefore);

            // Verify sort correctness
            if (!isSorted(arrayCopy)) {
                allSortedCorrectly = false;
            }
        }

        StatisticalSummary timeStats = new StatisticalSummary(executionTimes);
        StatisticalSummary memoryStats = new StatisticalSummary(memoryUsage);
        long avgMemory = (long) memoryStats.getMean();
        long avgTime = (long) timeStats.getMean();

        BenchmarkResult result = new BenchmarkResult(
                algorithmName, dataType.getDisplayName(), size, avgTime,
                avgMemory, iterations, timeStats.getMean(), timeStats.getStandardDeviation(),
                timeStats.getConfidenceInterval()
        );
        result.setSortedCorrectly(allSortedCorrectly);

        return resultRepository.save(result);
    }

    public ResultDTO runBenchmarkAndReturnDTO(String algorithmName, DataType dataType, int size, int iterations) {
        BenchmarkResult result = runBenchmark(algorithmName, dataType, size, iterations);
        return result.toDTO();
    }

    public CompletableFuture<List<BenchmarkResult>> runComprehensiveBenchmark(
            List<String> algorithmNames, List<DataType> dataTypes,
            List<Integer> sizes, int iterations) {

        return CompletableFuture.supplyAsync(() -> {
            List<BenchmarkResult> results = new ArrayList<>();

            for (String algorithm : algorithmNames) {
                for (DataType dataType : dataTypes) {
                    for (Integer size : sizes) {
                        try {
                            BenchmarkResult result = runBenchmark(algorithm, dataType, size, iterations);
                            results.add(result);
                            Thread.sleep(100); // Small delay to prevent system overload
                        } catch (Exception e) {
                            System.err.println("Error running benchmark: " + e.getMessage());
                        }
                    }
                }
            }

            return results;
        });
    }

    public CompletableFuture<List<ResultDTO>> runComprehensiveBenchmarkDTO(
            List<String> algorithmNames, List<DataType> dataTypes,
            List<Integer> sizes, int iterations) {

        return runComprehensiveBenchmark(algorithmNames, dataTypes, sizes, iterations)
                .thenApply(results -> results.stream()
                        .map(BenchmarkResult::toDTO)
                        .collect(Collectors.toList()));
    }

    public Map<String, Object> getBenchmarkSummary() {
        Map<String, Object> summary = new HashMap<>();

        List<BenchmarkResult> latestResults = resultRepository.findLatestResults();
        List<ResultDTO> latestDTOs = latestResults.stream()
                .map(BenchmarkResult::toDTO)
                .collect(Collectors.toList());

        summary.put("totalRuns", resultRepository.count());
        summary.put("algorithms", resultRepository.findDistinctAlgorithms());
        summary.put("dataTypes", resultRepository.findDistinctDataTypes());
        summary.put("latestResults", latestDTOs);

        return summary;
    }

    public String generateComprehensiveReport() {
        try {
            List<BenchmarkResult> allResults = resultRepository.findAll();
            return ReportGenerator.generateComprehensiveReport(allResults, "reports");
        } catch (Exception e) {
            return "Error generating report: " + e.getMessage();
        }
    }

    public List<Map<String, Object>> getPerformanceRankings() {
        List<BenchmarkResult> allResults = resultRepository.findAll();
        Map<String, Double> avgTimeByAlgorithm = new HashMap<>();
        Map<String, Double> avgEfficiencyByAlgorithm = new HashMap<>();

        for (BenchmarkResult result : allResults) {
            avgTimeByAlgorithm.merge(result.getAlgorithm(), result.getTimeMillis(),
                    (oldVal, newVal) -> (oldVal + newVal) / 2);
            avgEfficiencyByAlgorithm.merge(result.getAlgorithm(), result.getEfficiencyScore(),
                    (oldVal, newVal) -> (oldVal + newVal) / 2);
        }

        return avgTimeByAlgorithm.entrySet().stream()
                .sorted(Map.Entry.comparingByValue())
                .map(entry -> {
                    Map<String, Object> ranking = new HashMap<>();
                    ranking.put("algorithm", entry.getKey());
                    ranking.put("averageTimeMs", String.format("%.2f", entry.getValue()));
                    ranking.put("efficiencyScore", String.format("%.1f", avgEfficiencyByAlgorithm.get(entry.getKey())));
                    ranking.put("rank", avgTimeByAlgorithm.entrySet().stream()
                            .sorted(Map.Entry.comparingByValue())
                            .toList()
                            .indexOf(entry) + 1);
                    return ranking;
                })
                .toList();
    }

    public List<ResultDTO> getAllResultsDTO() {
        return resultRepository.findAll().stream()
                .map(BenchmarkResult::toDTO)
                .collect(Collectors.toList());
    }

    public List<ResultDTO> getResultsByAlgorithmDTO(String algorithm) {
        return resultRepository.findByAlgorithm(algorithm).stream()
                .map(BenchmarkResult::toDTO)
                .collect(Collectors.toList());
    }

    public Optional<ResultDTO> getResultByIdDTO(Long id) {
        return resultRepository.findById(id)
                .map(BenchmarkResult::toDTO);
    }

    public Map<String, List<ResultDTO>> getResultsGroupedByAlgorithm() {
        return resultRepository.findAll().stream()
                .map(BenchmarkResult::toDTO)
                .collect(Collectors.groupingBy(ResultDTO::getAlgorithm));
    }

    public Map<String, Object> getAdvancedStatistics() {
        List<ResultDTO> allDTOs = getAllResultsDTO();

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalResults", allDTOs.size());

        // Algorithm statistics
        Map<String, List<ResultDTO>> byAlgorithm = allDTOs.stream()
                .collect(Collectors.groupingBy(ResultDTO::getAlgorithm));

        Map<String, Object> algorithmStats = new HashMap<>();
        for (Map.Entry<String, List<ResultDTO>> entry : byAlgorithm.entrySet()) {
            Map<String, Object> algoStats = new HashMap<>();
            List<ResultDTO> algoResults = entry.getValue();

            double avgTime = algoResults.stream()
                    .mapToDouble(ResultDTO::getTimeMillis)
                    .average().orElse(0);
            double avgMemory = algoResults.stream()
                    .mapToDouble(ResultDTO::getMemoryKB)
                    .average().orElse(0);
            double avgEfficiency = algoResults.stream()
                    .mapToDouble(ResultDTO::getEfficiencyScore)
                    .average().orElse(0);

            algoStats.put("averageTimeMs", String.format("%.2f", avgTime));
            algoStats.put("averageMemoryKB", String.format("%.2f", avgMemory));
            algoStats.put("averageEfficiency", String.format("%.1f", avgEfficiency));
            algoStats.put("totalRuns", algoResults.size());

            algorithmStats.put(entry.getKey(), algoStats);
        }

        stats.put("algorithmStatistics", algorithmStats);

        // Overall best performer
        Optional<ResultDTO> bestPerformer = allDTOs.stream()
                .min(Comparator.comparingDouble(ResultDTO::getTimeMillis));
        bestPerformer.ifPresent(dto -> stats.put("fastestAlgorithm", dto.getAlgorithm()));

        // Most efficient
        Optional<ResultDTO> mostEfficient = allDTOs.stream()
                .max(Comparator.comparingDouble(ResultDTO::getEfficiencyScore));
        mostEfficient.ifPresent(dto -> stats.put("mostEfficientAlgorithm", dto.getAlgorithm()));

        return stats;
    }

    private boolean isSorted(int[] array) {
        for (int i = 0; i < array.length - 1; i++) {
            if (array[i] > array[i + 1]) {
                return false;
            }
        }
        return true;
    }
}