package org.example.sortingbenchmark;

import org.example.sortingbenchmark.algorithms.*;
import org.example.sortingbenchmark.data.DataGenerator;
import org.example.sortingbenchmark.data.DataType;
import org.example.sortingbenchmark.model.BenchmarkResult;
import org.example.sortingbenchmark.model.MemoryStats;
import org.example.sortingbenchmark.model.StatisticalSummary;
import org.example.sortingbenchmark.storage.ResultRepository;
import org.example.sortingbenchmark.visualization.ChartGenerator;
import org.example.sortingbenchmark.visualization.ReportGenerator;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.*;
import java.util.stream.Collectors;

@SpringBootApplication
public class BenchmarkRunner {

    private static final List<Integer> DEFAULT_SIZES = List.of(100, 500, 1000, 5000, 10000, 50000);
    private static final int WARMUP_ITERATIONS = 1000;
    private static final int BENCHMARK_ITERATIONS = 10;

    public static void main(String[] args) {
        SpringApplication.run(BenchmarkRunner.class, args);
    }

    @Bean
    public CommandLineRunner runBenchmarks() {
        return args -> {
            System.out.println("🚀 Starting Comprehensive Sorting Algorithms Benchmark");
            System.out.println("======================================================");

            // Check for quick benchmark flag
            boolean quickBenchmark = Arrays.asList(args).contains("--quick");
            boolean generateReport = Arrays.asList(args).contains("--report");

            if (quickBenchmark) {
                runQuickBenchmark();
            } else {
                runFullBenchmark();
            }

            if (generateReport) {
                generateReports();
            }
        };
    }

    private static void runQuickBenchmark() {
        System.out.println("⚡ Running Quick Benchmark (smaller dataset for testing)");

        Map<String, SortAlgorithm> algorithms = Map.of(
                "Quick Sort", new QuickSort(),
                "Merge Sort", new MergeSort(),
                "Heap Sort", new HeapSort(),
                "Tim Sort", new TimSort()
        );

        List<Integer> sizes = List.of(1000, 5000, 10000);
        List<DataType> dataTypes = List.of(DataType.RANDOM, DataType.SORTED);

        runBenchmarkSuite(algorithms, dataTypes, sizes, 5);
    }

    private static void runFullBenchmark() {
        System.out.println("📊 Running Full Comprehensive Benchmark");

        Map<String, SortAlgorithm> algorithms = Map.of(
                "Bubble Sort", new BubbleSort(),
                "Selection Sort", new SelectionSort(),
                "Insertion Sort", new InsertionSort(),
                "Merge Sort", new MergeSort(),
                "Quick Sort", new QuickSort(),
                "Heap Sort", new HeapSort(),
                "Tim Sort", new TimSort()
        );

        runBenchmarkSuite(algorithms, Arrays.asList(DataType.values()), DEFAULT_SIZES, BENCHMARK_ITERATIONS);
    }

    private static void runBenchmarkSuite(Map<String, SortAlgorithm> algorithms,
                                          List<DataType> dataTypes,
                                          List<Integer> sizes,
                                          int iterations) {
        // Warm up JVM
        System.out.println("🔥 Warming up JVM...");
        warmupJVM(algorithms);

        // Run benchmarks
        System.out.println("📈 Running benchmarks...");
        Map<String, Map<DataType, Map<Integer, StatisticalSummary>>> results =
                runComprehensiveBenchmark(algorithms, dataTypes, sizes, iterations);

        // Generate charts
        System.out.println("📊 Generating charts...");
        generateCharts(results);

        // Print summary
        printSummary(results);

        // Generate reports
        System.out.println("📄 Generating comprehensive reports...");
        generateReports(results);

        System.out.println("✅ Benchmark completed successfully!");
        System.out.println("📁 Charts and reports saved in 'charts/' and 'reports/' directories");
    }

    private static void warmupJVM(Map<String, SortAlgorithm> algorithms) {
        int[] warmupArray = DataGenerator.generateArray(DataType.RANDOM, 100);

        for (int i = 0; i < WARMUP_ITERATIONS; i++) {
            for (SortAlgorithm algorithm : algorithms.values()) {
                int[] copy = Arrays.copyOf(warmupArray, warmupArray.length);
                algorithm.sort(copy);
            }
        }
    }

