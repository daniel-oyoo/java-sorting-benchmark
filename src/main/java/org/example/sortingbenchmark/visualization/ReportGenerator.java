package com.sortingbenchmark.visualization;

import com.sortingbenchmark.model.BenchmarkResult;
import com.sortingbenchmark.model.StatisticalSummary;
import com.sortingbenchmark.web.ResultDTO;
import org.knowm.xchart.*;
import org.knowm.xchart.style.Styler;
import org.knowm.xchart.style.markers.SeriesMarkers;

import java.awt.*;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class ReportGenerator {

    private static final DateTimeFormatter TIMESTAMP_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

    public static String generateComprehensiveReport(
            List<BenchmarkResult> results,
            String outputDirectory) throws IOException {

        // Convert to DTOs for enhanced reporting
        List<ResultDTO> dtoResults = results.stream()
                .map(BenchmarkResult::toDTO)
                .collect(Collectors.toList());

        // Generate both original and DTO reports
        String originalReportDir = generateComprehensiveReportOriginal(results, outputDirectory);
        String dtoReportDir = generateDTOReport(dtoResults, outputDirectory);

        System.out.println("📊 Generated comprehensive reports:");
        System.out.println("   Original Reports: " + originalReportDir);
        System.out.println("   DTO Reports: " + dtoReportDir);

        return "Original: " + originalReportDir + ", DTO: " + dtoReportDir;
    }

    private static String generateComprehensiveReportOriginal(List<BenchmarkResult> results, String outputDirectory) throws IOException {
        String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMATTER);
        String reportDir = outputDirectory + "/original_report_" + timestamp;
        Files.createDirectories(Paths.get(reportDir));

        // Generate different report sections
        generateExecutiveSummary(results, reportDir);
        generateDetailedResults(results, reportDir);
        generateAlgorithmComparison(results, reportDir);
        generatePerformanceAnalysis(results, reportDir);
        generateHTMLReport(results, reportDir);

        return reportDir;
    }

    public static String generateDTOReport(List<ResultDTO> results, String outputDirectory) throws IOException {
        String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMATTER);
        String reportDir = outputDirectory + "/dto_report_" + timestamp;
        Files.createDirectories(Paths.get(reportDir));

        generateDTOExecutiveSummary(results, reportDir);
        generateDTODetailedResults(results, reportDir);
        generateDTOAnalysis(results, reportDir);
        generateDTOCharts(results, reportDir);

        return reportDir;
    }

    private static void generateDTOExecutiveSummary(List<ResultDTO> results, String reportDir) throws IOException {
        String filePath = reportDir + "/executive_summary_dto.txt";

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("SORTING ALGORITHMS BENCHMARK - DTO EXECUTIVE SUMMARY\n");
            writer.write("=".repeat(65) + "\n\n");

            writer.write("Generated: " + LocalDateTime.now() + "\n");
            writer.write("Total Results: " + results.size() + "\n\n");

            // Overall best algorithm by efficiency
            Optional<ResultDTO> bestEfficiency = results.stream()
                    .max(Comparator.comparingDouble(ResultDTO::getEfficiencyScore));

            if (bestEfficiency.isPresent()) {
                ResultDTO best = bestEfficiency.get();
                writer.write("🏆 MOST EFFICIENT ALGORITHM: " + best.getAlgorithm() + "\n");
                writer.write("   Efficiency Score: " + String.format("%.1f/100", best.getEfficiencyScore()) + "\n");
                writer.write("   Average Time: " + best.getFormattedTime() + "\n");
                writer.write("   Memory Usage: " + best.getFormattedMemory() + "\n\n");
            }

            // Performance by algorithm
            writer.write("📊 PERFORMANCE BY ALGORITHM:\n");
            Map<String, Double> avgEfficiencyByAlgorithm = results.stream()
                    .collect(Collectors.groupingBy(
                            ResultDTO::getAlgorithm,
                            Collectors.averagingDouble(ResultDTO::getEfficiencyScore)
                    ));

            avgEfficiencyByAlgorithm.entrySet().stream()
                    .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                    .forEach(entry -> {
                        try {
                            writer.write(String.format("  %-15s: %6.1f/100 (%s)%n",
                                    entry.getKey(), entry.getValue(), getEfficiencyRating(entry.getValue())));
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    });

            // Best algorithm for each data type
            writer.write("\n🎯 BEST ALGORITHM BY DATA TYPE:\n");
            Map<String, String> bestByType = findBestAlgorithmByDataTypeDTO(results);
            bestByType.forEach((dataType, algorithm) -> {
                try {
                    writer.write(String.format("  %-15s: %s%n", dataType, algorithm));
                } catch (IOException e) {
                    e.printStackTrace();
                }
            });
        }
    }

    private static void generateDTODetailedResults(List<ResultDTO> results, String reportDir) throws IOException {
        String filePath = reportDir + "/detailed_results_dto.csv";

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            // Enhanced CSV header with DTO fields
            writer.write("Algorithm,DataType,ArraySize,TimeMillis,MemoryKB,Iterations,Mean,StdDev,ConfidenceInterval,TimeComplexity,SpaceComplexity,EfficiencyScore,PerformanceCategory,VariabilityDescription,Timestamp\n");

            for (ResultDTO result : results) {
                writer.write(String.format("%s,%s,%d,%.6f,%.2f,%d,%.2f,%.2f,%.2f,%s,%s,%.1f,%s,%s,%s%n",
                        result.getAlgorithm(),
                        result.getDataType(),
                        result.getArraySize(),
                        result.getTimeMillis(),
                        result.getMemoryKB(),
                        result.getIterations(),
                        result.getMean(),
                        result.getStandardDeviation(),
                        result.getConfidenceInterval(),
                        result.getTimeComplexity(),
                        result.getSpaceComplexity(),
                        result.getEfficiencyScore(),
                        result.getPerformanceCategory(),
                        result.getVariabilityDescription(),
                        result.getTimestamp()
                ));
            }
        }
    }

    private static void generateDTOAnalysis(List<ResultDTO> results, String reportDir) throws IOException {
        String filePath = reportDir + "/dto_analysis.txt";

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("DETAILED DTO ANALYSIS\n");
            writer.write("=".repeat(25) + "\n\n");

            // Group by algorithm and analyze
            Map<String, List<ResultDTO>> byAlgorithm = results.stream()
                    .collect(Collectors.groupingBy(ResultDTO::getAlgorithm));

            for (Map.Entry<String, List<ResultDTO>> entry : byAlgorithm.entrySet()) {
                String algorithm = entry.getKey();
                List<ResultDTO> algoResults = entry.getValue();

                writer.write(algorithm.toUpperCase() + ":\n");
                writer.write("-".repeat(algorithm.length() + 1) + "\n");

                double avgEfficiency = algoResults.stream()
                        .mapToDouble(ResultDTO::getEfficiencyScore)
                        .average().orElse(0);
                double avgTime = algoResults.stream()
                        .mapToDouble(ResultDTO::getTimeMillis)
                        .average().orElse(0);
                double avgMemory = algoResults.stream()
                        .mapToDouble(ResultDTO::getMemoryKB)
                        .average().orElse(0);

                writer.write(String.format("  Average Efficiency: %.1f/100 (%s)%n",
                        avgEfficiency, getEfficiencyRating(avgEfficiency)));
                writer.write(String.format("  Average Time:       %.2f ms%n", avgTime));
                writer.write(String.format("  Average Memory:     %.2f KB%n", avgMemory));
                writer.write(String.format("  Theoretical Complexity: %s time, %s space%n",
                        algoResults.get(0).getTimeComplexity(), algoResults.get(0).getSpaceComplexity()));

                // Performance across different data types
                writer.write("  Performance by Data Type:\n");
                Map<String, Double> efficiencyByType = algoResults.stream()
                        .collect(Collectors.groupingBy(
                                ResultDTO::getDataType,
                                Collectors.averagingDouble(ResultDTO::getEfficiencyScore)
                        ));

                efficiencyByType.entrySet().stream()
                        .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                        .forEach(typeEntry -> {
                            try {
                                writer.write(String.format("    %-15s: %6.1f/100%n",
                                        typeEntry.getKey(), typeEntry.getValue()));
                            } catch (IOException e) {
                                e.printStackTrace();
                            }
                        });
                writer.write("\n");
            }
        }
    }

    private static void generateDTOCharts(List<ResultDTO> results, String reportDir) throws IOException {
        // Create efficiency comparison chart
        CategoryChart efficiencyChart = new CategoryChartBuilder()
                .width(1200)
                .height(800)
                .title("Algorithm Efficiency Scores (Higher is Better)")
                .xAxisTitle("Algorithms")
                .yAxisTitle("Efficiency Score (0-100)")
                .theme(Styler.ChartTheme.Matlab)
                .build();

        efficiencyChart.getStyler().setLegendPosition(Styler.LegendPosition.InsideNE);
        efficiencyChart.getStyler().setHasAnnotations(true);

        Map<String, Double> avgEfficiencyByAlgorithm = results.stream()
                .collect(Collectors.groupingBy(
                        ResultDTO::getAlgorithm,
                        Collectors.averagingDouble(ResultDTO::getEfficiencyScore)
                ));

        List<String> algorithms = new ArrayList<>(avgEfficiencyByAlgorithm.keySet());
        List<Double> efficiencies = algorithms.stream()
                .map(avgEfficiencyByAlgorithm::get)
                .collect(Collectors.toList());

        efficiencyChart.addSeries("Efficiency Score", algorithms, efficiencies);

        // Color bars based on efficiency
        Color[] colors = new Color[algorithms.size()];
        for (int i = 0; i < algorithms.size(); i++) {
            double efficiency = efficiencies.get(i);
            if (efficiency >= 80) colors[i] = Color.GREEN;
            else if (efficiency >= 60) colors[i] = Color.ORANGE;
            else colors[i] = Color.RED;
        }

        efficiencyChart.getStyler().setSeriesColors(colors);

        BitmapEncoder.saveBitmap(efficiencyChart, reportDir + "/efficiency_comparison", BitmapEncoder.BitmapFormat.PNG);
    }

    private static String getEfficiencyRating(double score) {
        if (score >= 90) return "Excellent";
        else if (score >= 75) return "Good";
        else if (score >= 60) return "Average";
        else return "Poor";
    }

    private static Map<String, String> findBestAlgorithmByDataTypeDTO(List<ResultDTO> results) {
        Map<String, String> bestByType = new HashMap<>();

        Map<String, List<ResultDTO>> byDataType = results.stream()
                .collect(Collectors.groupingBy(ResultDTO::getDataType));

        for (Map.Entry<String, List<ResultDTO>> entry : byDataType.entrySet()) {
            String dataType = entry.getKey();
            List<ResultDTO> typeResults = entry.getValue();

            String bestAlgo = typeResults.stream()
                    .collect(Collectors.groupingBy(
                            ResultDTO::getAlgorithm,
                            Collectors.averagingDouble(ResultDTO::getEfficiencyScore)
                    ))
                    .entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey)
                    .orElse("N/A");

            bestByType.put(dataType, bestAlgo);
        }

        return bestByType;
    }

    // Original reporting methods (keep existing implementation)
    private static void generateExecutiveSummary(List<BenchmarkResult> results, String reportDir) throws IOException {
        String filePath = reportDir + "/executive_summary.txt";

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("SORTING ALGORITHMS BENCHMARK - EXECUTIVE SUMMARY\n");
            writer.write("=".repeat(60) + "\n\n");

            writer.write("Generated: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) + "\n");
            writer.write("Total Benchmark Runs: " + results.size() + "\n\n");

            // Overall fastest algorithm
            Map<String, Double> avgTimeByAlgorithm = calculateAverageTimeByAlgorithm(results);
            String fastestAlgo = avgTimeByAlgorithm.entrySet().stream()
                    .min(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey)
                    .orElse("N/A");

            writer.write("🏆 OVERALL FASTEST ALGORITHM: " + fastestAlgo + "\n");
            writer.write("Average Time: " + String.format("%,.2f", avgTimeByAlgorithm.get(fastestAlgo) / 1_000_000) + " ms\n\n");

            // Performance by data type
            writer.write("📊 PERFORMANCE BY DATA TYPE:\n");
            Map<String, Double> avgTimeByDataType = calculateAverageTimeByDataType(results);
            avgTimeByDataType.entrySet().stream()
                    .sorted(Map.Entry.comparingByValue())
                    .forEach(entry -> {
                        try {
                            writer.write(String.format("  %-15s: %,10.2f ms%n",
                                    entry.getKey(), entry.getValue() / 1_000_000));
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    });
            writer.write("\n");

            // Memory efficiency
            writer.write("💾 MEMORY EFFICIENCY (Lower is Better):\n");
            Map<String, Double> avgMemoryByAlgorithm = calculateAverageMemoryByAlgorithm(results);
            avgMemoryByAlgorithm.entrySet().stream()
                    .sorted(Map.Entry.comparingByValue())
                    .forEach(entry -> {
                        try {
                            writer.write(String.format("  %-15s: %,10.2f KB%n",
                                    entry.getKey(), entry.getValue() / 1024.0));
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    });
            writer.write("\n");

            // Key Insights
            writer.write("🔍 KEY INSIGHTS:\n");
            generateKeyInsights(results, writer);
        }
    }

    private static void generateDetailedResults(List<BenchmarkResult> results, String reportDir) throws IOException {
        String filePath = reportDir + "/detailed_results.csv";

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            // Write CSV header
            writer.write("Algorithm,DataType,ArraySize,TimeNanos,MemoryBytes,Iterations,Mean,StdDev,ConfidenceInterval,Timestamp\n");

            // Write data rows
            for (BenchmarkResult result : results) {
                writer.write(String.format("%s,%s,%d,%d,%d,%d,%.2f,%.2f,%.2f,%s%n",
                        result.getAlgorithm(),
                        result.getDataType(),
                        result.getArraySize(),
                        result.getTimeNanos(),
                        result.getMemoryUsed(),
                        result.getIterations(),
                        result.getMean(),
                        result.getStandardDeviation(),
                        result.getConfidenceInterval(),
                        result.getTimestamp()
                ));
            }
        }
    }

    private static void generateAlgorithmComparison(List<BenchmarkResult> results, String reportDir) throws IOException {
        String filePath = reportDir + "/algorithm_comparison.txt";

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("ALGORITHM COMPARISON ANALYSIS\n");
            writer.write("=".repeat(50) + "\n\n");

            Map<String, List<BenchmarkResult>> resultsByAlgorithm = results.stream()
                    .collect(Collectors.groupingBy(BenchmarkResult::getAlgorithm));

            for (Map.Entry<String, List<BenchmarkResult>> entry : resultsByAlgorithm.entrySet()) {
                String algorithm = entry.getKey();
                List<BenchmarkResult> algoResults = entry.getValue();

                writer.write(algorithm.toUpperCase() + ":\n");
                writer.write("-".repeat(algorithm.length() + 1) + "\n");

                double avgTime = algoResults.stream()
                        .mapToLong(BenchmarkResult::getTimeNanos)
                        .average().orElse(0);
                double avgMemory = algoResults.stream()
                        .mapToLong(BenchmarkResult::getMemoryUsed)
                        .average().orElse(0);

                writer.write(String.format("  Average Time:     %,12.2f ns%n", avgTime));
                writer.write(String.format("  Average Memory:   %,12.2f bytes%n", avgMemory));
                writer.write(String.format("  Time/Memory Ratio: %,10.2f ns/byte%n", avgTime / Math.max(1, avgMemory)));

                // Performance by data type
                writer.write("  Performance by Data Type:\n");
                Map<String, Double> timeByType = algoResults.stream()
                        .collect(Collectors.groupingBy(
                                BenchmarkResult::getDataType,
                                Collectors.averagingLong(BenchmarkResult::getTimeNanos)
                        ));

                timeByType.entrySet().stream()
                        .sorted(Map.Entry.comparingByValue())
                        .forEach(typeEntry -> {
                            try {
                                writer.write(String.format("    %-15s: %,10.2f ns%n",
                                        typeEntry.getKey(), typeEntry.getValue()));
                            } catch (IOException e) {
                                e.printStackTrace();
                            }
                        });
                writer.write("\n");
            }
        }
    }

    private static void generatePerformanceAnalysis(List<BenchmarkResult> results, String reportDir) throws IOException {
        String filePath = reportDir + "/performance_analysis.txt";

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("PERFORMANCE ANALYSIS AND RECOMMENDATIONS\n");
            writer.write("=".repeat(55) + "\n\n");

            // Best algorithm for each data type
            writer.write("🎯 RECOMMENDED ALGORITHMS BY DATA TYPE:\n");
            Map<String, String> bestAlgoByType = findBestAlgorithmByDataType(results);
            bestAlgoByType.forEach((dataType, algorithm) -> {
                try {
                    writer.write(String.format("  %-15s: %s%n", dataType, algorithm));
                } catch (IOException e) {
                    e.printStackTrace();
                }
            });
            writer.write("\n");

            // Scalability analysis
            writer.write("📈 SCALABILITY ANALYSIS:\n");
            analyzeScalability(results, writer);
            writer.write("\n");

            // Memory vs Time trade-offs
            writer.write("⚖️ TIME-MEMORY TRADE-OFFS:\n");
            analyzeTimeMemoryTradeoffs(results, writer);
        }

        // Generate comparison charts
        generateComparisonCharts(results, reportDir);
    }

    private static void generateHTMLReport(List<BenchmarkResult> results, String reportDir) throws IOException {
        String filePath = reportDir + "/benchmark_report.html";

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("""
                <!DOCTYPE html>
                <html lang="en">
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    <title>Sorting Algorithms Benchmark Report</title>
                    <style>
                        body { font-family: Arial, sans-serif; margin: 40px; background: #f5f5f5; }
                        .container { max-width: 1200px; margin: 0 auto; background: white; padding: 30px; border-radius: 10px; box-shadow: 0 2px 10px rgba(0,0,0,0.1); }
                        h1 { color: #2c3e50; border-bottom: 3px solid #3498db; padding-bottom: 10px; }
                        h2 { color: #34495e; margin-top: 30px; }
                        .summary-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(300px, 1fr)); gap: 20px; margin: 20px 0; }
                        .summary-card { background: #ecf0f1; padding: 20px; border-radius: 8px; border-left: 4px solid #3498db; }
                        .algorithm-table { width: 100%; border-collapse: collapse; margin: 20px 0; }
                        .algorithm-table th, .algorithm-table td { padding: 12px; text-align: left; border-bottom: 1px solid #ddd; }
                        .algorithm-table th { background: #34495e; color: white; }
                        .algorithm-table tr:hover { background: #f8f9fa; }
                        .best { background: #d4edda !important; font-weight: bold; }
                        .worst { background: #f8d7da !important; }
                        .insight { background: #fff3cd; padding: 15px; border-radius: 5px; margin: 10px 0; border-left: 4px solid #ffc107; }
                        .chart-container { margin: 30px 0; text-align: center; }
                        .chart-container img { max-width: 100%; height: auto; border: 1px solid #ddd; border-radius: 5px; }
                    </style>
                </head>
                <body>
                    <div class="container">
                        <h1>🚀 Sorting Algorithms Benchmark Report</h1>
                        <div class="summary-grid">
                """);

            // Executive Summary Cards
            Map<String, Double> avgTimeByAlgorithm = calculateAverageTimeByAlgorithm(results);
            Map.Entry<String, Double> fastest = avgTimeByAlgorithm.entrySet().stream()
                    .min(Map.Entry.comparingByValue())
                    .orElse(null);

            Map<String, Double> avgMemoryByAlgorithm = calculateAverageMemoryByAlgorithm(results);
            Map.Entry<String, Double> mostMemoryEfficient = avgMemoryByAlgorithm.entrySet().stream()
                    .min(Map.Entry.comparingByValue())
                    .orElse(null);

            writer.write(String.format("""
                            <div class="summary-card">
                                <h3>🏆 Fastest Algorithm</h3>
                                <p><strong>%s</strong></p>
                                <p>Average Time: <strong>%,.2f ms</strong></p>
                            </div>
                            <div class="summary-card">
                                <h3>💾 Most Memory Efficient</h3>
                                <p><strong>%s</strong></p>
                                <p>Average Memory: <strong>%,.2f KB</strong></p>
                            </div>
                            <div class="summary-card">
                                <h3>📊 Test Coverage</h3>
                                <p><strong>%d</strong> Algorithms</p>
                                <p><strong>%d</strong> Data Types</p>
                                <p><strong>%d</strong> Total Runs</p>
                            </div>
                """,
                    fastest != null ? fastest.getKey() : "N/A",
                    fastest != null ? fastest.getValue() / 1_000_000 : 0,
                    mostMemoryEfficient != null ? mostMemoryEfficient.getKey() : "N/A",
                    mostMemoryEfficient != null ? mostMemoryEfficient.getValue() / 1024 : 0,
                    new HashSet<>(results.stream().map(BenchmarkResult::getAlgorithm).toList()).size(),
                    new HashSet<>(results.stream().map(BenchmarkResult::getDataType).toList()).size(),
                    results.size()
            ));

            writer.write("""
                        </div>
                        
                        <h2>📈 Performance Summary</h2>
                        <table class="algorithm-table">
                            <thead>
                                <tr>
                                    <th>Algorithm</th>
                                    <th>Avg Time (ms)</th>
                                    <th>Avg Memory (KB)</th>
                                    <th>Time/Memory Ratio</th>
                                    <th>Best For</th>
                                </tr>
                            </thead>
                            <tbody>
                """);

            // Algorithm performance table
            Map<String, List<BenchmarkResult>> byAlgorithm = results.stream()
                    .collect(Collectors.groupingBy(BenchmarkResult::getAlgorithm));

            Map<String, String> bestForAlgo = findBestUseCaseForAlgorithms(results);

            for (Map.Entry<String, List<BenchmarkResult>> entry : byAlgorithm.entrySet()) {
                String algorithm = entry.getKey();
                List<BenchmarkResult> algoResults = entry.getValue();

                double avgTime = algoResults.stream()
                        .mapToLong(BenchmarkResult::getTimeNanos)
                        .average().orElse(0);
                double avgMemory = algoResults.stream()
                        .mapToLong(BenchmarkResult::getMemoryUsed)
                        .average().orElse(0);

                boolean isFastest = fastest != null && algorithm.equals(fastest.getKey());
                boolean isMostEfficient = mostMemoryEfficient != null && algorithm.equals(mostMemoryEfficient.getKey());

                String rowClass = "";
                if (isFastest) rowClass = "best";
                else if (avgTime > fastest.getValue() * 10) rowClass = "worst"; // 10x slower than fastest

                writer.write(String.format("""
                                <tr class="%s">
                                    <td><strong>%s</strong></td>
                                    <td>%,.2f</td>
                                    <td>%,.2f</td>
                                    <td>%,.2f</td>
                                    <td>%s</td>
                                </tr>
                    """,
                        rowClass,
                        algorithm,
                        avgTime / 1_000_000,
                        avgMemory / 1024,
                        avgTime / Math.max(1, avgMemory),
                        bestForAlgo.getOrDefault(algorithm, "General")
                ));
            }

            writer.write("""
                            </tbody>
                        </table>
                        
                        <h2>🔍 Key Insights</h2>
                """);

            // Generate insights
            generateHTMLInsights(results, writer);

            writer.write("""
                        <div class="chart-container">
                            <h2>📊 Performance Charts</h2>
                            <p><em>Charts are generated in the reports directory as PNG files</em></p>
                            <!-- Charts would be embedded here in a real implementation -->
                        </div>
                        
                        <footer style="margin-top: 40px; padding-top: 20px; border-top: 1px solid #ddd; text-align: center; color: #7f8c8d;">
                            <p>Generated on %s by Java Sorting Benchmark Suite</p>
                        </footer>
                    </div>
                </body>
                </html>
                """, LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        }
    }

    private static void generateComparisonCharts(List<BenchmarkResult> results, String reportDir) throws IOException {
        // Create algorithm comparison chart
        CategoryChart chart = new CategoryChartBuilder()
                .width(1000)
                .height(600)
                .title("Algorithm Performance Comparison")
                .xAxisTitle("Algorithms")
                .yAxisTitle("Average Time (ms)")
                .theme(Styler.ChartTheme.Matlab)
                .build();

        chart.getStyler().setLegendPosition(Styler.LegendPosition.InsideNE);
        chart.getStyler().setHasAnnotations(true);

        Map<String, Double> avgTimeByAlgorithm = calculateAverageTimeByAlgorithm(results);

        List<String> algorithms = new ArrayList<>(avgTimeByAlgorithm.keySet());
        List<Double> times = algorithms.stream()
                .map(algo -> avgTimeByAlgorithm.get(algo) / 1_000_000)
                .collect(Collectors.toList());

        chart.addSeries("Execution Time", algorithms, times);

        // Color bars based on performance
        double minTime = times.stream().min(Double::compare).orElse(0.0);
        Color[] colors = new Color[algorithms.size()];
        for (int i = 0; i < algorithms.size(); i++) {
            if (times.get(i) == minTime) {
                colors[i] = Color.GREEN; // Fastest
            } else if (times.get(i) > minTime * 5) {
                colors[i] = Color.RED; // Slowest
            } else {
                colors[i] = Color.BLUE; // Average
            }
        }

        chart.getStyler().setSeriesColors(colors);

        BitmapEncoder.saveBitmap(chart, reportDir + "/algorithm_comparison", BitmapEncoder.BitmapFormat.PNG);
    }

    private static void generateKeyInsights(List<BenchmarkResult> results, BufferedWriter writer) throws IOException {
        Map<String, Double> avgTimeByAlgorithm = calculateAverageTimeByAlgorithm(results);
        Map<String, Double> avgMemoryByAlgorithm = calculateAverageMemoryByAlgorithm(results);

        // Find fastest and slowest
        Map.Entry<String, Double> fastest = avgTimeByAlgorithm.entrySet().stream()
                .min(Map.Entry.comparingByValue())
                .orElse(null);
        Map.Entry<String, Double> slowest = avgTimeByAlgorithm.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .orElse(null);

        if (fastest != null && slowest != null) {
            double speedDifference = slowest.getValue() / fastest.getValue();
            writer.write(String.format("• %s is %.1fx faster than %s%n",
                    fastest.getKey(), speedDifference, slowest.getKey()));
        }

        // Memory insights
        Map.Entry<String, Double> mostEfficient = avgMemoryByAlgorithm.entrySet().stream()
                .min(Map.Entry.comparingByValue())
                .orElse(null);
        Map.Entry<String, Double> leastEfficient = avgMemoryByAlgorithm.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .orElse(null);

        if (mostEfficient != null && leastEfficient != null) {
            double memoryDifference = leastEfficient.getValue() / mostEfficient.getValue();
            writer.write(String.format("• %s uses %.1fx less memory than %s%n",
                    mostEfficient.getKey(), memoryDifference, leastEfficient.getKey()));
        }

        // Data type insights
        Map<String, String> bestByType = findBestAlgorithmByDataType(results);
        writer.write("• Best algorithm choices by data type:\n");
        bestByType.forEach((type, algo) -> {
            try {
                writer.write(String.format("  - %s: %s%n", type, algo));
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }

    private static void generateHTMLInsights(List<BenchmarkResult> results, BufferedWriter writer) throws IOException {
        Map<String, Double> avgTimeByAlgorithm = calculateAverageTimeByAlgorithm(results);

        Map.Entry<String, Double> fastest = avgTimeByAlgorithm.entrySet().stream()
                .min(Map.Entry.comparingByValue())
                .orElse(null);
        Map.Entry<String, Double> slowest = avgTimeByAlgorithm.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .orElse(null);

        if (fastest != null && slowest != null) {
            double speedDifference = slowest.getValue() / fastest.getValue();
            writer.write(String.format("""
                            <div class="insight">
                                <strong>⚡ Performance Gap:</strong> %s is <strong>%.1fx faster</strong> than %s for average cases.
                                Consider using %s for performance-critical applications.
                            </div>
                """, fastest.getKey(), speedDifference, slowest.getKey(), fastest.getKey()));
        }

        // Memory insight
        Map<String, Double> avgMemoryByAlgorithm = calculateAverageMemoryByAlgorithm(results);
        Map.Entry<String, Double> mostEfficient = avgMemoryByAlgorithm.entrySet().stream()
                .min(Map.Entry.comparingByValue())
                .orElse(null);

        if (mostEfficient != null) {
            writer.write(String.format("""
                            <div class="insight">
                                <strong>💾 Memory Efficiency:</strong> %s is the most memory-efficient algorithm, 
                                making it suitable for memory-constrained environments or large datasets.
                            </div>
                """, mostEfficient.getKey()));
        }

        // Scalability insight
        writer.write("""
                        <div class="insight">
                            <strong>📈 Scalability:</strong> O(n log n) algorithms (Merge Sort, Quick Sort, Heap Sort) 
                            show better performance scaling with larger input sizes compared to O(n²) algorithms.
                        </div>
                        
                        <div class="insight">
                            <strong>🎯 Use Case Recommendations:</strong>
                            <ul>
                                <li><strong>Small datasets (&lt;1000 elements):</strong> Insertion Sort (simple, stable)</li>
                                <li><strong>General purpose:</strong> Quick Sort or Tim Sort</li>
                                <li><strong>Memory-constrained:</strong> Heap Sort</li>
                                <li><strong>Stable sort required:</strong> Merge Sort or Tim Sort</li>
                                <li><strong>Nearly sorted data:</strong> Insertion Sort or Tim Sort</li>
                            </ul>
                        </div>
            """);
    }

    private static void analyzeScalability(List<BenchmarkResult> results, BufferedWriter writer) throws IOException {
        Map<String, Map<Integer, Double>> timeBySizeAndAlgorithm = new HashMap<>();

        for (BenchmarkResult result : results) {
            timeBySizeAndAlgorithm
                    .computeIfAbsent(result.getAlgorithm(), k -> new HashMap<>())
                    .put(result.getArraySize(), (double) result.getTimeNanos());
        }

        for (Map.Entry<String, Map<Integer, Double>> entry : timeBySizeAndAlgorithm.entrySet()) {
            String algorithm = entry.getKey();
            Map<Integer, Double> sizeData = entry.getValue();

            if (sizeData.size() >= 2) {
                List<Integer> sizes = new ArrayList<>(sizeData.keySet());
                Collections.sort(sizes);

                double growthRate = calculateGrowthRate(sizes, sizeData);
                writer.write(String.format("  %-15s: Growth rate: %.2fx per 10x size increase%n",
                        algorithm, growthRate));
            }
        }
    }

    private static void analyzeTimeMemoryTradeoffs(List<BenchmarkResult> results, BufferedWriter writer) throws IOException {
        Map<String, Double> timeMemoryRatio = new HashMap<>();

        Map<String, List<BenchmarkResult>> byAlgorithm = results.stream()
                .collect(Collectors.groupingBy(BenchmarkResult::getAlgorithm));

        for (Map.Entry<String, List<BenchmarkResult>> entry : byAlgorithm.entrySet()) {
            String algorithm = entry.getKey();
            List<BenchmarkResult> algoResults = entry.getValue();

            double avgTime = algoResults.stream()
                    .mapToLong(BenchmarkResult::getTimeNanos)
                    .average().orElse(0);
            double avgMemory = algoResults.stream()
                    .mapToLong(BenchmarkResult::getMemoryUsed)
                    .average().orElse(0);

            double ratio = avgTime / Math.max(1, avgMemory);
            timeMemoryRatio.put(algorithm, ratio);
        }

        writer.write("  Time/Memory Efficiency Ratio (lower is better):\n");
        timeMemoryRatio.entrySet().stream()
                .sorted(Map.Entry.comparingByValue())
                .forEach(entry -> {
                    try {
                        writer.write(String.format("    %-15s: %10.2f ns/byte%n",
                                entry.getKey(), entry.getValue()));
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                });
    }

    // Helper methods
    private static Map<String, Double> calculateAverageTimeByAlgorithm(List<BenchmarkResult> results) {
        return results.stream()
                .collect(Collectors.groupingBy(
                        BenchmarkResult::getAlgorithm,
                        Collectors.averagingLong(BenchmarkResult::getTimeNanos)
                ));
    }

    private static Map<String, Double> calculateAverageTimeByDataType(List<BenchmarkResult> results) {
        return results.stream()
                .collect(Collectors.groupingBy(
                        BenchmarkResult::getDataType,
                        Collectors.averagingLong(BenchmarkResult::getTimeNanos)
                ));
    }

    private static Map<String, Double> calculateAverageMemoryByAlgorithm(List<BenchmarkResult> results) {
        return results.stream()
                .collect(Collectors.groupingBy(
                        BenchmarkResult::getAlgorithm,
                        Collectors.averagingLong(BenchmarkResult::getMemoryUsed)
                ));
    }

    private static Map<String, String> findBestAlgorithmByDataType(List<BenchmarkResult> results) {
        Map<String, String> bestByType = new HashMap<>();

        Map<String, List<BenchmarkResult>> byDataType = results.stream()
                .collect(Collectors.groupingBy(BenchmarkResult::getDataType));

        for (Map.Entry<String, List<BenchmarkResult>> entry : byDataType.entrySet()) {
            String dataType = entry.getKey();
            List<BenchmarkResult> typeResults = entry.getValue();

            String bestAlgo = typeResults.stream()
                    .collect(Collectors.groupingBy(
                            BenchmarkResult::getAlgorithm,
                            Collectors.averagingLong(BenchmarkResult::getTimeNanos)
                    ))
                    .entrySet().stream()
                    .min(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey)
                    .orElse("N/A");

            bestByType.put(dataType, bestAlgo);
        }

        return bestByType;
    }

    private static Map<String, String> findBestUseCaseForAlgorithms(List<BenchmarkResult> results) {
        Map<String, String> bestUseCase = new HashMap<>();
        Map<String, List<BenchmarkResult>> byAlgorithm = results.stream()
                .collect(Collectors.groupingBy(BenchmarkResult::getAlgorithm));

        for (Map.Entry<String, List<BenchmarkResult>> entry : byAlgorithm.entrySet()) {
            String algorithm = entry.getKey();
            List<BenchmarkResult> algoResults = entry.getValue();

            // Find data type where this algorithm performs best relative to others
            String bestDataType = algoResults.stream()
                    .collect(Collectors.groupingBy(
                            BenchmarkResult::getDataType,
                            Collectors.averagingLong(BenchmarkResult::getTimeNanos)
                    ))
                    .entrySet().stream()
                    .min(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey)
                    .orElse("General");

            bestUseCase.put(algorithm, bestDataType);
        }

        return bestUseCase;
    }

    private static double calculateGrowthRate(List<Integer> sizes, Map<Integer, Double> sizeData) {
        if (sizes.size() < 2) return 0;

        int minSize = sizes.get(0);
        int maxSize = sizes.get(sizes.size() - 1);
        double minTime = sizeData.get(minSize);
        double maxTime = sizeData.get(maxSize);

        if (minTime == 0) return 0;

        double sizeRatio = (double) maxSize / minSize;
        double timeRatio = maxTime / minTime;

        return Math.pow(timeRatio, 1 / Math.log10(sizeRatio));
    }

    // Public method to generate quick report
    public static void generateQuickReport(List<BenchmarkResult> results) {
        try {
            String reportDir = generateComprehensiveReport(results, "reports");
            System.out.println("📊 Comprehensive report generated in: " + reportDir);
            System.out.println("📄 Files include:");
            System.out.println("   - executive_summary.txt (Key findings)");
            System.out.println("   - detailed_results.csv (Raw data)");
            System.out.println("   - algorithm_comparison.txt (Detailed analysis)");
            System.out.println("   - performance_analysis.txt (Recommendations)");
            System.out.println("   - benchmark_report.html (Web-friendly report)");
            System.out.println("   - algorithm_comparison.png (Visual chart)");
            System.out.println("   - DTO reports with enhanced metrics and efficiency scores");
        } catch (IOException e) {
            System.err.println("❌ Error generating report: " + e.getMessage());
        }
    }
}