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
 * Serie7RatioView : Analyse du ratio m/n (fourmis par ville)
 */
public class Serie7RatioView extends VBox {

    private final SeriesController controller;
    private LineChart<Number, Number> qualityChart;
    private LineChart<Number, Number> runtimeChart;
    private Label lblKPI;

    public Serie7RatioView(SeriesController controller) {
        this.controller = controller;

        setPadding(new Insets(10));
        setSpacing(10);

        // En-tête
        Label header = new Label("⚖️ Série 7 : Ratio Fourmis/Villes (m/n)");
        header.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #00d4ff;");

        Label subtitle = new Label("⚠️ Approche scientifique : un seul paramètre varie (ratio m/n), les autres restent constants");
        subtitle.setStyle("-fx-font-size: 12px; -fx-text-fill: #ffa500;");

        Label explanation = new Label("📚 ratio < 1 = sous-population | ratio ≈ 1 = équilibre | ratio > 2 = sur-population");
        explanation.setStyle("-fx-font-size: 11px; -fx-text-fill: #aaaaaa; -fx-font-style: italic;");

        // KPI
        lblKPI = new Label("Aucune donnée disponible");
        lblKPI.setStyle("-fx-font-size: 12px; -fx-text-fill: #ffffff; -fx-padding: 5;");

        // LineChart pour qualité
        NumberAxis xAxis1 = new NumberAxis();
        xAxis1.setLabel("Ratio m/n");
        NumberAxis yAxis1 = new NumberAxis();
        yAxis1.setLabel("Meilleure longueur × 100 (échelle amplifiée)");

        qualityChart = new LineChart<>(xAxis1, yAxis1);
        qualityChart.setTitle("Qualité vs Ratio (×100, m/n = 1.0 standard)");
        qualityChart.setCreateSymbols(true);
        qualityChart.setPrefHeight(250);

        // LineChart pour temps
        NumberAxis xAxis2 = new NumberAxis();
        xAxis2.setLabel("Ratio m/n");
        NumberAxis yAxis2 = new NumberAxis();
        yAxis2.setLabel("Temps d'exécution (secondes)");

        runtimeChart = new LineChart<>(xAxis2, yAxis2);
        runtimeChart.setTitle("Performance vs Ratio");
        runtimeChart.setCreateSymbols(true);
        runtimeChart.setPrefHeight(450);
        runtimeChart.setMaxWidth(600);

        getChildren().addAll(header, subtitle, explanation, lblKPI, qualityChart, runtimeChart);
    }

    public void refresh() {
        List<BenchmarkResult> data = controller.getDataSerie7();

        if (data.isEmpty()) {
            lblKPI.setText("⚠️ Aucune donnée disponible. Lancez les benchmarks depuis l'onglet principal.");
            qualityChart.getData().clear();
            runtimeChart.getData().clear();
            return;
        }

        // Calculer KPI
        BenchmarkResult bestConfig = data.stream()
                .min((r1, r2) -> Double.compare(r1.bestLenGlobal(), r2.bestLenGlobal()))
                .orElse(null);

        String category = "";
        if (bestConfig != null && bestConfig.n() > 0) {
            double optimalRatio = (double) bestConfig.m() / bestConfig.n();
            if (optimalRatio < 1.0) {
                category = " | 📉 Catégorie: Sous-population";
            } else if (optimalRatio <= 2.0) {
                category = " | ⚖️ Catégorie: Équilibre";
            } else {
                category = " | 📈 Catégorie: Sur-population";
            }

            lblKPI.setText(String.format(
                    "📊 Tests: %d | 🏆 Meilleur ratio: %.2f (qualité: %.2f)%s",
                    data.size(), optimalRatio, bestConfig.bestLenGlobal(), category
            ));
        } else {
            lblKPI.setText("📊 Tests: " + data.size());
        }

        // Remplir quality chart (×100 pour verticalité)
        XYChart.Series<Number, Number> qualitySeries = new XYChart.Series<>();
        qualitySeries.setName("Qualité ×100");

        for (BenchmarkResult r : data) {
            if (r.n() > 0) {
                double ratio = (double) r.m() / r.n();
                qualitySeries.getData().add(new XYChart.Data<>(ratio, r.bestLenGlobal() * 100));
            }
        }

        qualityChart.getData().clear();
        qualityChart.getData().add(qualitySeries);

        // Remplir runtime chart
        XYChart.Series<Number, Number> runtimeSeries = new XYChart.Series<>();
        runtimeSeries.setName("Temps");

        for (BenchmarkResult r : data) {
            if (r.n() > 0) {
                double ratio = (double) r.m() / r.n();
                runtimeSeries.getData().add(new XYChart.Data<>(ratio, r.runtimeSec()));
            }
        }

        runtimeChart.getData().clear();
        runtimeChart.getData().add(runtimeSeries);

        // TODO: Ajouter ligne verticale à ratio=1.0
    }
}

