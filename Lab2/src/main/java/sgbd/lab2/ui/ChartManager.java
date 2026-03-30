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
        barChart = new BarChart<>(xAxis, yAxis);
        barChart.setTitle("Batch Insert Performance (Average of 3 Runs)");
        barChart.setAnimated(false);
        avgSeries = new XYChart.Series<>();
        avgSeries.setName("Average Time");
        barChart.getData().add(avgSeries);
    }

    public void clear() {
        avgSeries.getData().clear();
    }

    public void setAverages(long avgAuto, long avgBatch, long avgSingle) {
        avgSeries.getData().clear();
        avgSeries.getData().add(new XYChart.Data<>("Auto-commit", avgAuto));
        avgSeries.getData().add(new XYChart.Data<>("Batch commit", avgBatch));
        avgSeries.getData().add(new XYChart.Data<>("Single Tx Batch", avgSingle));
    }

    public BarChart<String, Number> getChart() {
        return barChart;
    }
}