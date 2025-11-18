package org.example.sortingbenchmark.visualization;

import org.knowm.xchart.*;
import org.knowm.xchart.style.Styler;
import org.knowm.xchart.style.markers.SeriesMarkers;

import java.awt.*;
import java.io.IOException;
import java.util.List;
import java.util.*;

public class ChartGenerator {

    public static void generatePerformanceCharts(Map<String, Map<Integer, Double>> algorithmData,
                                                 String dataType, String outputPath) throws IOException {
        // Time vs Input Size chart
        XYChart sizeChart = createSizeChart(algorithmData, dataType);
        BitmapEncoder.saveBitmap(sizeChart, outputPath + "/" + dataType + "_performance",
                BitmapEncoder.BitmapFormat.PNG);

        // Memory Usage chart
        XYChart memoryChart = createMemoryChart(algorithmData, dataType);
        BitmapEncoder.saveBitmap(memoryChart, outputPath + "/" + dataType + "_memory",
                BitmapEncoder.BitmapFormat.PNG);

        // Comparative bar chart
        CategoryChart barChart = createComparativeChart(algorithmData, dataType);
        BitmapEncoder.saveBitmap(barChart, outputPath + "/" + dataType + "_comparison",
                BitmapEncoder.BitmapFormat.PNG);
    }

    private static XYChart createSizeChart(Map<String, Map<Integer, Double>> algorithmData, String dataType) {
        XYChart chart = new XYChartBuilder()
                .width(1200)
                .height(800)
                .title("Sorting Performance - " + dataType + " Data")
                .xAxisTitle("Input Size (n)")
                .yAxisTitle("Time (Nanoseconds)")
                .theme(Styler.ChartTheme.Matlab)
                .build();

        chart.getStyler().setLegendPosition(Styler.LegendPosition.InsideNE);
        chart.getStyler().setDefaultSeriesRenderStyle(XYSeries.XYSeriesRenderStyle.Line);
        chart.getStyler().setYAxisLogarithmic(true);
        chart.getStyler().setXAxisLogarithmic(true);
        chart.getStyler().setMarkerSize(8);

        Color[] colors = {Color.BLUE, Color.RED, Color.GREEN, Color.ORANGE,
                Color.MAGENTA, Color.CYAN, Color.PINK};
        int colorIndex = 0;

        for (Map.Entry<String, Map<Integer, Double>> entry : algorithmData.entrySet()) {
            String algorithm = entry.getKey();
            Map<Integer, Double> data = entry.getValue();

            List<Integer> xData = new ArrayList<>(data.keySet());
            List<Double> yData = new ArrayList<>(data.values());

            Collections.sort(xData);
            yData = xData.stream().map(data::get).collect(ArrayList::new, ArrayList::add, ArrayList::addAll);

            XYSeries series = chart.addSeries(algorithm, xData, yData);
            series.setMarker(SeriesMarkers.CIRCLE);
            series.setLineColor(colors[colorIndex % colors.length]);
            series.setMarkerColor(colors[colorIndex % colors.length]);
            colorIndex++;
        }

        return chart;
    }

    private static XYChart createMemoryChart(Map<String, Map<Integer, Double>> algorithmData, String dataType) {
        XYChart chart = new XYChartBuilder()
                .width(1200)
                .height(800)
                .title("Memory Usage - " + dataType + " Data")
                .xAxisTitle("Input Size (n)")
                .yAxisTitle("Memory (Bytes)")
                .theme(Styler.ChartTheme.Matlab)
                .build();

        chart.getStyler().setLegendPosition(Styler.LegendPosition.InsideNE);
        chart.getStyler().setYAxisLogarithmic(true);

        // Similar implementation as createSizeChart but for memory data
        // ... (implementation details)

        return chart;
    }

    private static CategoryChart createComparativeChart(Map<String, Map<Integer, Double>> algorithmData, String dataType) {
        CategoryChart chart = new CategoryChartBuilder()
                .width(1200)
                .height(800)
                .title("Algorithm Comparison - " + dataType + " Data (n=10,000)")
                .xAxisTitle("Algorithms")
                .yAxisTitle("Time (Nanoseconds)")
                .theme(Styler.ChartTheme.Matlab)
                .build();

        chart.getStyler().setLegendPosition(Styler.LegendPosition.InsideNE);
     //   chart.getStyler().setLabelsRotation(true);

        // Extract data for n=10,000 for comparison
        Map<String, Double> comparisonData = new HashMap<>();
        for (Map.Entry<String, Map<Integer, Double>> entry : algorithmData.entrySet()) {
            Double time = entry.getValue().get(10000);
            if (time != null) {
                comparisonData.put(entry.getKey(), time);
            }
        }

        List<String> algorithms = new ArrayList<>(comparisonData.keySet());
        List<Double> times = algorithms.stream().map(comparisonData::get).toList();

        chart.addSeries("Execution Time", algorithms, times);

        return chart;
    }
}