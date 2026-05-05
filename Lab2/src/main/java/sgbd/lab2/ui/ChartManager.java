package sgbd.lab2.ui;

import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;

public class ChartManager {
    private final BarChart<String, Number> barChart;
    private final XYChart.Series<String, Number> avgSeries;

    public ChartManager() {
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        xAxis.setLabel("Strategy");
        yAxis.setLabel("Average Time (ms)");
        yAxis.setAutoRanging(true);
        yAxis.setLowerBound(0);
        yAxis.setTickLabelGap(10);
        barChart = new BarChart<>(xAxis, yAxis);
        barChart.setTitle("Batch Insert Performance - Average of 3 Runs");
        barChart.setAnimated(false);
        barChart.setLegendVisible(false);
        barChart.setCategoryGap(30);
        barChart.setBarGap(12);
        avgSeries = new XYChart.Series<>();
        barChart.getData().add(avgSeries);
    }

    public void clear() {
        avgSeries.getData().clear();
    }

    public void setAverages(long avgAuto, long avgBatch, long avgSingle) {
        avgSeries.getData().setAll(
                new XYChart.Data<>("Auto-commit", avgAuto),
                new XYChart.Data<>("Batch commit", avgBatch),
                new XYChart.Data<>("Single tx batch", avgSingle)
        );
    }

    public BarChart<String, Number> getChart() {
        return barChart;
    }
}