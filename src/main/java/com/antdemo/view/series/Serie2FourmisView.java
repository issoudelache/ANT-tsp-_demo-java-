package com.antdemo.view.series;

import com.antdemo.controller.SeriesController;
import com.antdemo.model.types.BenchmarkResult;
import javafx.geometry.Insets;
import javafx.scene.chart.*;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Serie2FourmisView : Analyse de la variation du nombre de fourmis
 */
public class Serie2FourmisView extends VBox {

    private final SeriesController controller;
    private BarChart<String, Number> runtimeChart;
    private LineChart<Number, Number> qualityChart;
    private Label lblKPI;

    public Serie2FourmisView(SeriesController controller) {
        this.controller = controller;

        setPadding(new Insets(10));
        setSpacing(10);

        // En-tête
        Label header = new Label("🐜 Série 2 : Variation du Nombre de Fourmis");
        header.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #00d4ff;");

        Label subtitle = new Label("⚠️ Approche scientifique : un seul paramètre varie (m), les autres restent constants");
        subtitle.setStyle("-fx-font-size: 12px; -fx-text-fill: #ffa500;");

        // KPI
        lblKPI = new Label("Aucune donnée disponible");
        lblKPI.setStyle("-fx-font-size: 12px; -fx-text-fill: #ffffff; -fx-padding: 5;");

        // BarChart pour temps
        CategoryAxis xAxis1 = new CategoryAxis();
        xAxis1.setLabel("Nombre de fourmis (m)");
        NumberAxis yAxis1 = new NumberAxis();
        yAxis1.setLabel("Temps d'exécution (secondes)");

        runtimeChart = new BarChart<>(xAxis1, yAxis1);
        runtimeChart.setTitle("Performance : Temps vs Nombre de Fourmis");
        runtimeChart.setPrefHeight(450);
        runtimeChart.setMaxWidth(600);

        // LineChart pour qualité
        NumberAxis xAxis2 = new NumberAxis();
        xAxis2.setLabel("Nombre de fourmis (m)");
        NumberAxis yAxis2 = new NumberAxis();
        yAxis2.setLabel("Meilleure longueur × 100 (échelle amplifiée)");

        qualityChart = new LineChart<>(xAxis2, yAxis2);
        qualityChart.setTitle("Qualité : Rendements Décroissants (×100)");
        qualityChart.setCreateSymbols(true);
        qualityChart.setPrefHeight(450);
        qualityChart.setMaxWidth(600);

        getChildren().addAll(header, subtitle, lblKPI, runtimeChart, qualityChart);
    }

    public void refresh() {
        List<BenchmarkResult> data = controller.getDataSerie2();

        if (data.isEmpty()) {
            lblKPI.setText("⚠️ Aucune donnée disponible. Lancez les benchmarks depuis l'onglet principal.");
            runtimeChart.getData().clear();
            qualityChart.getData().clear();
            return;
        }

        // Calculer KPI
        double avgTime = data.stream().mapToDouble(BenchmarkResult::runtimeSec).average().orElse(0);
        double bestQuality = data.stream().mapToDouble(BenchmarkResult::bestLenGlobal).min().orElse(0);

        // Détecter point d'inflexion (rendement < 1%)
        int inflectionPoint = -1;
        for (int i = 1; i < data.size(); i++) {
            double prevQuality = data.get(i - 1).bestLenGlobal();
            double currQuality = data.get(i).bestLenGlobal();
            double improvement = (prevQuality - currQuality) / prevQuality * 100;
            if (Math.abs(improvement) < 1.0) {
                inflectionPoint = data.get(i).m();
                break;
            }
        }

        String inflectionMsg = inflectionPoint > 0 ?
                String.format(" | 📉 Point d'inflexion: m=%d", inflectionPoint) : "";

        lblKPI.setText(String.format(
                "📊 Tests: %d | ⏱️ Temps moyen: %.2fs | 🏆 Meilleure qualité: %.2f%s",
                data.size(), avgTime, bestQuality, inflectionMsg
        ));

        // Remplir BarChart (grouper par mode si disponible)
        XYChart.Series<String, Number> sequentialSeries = new XYChart.Series<>();
        sequentialSeries.setName("Séquentiel");
        XYChart.Series<String, Number> parallelSeries = new XYChart.Series<>();
        parallelSeries.setName("Parallèle");

        for (BenchmarkResult r : data) {
            String label = "m=" + r.m();
            if ("sequential".equals(r.mode())) {
                sequentialSeries.getData().add(new XYChart.Data<>(label, r.runtimeSec()));
            } else if ("parallel".equals(r.mode())) {
                parallelSeries.getData().add(new XYChart.Data<>(label, r.runtimeSec()));
            } else {
                sequentialSeries.getData().add(new XYChart.Data<>(label, r.runtimeSec()));
            }
        }

        runtimeChart.getData().clear();
        if (!sequentialSeries.getData().isEmpty()) {
            runtimeChart.getData().add(sequentialSeries);
        }
        if (!parallelSeries.getData().isEmpty()) {
            runtimeChart.getData().add(parallelSeries);
        }

        // Remplir LineChart qualité (×100 pour verticalité)
        XYChart.Series<Number, Number> qualitySeries = new XYChart.Series<>();
        qualitySeries.setName("Qualité ×100");

        for (BenchmarkResult r : data) {
            qualitySeries.getData().add(new XYChart.Data<>(r.m(), r.bestLenGlobal() * 100));
        }

        qualityChart.getData().clear();
        qualityChart.getData().add(qualitySeries);
    }
}

