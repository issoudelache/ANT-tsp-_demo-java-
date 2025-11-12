package com.antdemo.view.series;

import com.antdemo.controller.SeriesController;
import javafx.geometry.Insets;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.util.Map;

/**
 * Serie8ReproductibiliteView : Analyse de la reproductibilité (même config, seeds différentes)
 */
public class Serie8ReproductibiliteView extends VBox {

    private final SeriesController controller;
    private BarChart<String, Number> statsChart;
    private Label lblKPI;

    public Serie8ReproductibiliteView(SeriesController controller) {
        this.controller = controller;

        setPadding(new Insets(10));
        setSpacing(10);

        // En-tête
        Label header = new Label("🎲 Série 8 : Reproductibilité");
        header.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #00d4ff;");

        Label subtitle = new Label("⚠️ Même configuration, seeds différentes - Analyse de la stabilité");
        subtitle.setStyle("-fx-font-size: 12px; -fx-text-fill: #ffa500;");

        Label explanation = new Label("📚 BoxPlot simplifié : Min, Max, Moyenne, Écart-type par nombre de villes");
        explanation.setStyle("-fx-font-size: 11px; -fx-text-fill: #aaaaaa; -fx-font-style: italic;");

        // KPI
        lblKPI = new Label("Aucune donnée disponible");
        lblKPI.setStyle("-fx-font-size: 12px; -fx-text-fill: #ffffff; -fx-padding: 5;");

        // BarChart pour stats
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Nombre de villes (n)");
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Longueur du tour");

        statsChart = new BarChart<>(xAxis, yAxis);
        statsChart.setTitle("Stabilité : Min / Moyenne / Max par n");
        statsChart.setPrefHeight(450);
        statsChart.setMaxWidth(600);

        getChildren().addAll(header, subtitle, explanation, lblKPI, statsChart);
    }

    public void refresh() {
        Map<Integer, SeriesController.ReproStats> stats = controller.getReproStats();

        if (stats.isEmpty()) {
            lblKPI.setText("⚠️ Aucune donnée disponible. Lancez les benchmarks depuis l'onglet principal.");
            statsChart.getData().clear();
            return;
        }

        // Calculer KPI global
        double avgStdDev = stats.values().stream()
                .mapToDouble(s -> s.stdDev)
                .average()
                .orElse(0.0);

        String stabilityLabel = avgStdDev < 5.0 ? "✅ Stable" :
                                avgStdDev < 20.0 ? "⚠️ Modérée" :
                                "❌ Instable";

        lblKPI.setText(String.format(
                "📊 Configurations testées: %d | 📏 Écart-type moyen: %.2f | %s",
                stats.size(), avgStdDev, stabilityLabel
        ));

        // Créer séries pour min, mean, max, stdDev
        XYChart.Series<String, Number> minSeries = new XYChart.Series<>();
        minSeries.setName("Min");
        XYChart.Series<String, Number> meanSeries = new XYChart.Series<>();
        meanSeries.setName("Moyenne");
        XYChart.Series<String, Number> maxSeries = new XYChart.Series<>();
        maxSeries.setName("Max");

        stats.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> {
                    String label = "n=" + entry.getKey();
                    SeriesController.ReproStats s = entry.getValue();
                    minSeries.getData().add(new XYChart.Data<>(label, s.min));
                    meanSeries.getData().add(new XYChart.Data<>(label, s.mean));
                    maxSeries.getData().add(new XYChart.Data<>(label, s.max));
                });

        statsChart.getData().clear();
        statsChart.getData().addAll(minSeries, meanSeries, maxSeries);
    }
}

