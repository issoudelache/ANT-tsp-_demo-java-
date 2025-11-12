package com.antdemo.view.series;

import com.antdemo.controller.SeriesController;
import com.antdemo.model.types.BenchmarkResult;
import javafx.geometry.Insets;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Serie1VillesView : Analyse de la variation du nombre de villes
 */
public class Serie1VillesView extends VBox {

    private final SeriesController controller;
    private LineChart<Number, Number> runtimeChart;
    private LineChart<Number, Number> qualityChart;
    private Label lblKPI;

    public Serie1VillesView(SeriesController controller) {
        this.controller = controller;

        setPadding(new Insets(10));
        setSpacing(10);

        // En-tête
        Label header = new Label("📊 Série 1 : Variation du Nombre de Villes");
        header.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #00d4ff;");

        Label subtitle = new Label("⚠️ Approche scientifique : un seul paramètre varie (n), les autres restent constants");
        subtitle.setStyle("-fx-font-size: 12px; -fx-text-fill: #ffa500;");

        // KPI
        lblKPI = new Label("Aucune donnée disponible");
        lblKPI.setStyle("-fx-font-size: 12px; -fx-text-fill: #ffffff; -fx-padding: 5;");

        // Graphique de scalabilité (temps vs n)
        NumberAxis xAxis1 = new NumberAxis();
        xAxis1.setLabel("Nombre de villes (n)");
        NumberAxis yAxis1 = new NumberAxis();
        yAxis1.setLabel("Temps d'exécution (secondes)");

        runtimeChart = new LineChart<>(xAxis1, yAxis1);
        runtimeChart.setTitle("Scalabilité : Temps vs Nombre de Villes");
        runtimeChart.setCreateSymbols(true);
        runtimeChart.setPrefHeight(450);
        runtimeChart.setMaxWidth(600);

        // Graphique de qualité
        NumberAxis xAxis2 = new NumberAxis();
        xAxis2.setLabel("Nombre de villes (n)");
        NumberAxis yAxis2 = new NumberAxis();
        yAxis2.setLabel("Meilleure longueur × 100 (échelle amplifiée)");

        qualityChart = new LineChart<>(xAxis2, yAxis2);
        qualityChart.setTitle("Qualité : Longueur du Tour vs Nombre de Villes (×100)");
        qualityChart.setCreateSymbols(true);
        qualityChart.setPrefHeight(450);
        qualityChart.setMaxWidth(600);

        getChildren().addAll(header, subtitle, lblKPI, runtimeChart, qualityChart);
    }

    public void refresh() {
        System.out.println("🔄 Serie1VillesView.refresh() appelée");
        List<BenchmarkResult> data = controller.getDataSerie1();
        System.out.println("  📊 Données récupérées: " + data.size() + " résultats");

        if (data.isEmpty()) {
            lblKPI.setText("⚠️ Aucune donnée disponible. Lancez les benchmarks depuis l'onglet principal.");
            runtimeChart.getData().clear();
            qualityChart.getData().clear();
            return;
        }

        // Calculer KPI
        double minTime = data.stream().mapToDouble(BenchmarkResult::runtimeSec).min().orElse(0);
        double maxTime = data.stream().mapToDouble(BenchmarkResult::runtimeSec).max().orElse(0);
        double ratio = maxTime > 0 ? maxTime / minTime : 0;
        double exponent = controller.calculateComplexityExponent(data);

        lblKPI.setText(String.format(
                "📈 Tests: %d | ⏱️ Temps min: %.2fs | max: %.2fs | Ratio: %.2f | 📐 Exposant O(n^%.2f)",
                data.size(), minTime, maxTime, ratio, exponent
        ));

        // Remplir graphique de scalabilité
        XYChart.Series<Number, Number> runtimeSeries = new XYChart.Series<>();
        runtimeSeries.setName("Temps d'exécution");

        for (BenchmarkResult r : data) {
            runtimeSeries.getData().add(new XYChart.Data<>(r.n(), r.runtimeSec()));
        }

        runtimeChart.getData().clear();
        runtimeChart.getData().add(runtimeSeries);
        System.out.println("  ✅ Graphique de temps mis à jour avec " + runtimeSeries.getData().size() + " points");

        // Remplir graphique de qualité (×100 pour plus de verticalité)
        XYChart.Series<Number, Number> qualitySeries = new XYChart.Series<>();
        qualitySeries.setName("Meilleure longueur ×100");

        for (BenchmarkResult r : data) {
            // Multiplier par 100 pour avoir une échelle plus verticale (750 au lieu de 7.5)
            qualitySeries.getData().add(new XYChart.Data<>(r.n(), r.bestLenGlobal() * 100));
        }

        qualityChart.getData().clear();
        qualityChart.getData().add(qualitySeries);
        System.out.println("  ✅ Graphique de qualité mis à jour avec " + qualitySeries.getData().size() + " points");
    }
}

