package org.example.sortingbenchmark.web;

import java.time.LocalDateTime;

public class ResultDTO {
    private Long id;
    private String algorithm;
    private String dataType;
    private int arraySize;
    private double timeMillis;
    private double memoryKB;
    private int iterations;
    private double mean;
    private double standardDeviation;
    private double confidenceInterval;
    private LocalDateTime timestamp;
    private double timeMemoryRatio;
    private String performanceCategory;
    private boolean sortedCorrectly;
    private double growthRate;
    private String timeComplexity;
    private String spaceComplexity;
    private double efficiencyScore;
    private String variabilityDescription;

    // Constructors
    public ResultDTO() {}

    public ResultDTO(Long id, String algorithm, String dataType, int arraySize,
                     double timeMillis, double memoryKB, int iterations,
                     double mean, double standardDeviation, double confidenceInterval,
                     LocalDateTime timestamp, double timeMemoryRatio,
                     String performanceCategory, boolean sortedCorrectly,
                     double growthRate, String timeComplexity, String spaceComplexity,
                     double efficiencyScore, String variabilityDescription) {
        this.id = id;
        this.algorithm = algorithm;
        this.dataType = dataType;
        this.arraySize = arraySize;
        this.timeMillis = timeMillis;
        this.memoryKB = memoryKB;
        this.iterations = iterations;
        this.mean = mean;
        this.standardDeviation = standardDeviation;
        this.confidenceInterval = confidenceInterval;
        this.timestamp = timestamp;
        this.timeMemoryRatio = timeMemoryRatio;
        this.performanceCategory = performanceCategory;
        this.sortedCorrectly = sortedCorrectly;
        this.growthRate = growthRate;
        this.timeComplexity = timeComplexity;
        this.spaceComplexity = spaceComplexity;
        this.efficiencyScore = efficiencyScore;
        this.variabilityDescription = variabilityDescription;
    }

    // Static factory method to convert from BenchmarkResult
    public static ResultDTO fromBenchmarkResult(org.example.sortingbenchmark.model.BenchmarkResult result) {
        ResultDTO dto = new ResultDTO();
        dto.setId(result.getId());
        dto.setAlgorithm(result.getAlgorithm());
        dto.setDataType(result.getDataType());
        dto.setArraySize(result.getArraySize());
        dto.setTimeMillis(result.getTimeMillis());
        dto.setMemoryKB(result.getMemoryKB());
        dto.setIterations(result.getIterations());
        dto.setMean(result.getMean());
        dto.setStandardDeviation(result.getStandardDeviation());
        dto.setConfidenceInterval(result.getConfidenceInterval());
        dto.setTimestamp(result.getTimestamp());
        dto.setTimeMemoryRatio(result.getTimeMemoryRatio());
        dto.setPerformanceCategory(result.getPerformanceCategory());
        dto.setSortedCorrectly(result.isSortedCorrectly());
        dto.setGrowthRate(result.getGrowthRate());

        // Set theoretical complexities based on algorithm name
        dto.setTimeComplexity(getTimeComplexityForAlgorithm(result.getAlgorithm()));
        dto.setSpaceComplexity(getSpaceComplexityForAlgorithm(result.getAlgorithm()));

        // Calculate efficiency score (0-100, higher is better)
        dto.setEfficiencyScore(calculateEfficiencyScore(result));
        dto.setVariabilityDescription(getVariabilityDescription(result.getStandardDeviation(), result.getMean()));

        return dto;
    }

    private static String getTimeComplexityForAlgorithm(String algorithm) {
        return switch (algorithm) {
            case "Bubble Sort", "Selection Sort", "Insertion Sort" -> "O(n²)";
            case "Merge Sort", "Heap Sort", "Tim Sort", "Quick Sort" -> "O(n log n)";
            default -> "Unknown";
        };
    }

    private static String getSpaceComplexityForAlgorithm(String algorithm) {
        return switch (algorithm) {
            case "Bubble Sort", "Selection Sort", "Insertion Sort", "Heap Sort" -> "O(1)";
            case "Quick Sort" -> "O(log n)";
            case "Merge Sort", "Tim Sort" -> "O(n)";
            default -> "Unknown";
        };
    }

    private static double calculateEfficiencyScore(org.example.sortingbenchmark.model.BenchmarkResult result) {
        // Score based on time and memory efficiency
        double timeScore = Math.max(0, 100 - (result.getTimeMillis() / 100)); // Lower time = higher score
        double memoryScore = Math.max(0, 100 - (result.getMemoryKB() / 1024)); // Lower memory = higher score
        double consistencyScore = Math.max(0, 100 - (result.getStandardDeviation() / result.getMean() * 100)); // Lower variability = higher score

        return (timeScore * 0.5 + memoryScore * 0.3 + consistencyScore * 0.2);
    }