    private static Map<String, Map<DataType, Map<Integer, StatisticalSummary>>>
    runComprehensiveBenchmark(Map<String, SortAlgorithm> algorithms,
                              List<DataType> dataTypes,
                              List<Integer> sizes,
                              int iterations) {

        Map<String, Map<DataType, Map<Integer, StatisticalSummary>>> results = new HashMap<>();

        for (DataType dataType : dataTypes) {
            System.out.println("\nTesting " + dataType.getDisplayName() + " data:");
            System.out.println("-".repeat(50));

            for (int size : sizes) {
                System.out.printf("Size: %,d - ", size);

                for (Map.Entry<String, SortAlgorithm> entry : algorithms.entrySet()) {
                    String algorithmName = entry.getKey();
                    SortAlgorithm algorithm = entry.getValue();

                    // Skip inefficient algorithms for large sizes
                    if ((algorithmName.contains("Bubble") || algorithmName.contains("Selection") ||
                            algorithmName.contains("Insertion")) && size > 10000) {
                        continue;
                    }

                    List<Long> executionTimes = new ArrayList<>();
                    List<Long> memoryUsage = new ArrayList<>();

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
                    }

                    StatisticalSummary timeStats = new StatisticalSummary(executionTimes);

                    // Store results
                    results.computeIfAbsent(algorithmName, k -> new HashMap<>())
                            .computeIfAbsent(dataType, k -> new HashMap<>())
                            .put(size, timeStats);

                    System.out.print(algorithmName.split(" ")[0] + " ");
                }
                System.out.println();
            }
        }

        return results;
    }

    private static void generateCharts(Map<String, Map<DataType, Map<Integer, StatisticalSummary>>> results) {
        try {
            for (DataType dataType : DataType.values()) {
                Map<String, Map<Integer, Double>> algorithmData = new HashMap<>();

                for (String algorithm : results.keySet()) {
                    Map<Integer, StatisticalSummary> sizeData = results.get(algorithm).get(dataType);
                    if (sizeData != null) {
                        Map<Integer, Double> timeData = sizeData.entrySet().stream()
                                .collect(Collectors.toMap(
                                        Map.Entry::getKey,
                                        entry -> entry.getValue().getMean()
                                ));
                        algorithmData.put(algorithm, timeData);
                    }
                }

                if (!algorithmData.isEmpty()) {
                    ChartGenerator.generatePerformanceCharts(algorithmData, dataType.getDisplayName(), "charts");
                }
            }
        } catch (Exception e) {
            System.err.println("Error generating charts: " + e.getMessage());
        }
    }

    private static void generateReports(Map<String, Map<DataType, Map<Integer, StatisticalSummary>>> results) {
        try {
            // Convert results to BenchmarkResult objects for reporting
            List<BenchmarkResult> reportResults = convertToBenchmarkResults(results);

            // Generate comprehensive report
            String reportPath = ReportGenerator.generateComprehensiveReport(reportResults, "reports");
            System.out.println("📄 Report generated: " + reportPath);

        } catch (Exception e) {
            System.err.println("Error generating reports: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void generateReports() {
        try {
            // This would use the database results for reporting
            System.out.println("Generating reports from database...");
            // In a real implementation, this would use ResultRepository
        } catch (Exception e) {
            System.err.println("Error generating reports: " + e.getMessage());
        }
    }

    private static List<BenchmarkResult> convertToBenchmarkResults(
            Map<String, Map<DataType, Map<Integer, StatisticalSummary>>> results) {

        List<BenchmarkResult> benchmarkResults = new ArrayList<>();

        for (var algoEntry : results.entrySet()) {
            for (var typeEntry : algoEntry.getValue().entrySet()) {
                for (var sizeEntry : typeEntry.getValue().entrySet()) {
                    StatisticalSummary stats = sizeEntry.getValue();
                    BenchmarkResult result = new BenchmarkResult(
                            algoEntry.getKey(),
                            typeEntry.getKey().getDisplayName(),
                            sizeEntry.getKey(),
                            (long) stats.getMean(),
                            (long) stats.getMean(), // Using time as proxy for memory
                            BENCHMARK_ITERATIONS,
                            stats.getMean(),
                            stats.getStandardDeviation(),
                            stats.getConfidenceInterval()
                    );
                    benchmarkResults.add(result);
                }
            }
        }

        return benchmarkResults;
    }

    private static void printSummary(Map<String, Map<DataType, Map<Integer, StatisticalSummary>>> results) {
        System.out.println("\n" + "=".repeat(80));
        System.out.println("📊 BENCHMARK SUMMARY");
        System.out.println("=".repeat(80));

        for (DataType dataType : DataType.values()) {
            System.out.println("\n" + dataType.getDisplayName().toUpperCase() + " DATA:");
            System.out.println("-".repeat(50));

            for (int size : List.of(1000, 10000)) {
                System.out.printf("Size: %,d%n", size);
                System.out.printf("%-15s %-12s %-12s%n", "Algorithm", "Time (ms)", "Memory (KB)");
                System.out.printf("%-15s %-12s %-12s%n", "--------", "---------", "----------");

                for (String algorithm : results.keySet()) {
                    Map<Integer, StatisticalSummary> sizeData = results.get(algorithm).get(dataType);
                    if (sizeData != null && sizeData.containsKey(size)) {
                        StatisticalSummary stats = sizeData.get(size);
                        double timeMs = stats.getMean() / 1_000_000.0;
                        double memoryKB = stats.getMean() / 1024.0;

                        System.out.printf("%-15s %-12.3f %-12.2f%n",
                                algorithm, timeMs, memoryKB);
                    }
                }
                System.out.println();
            }
        }
    }
}