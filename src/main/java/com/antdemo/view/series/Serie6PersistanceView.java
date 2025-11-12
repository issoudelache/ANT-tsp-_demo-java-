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
 * Serie6PersistanceView : Analyse de l'impact du paramètre p (persistance des phéromones)
 */
public class Serie6PersistanceView extends VBox {

    private final SeriesController controller;
    private LineChart<Number, Number> qualityChart;
    private Label lblKPI;

    public Serie6PersistanceView(SeriesController controller) {
        this.controller = controller;

        setPadding(new Insets(10));
        setSpacing(10);

        // En-tête
        Label header = new Label("💧 Série 6 : Variation de la Persistance (p)");
        header.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #00d4ff;");

        Label subtitle = new Label("⚠️ Approche scientifique : un seul paramètre varie (p), les autres restent constants");
        subtitle.setStyle("-fx-font-size: 12px; -fx-text-fill: #ffa500;");

        Label explanation = new Label("📚 p proche de 0 = oubli rapide | p proche de 1 = mémoire longue");
        explanation.setStyle("-fx-font-size: 11px; -fx-text-fill: #aaaaaa; -fx-font-style: italic;");

        // KPI
        lblKPI = new Label("Aucune donnée disponible");
        lblKPI.setStyle("-fx-font-size: 12px; -fx-text-fill: #ffffff; -fx-padding: 5;");

        // LineChart pour qualité
        NumberAxis xAxis = new NumberAxis();
        xAxis.setLabel("Persistance (p)");
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Meilleure longueur × 100 (échelle amplifiée)");

        qualityChart = new LineChart<>(xAxis, yAxis);
        qualityChart.setTitle("Impact de la Persistance sur la Qualité (×100, p=0.5 standard)");
        qualityChart.setCreateSymbols(true);
        qualityChart.setPrefHeight(450);
        qualityChart.setMaxWidth(600);

        getChildren().addAll(header, subtitle, explanation, lblKPI, qualityChart);
    }

    public void refresh() {
        List<BenchmarkResult> data = controller.getDataSerie6();

        if (data.isEmpty()) {
            lblKPI.setText("⚠️ Aucune donnée disponible. Lancez les benchmarks depuis l'onglet principal.");
            qualityChart.getData().clear();
            return;
        }

        // Calculer KPI
        BenchmarkResult bestConfig = data.stream()
                .min((r1, r2) -> Double.compare(r1.bestLenGlobal(), r2.bestLenGlobal()))
                .orElse(null);

        String interpretation = "";
        if (bestConfig != null) {
            double optimalP = bestConfig.p();
            if (optimalP < 0.4) {
                interpretation = " | 🔄 Optimal: faible p (oubli rapide, plus d'exploration)";
            } else if (optimalP > 0.7) {
                interpretation = " | 🧠 Optimal: fort p (mémoire longue, exploitation)";
            } else {
                interpretation = " | ⚖️ Optimal: p équilibré";
            }
        }

        lblKPI.setText(String.format(
                "📊 Tests: %d | 🏆 Meilleur p: %.2f (qualité: %.2f)%s",
                data.size(),
                bestConfig != null ? bestConfig.p() : 0,
                bestConfig != null ? bestConfig.bestLenGlobal() : 0,
                interpretation
        ));

        // Remplir chart (×100 pour verticalité)
        XYChart.Series<Number, Number> qualitySeries = new XYChart.Series<>();
        qualitySeries.setName("Qualité ×100");

        for (BenchmarkResult r : data) {
            qualitySeries.getData().add(new XYChart.Data<>(r.p(), r.bestLenGlobal() * 100));
        }

        qualityChart.getData().clear();
        qualityChart.getData().add(qualitySeries);

        // TODO: Ajouter ligne verticale à p=0.5
    }
}