    private static String getVariabilityDescription(double stdDev, double mean) {
        if (mean == 0) return "N/A";
        double coefficientOfVariation = (stdDev / mean) * 100;
        if (coefficientOfVariation < 5) return "Very Consistent";
        else if (coefficientOfVariation < 15) return "Consistent";
        else if (coefficientOfVariation < 30) return "Moderately Variable";
        else return "Highly Variable";
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getAlgorithm() { return algorithm; }
    public void setAlgorithm(String algorithm) { this.algorithm = algorithm; }

    public String getDataType() { return dataType; }
    public void setDataType(String dataType) { this.dataType = dataType; }

    public int getArraySize() { return arraySize; }
    public void setArraySize(int arraySize) { this.arraySize = arraySize; }

    public double getTimeMillis() { return timeMillis; }
    public void setTimeMillis(double timeMillis) { this.timeMillis = timeMillis; }

    public double getMemoryKB() { return memoryKB; }
    public void setMemoryKB(double memoryKB) { this.memoryKB = memoryKB; }

    public int getIterations() { return iterations; }
    public void setIterations(int iterations) { this.iterations = iterations; }

    public double getMean() { return mean; }
    public void setMean(double mean) { this.mean = mean; }

    public double getStandardDeviation() { return standardDeviation; }
    public void setStandardDeviation(double standardDeviation) { this.standardDeviation = standardDeviation; }

    public double getConfidenceInterval() { return confidenceInterval; }
    public void setConfidenceInterval(double confidenceInterval) { this.confidenceInterval = confidenceInterval; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public double getTimeMemoryRatio() { return timeMemoryRatio; }
    public void setTimeMemoryRatio(double timeMemoryRatio) { this.timeMemoryRatio = timeMemoryRatio; }

    public String getPerformanceCategory() { return performanceCategory; }
    public void setPerformanceCategory(String performanceCategory) { this.performanceCategory = performanceCategory; }

    public boolean isSortedCorrectly() { return sortedCorrectly; }
    public void setSortedCorrectly(boolean sortedCorrectly) { this.sortedCorrectly = sortedCorrectly; }

    public double getGrowthRate() { return growthRate; }
    public void setGrowthRate(double growthRate) { this.growthRate = growthRate; }

    public String getTimeComplexity() { return timeComplexity; }
    public void setTimeComplexity(String timeComplexity) { this.timeComplexity = timeComplexity; }

    public String getSpaceComplexity() { return spaceComplexity; }
    public void setSpaceComplexity(String spaceComplexity) { this.spaceComplexity = spaceComplexity; }

    public double getEfficiencyScore() { return efficiencyScore; }
    public void setEfficiencyScore(double efficiencyScore) { this.efficiencyScore = efficiencyScore; }

    public String getVariabilityDescription() { return variabilityDescription; }
    public void setVariabilityDescription(String variabilityDescription) { this.variabilityDescription = variabilityDescription; }

    // Utility methods for frontend display
    public String getFormattedTime() {
        if (timeMillis < 1) return String.format("%.2f μs", timeMillis * 1000);
        else if (timeMillis < 1000) return String.format("%.2f ms", timeMillis);
        else return String.format("%.2f s", timeMillis / 1000);
    }

    public String getFormattedMemory() {
        if (memoryKB < 1024) return String.format("%.2f KB", memoryKB);
        else return String.format("%.2f MB", memoryKB / 1024);
    }

    public String getEfficiencyRating() {
        if (efficiencyScore >= 90) return "Excellent";
        else if (efficiencyScore >= 75) return "Good";
        else if (efficiencyScore >= 60) return "Average";
        else return "Poor";
    }

    public String getPerformanceColor() {
        return switch (performanceCategory) {
            case "EXCELLENT" -> "#10B981"; // Green
            case "GOOD" -> "#3B82F6"; // Blue
            case "AVERAGE" -> "#F59E0B"; // Yellow
            case "SLOW" -> "#EF4444"; // Red
            default -> "#6B7280"; // Gray
        };
    }

    @Override
    public String toString() {
        return String.format("ResultDTO{algorithm='%s', dataType='%s', size=%d, time=%s, memory=%s, efficiency=%.1f}",
                algorithm, dataType, arraySize, getFormattedTime(), getFormattedMemory(), efficiencyScore);
    }
}