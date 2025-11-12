package com.antdemo.view.series;

import com.antdemo.controller.SeriesController;
import com.antdemo.model.types.BenchmarkResult;
import javafx.geometry.Insets;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.util.List;

/**
 * Serie9ExtremesView : Analyse des configurations les plus coûteuses
 */
public class Serie9ExtremesView extends VBox {

    private final SeriesController controller;
    private BarChart<Number, String> extremesChart;
    private Label lblKPI;

    public Serie9ExtremesView(SeriesController controller) {
        this.controller = controller;

        setPadding(new Insets(10));
        setSpacing(10);

        // En-tête
        Label header = new Label("🔥 Série 9 : Configurations Extrêmes");
        header.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #00d4ff;");

        Label subtitle = new Label("⚠️ Top 10 des configurations les plus coûteuses en temps");
        subtitle.setStyle("-fx-font-size: 12px; -fx-text-fill: #ffa500;");

        Label explanation = new Label("📚 Code couleur : 🟢 <500s | 🟡 500-1000s | 🔴 >1000s");
        explanation.setStyle("-fx-font-size: 11px; -fx-text-fill: #aaaaaa; -fx-font-style: italic;");

        // KPI
        lblKPI = new Label("Aucune donnée disponible");
        lblKPI.setStyle("-fx-font-size: 12px; -fx-text-fill: #ffffff; -fx-padding: 5;");

        // BarChart horizontal
        NumberAxis xAxis = new NumberAxis();
        xAxis.setLabel("Temps d'exécution (secondes)");
        CategoryAxis yAxis = new CategoryAxis();
        yAxis.setLabel("Configuration");

        extremesChart = new BarChart<>(xAxis, yAxis);
        extremesChart.setTitle("Top 10 Configurations les Plus Coûteuses");
        extremesChart.setPrefHeight(550);
        extremesChart.setMaxWidth(650);
        extremesChart.setLegendVisible(false);

        getChildren().addAll(header, subtitle, explanation, lblKPI, extremesChart);
    }

    public void refresh() {
        List<BenchmarkResult> data = controller.getDataSerie9();

        if (data.isEmpty()) {
            lblKPI.setText("⚠️ Aucune donnée disponible. Lancez les benchmarks depuis l'onglet principal.");
            extremesChart.getData().clear();
            return;
        }

        // Calculer KPI
        double totalTime = data.stream().mapToDouble(BenchmarkResult::runtimeSec).sum();
        long countRed = data.stream().filter(r -> r.runtimeSec() > 1000).count();
        long countOrange = data.stream().filter(r -> r.runtimeSec() > 500 && r.runtimeSec() <= 1000).count();
        long countYellow = data.stream().filter(r -> r.runtimeSec() <= 500).count();

        lblKPI.setText(String.format(
                "📊 Top 10 | ⏱️ Temps total: %.2fs | 🔴 >1000s: %d | 🟡 500-1000s: %d | 🟢 <500s: %d",
                totalTime, countRed, countOrange, countYellow
        ));

        // Créer série
        XYChart.Series<Number, String> series = new XYChart.Series<>();
        series.setName("Temps");

        for (int i = 0; i < data.size(); i++) {
            BenchmarkResult r = data.get(i);
            String label = String.format("#%d: n=%d,m=%d,c=%d",
                    i + 1, r.n(), r.m(), r.cycles());
            series.getData().add(new XYChart.Data<>(r.runtimeSec(), label));
        }

        extremesChart.getData().clear();
        extremesChart.getData().add(series);

        // TODO: Appliquer code couleur aux barres selon seuils
        // Nécessite customisation CSS ou accès aux nodes après layout
    }
}

