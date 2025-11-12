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
 * Serie5BetaView : Analyse de l'impact du paramètre beta
 */
public class Serie5BetaView extends VBox {

    private final SeriesController controller;
    private LineChart<Number, Number> qualityChart;
    private Label lblKPI;

    public Serie5BetaView(SeriesController controller) {
        this.controller = controller;

        setPadding(new Insets(10));
        setSpacing(10);

        // En-tête
        Label header = new Label("β Série 5 : Variation de Beta (visibilité)");
        header.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #00d4ff;");

        Label subtitle = new Label("⚠️ Approche scientifique : un seul paramètre varie (β), les autres restent constants");
        subtitle.setStyle("-fx-font-size: 12px; -fx-text-fill: #ffa500;");

        // KPI
        lblKPI = new Label("Aucune donnée disponible");
        lblKPI.setStyle("-fx-font-size: 12px; -fx-text-fill: #ffffff; -fx-padding: 5;");

        // LineChart pour qualité
        NumberAxis xAxis = new NumberAxis();
        xAxis.setLabel("Beta (β)");
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Meilleure longueur × 100 (échelle amplifiée)");

        qualityChart = new LineChart<>(xAxis, yAxis);
        qualityChart.setTitle("Impact de Beta sur la Qualité (×100, β=5.0 standard)");
        qualityChart.setCreateSymbols(true);
        qualityChart.setPrefHeight(450);
        qualityChart.setMaxWidth(600);

        getChildren().addAll(header, subtitle, lblKPI, qualityChart);
    }

    public void refresh() {
        List<BenchmarkResult> data = controller.getDataSerie5();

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
            double optimalBeta = bestConfig.beta();
            if (optimalBeta < 3.0) {
                interpretation = " | 📉 Optimal: faible β (heuristique distance faible)";
            } else if (optimalBeta > 7.0) {
                interpretation = " | 📈 Optimal: fort β (heuristique distance forte)";
            } else {
                interpretation = " | ✅ Optimal: β équilibré";
            }
        }

        lblKPI.setText(String.format(
                "📊 Tests: %d | 🏆 Meilleur β: %.2f (qualité: %.2f)%s",
                data.size(),
                bestConfig != null ? bestConfig.beta() : 0,
                bestConfig != null ? bestConfig.bestLenGlobal() : 0,
                interpretation
        ));

        // Remplir chart (×100 pour verticalité)
        XYChart.Series<Number, Number> qualitySeries = new XYChart.Series<>();
        qualitySeries.setName("Qualité ×100");

        for (BenchmarkResult r : data) {
            qualitySeries.getData().add(new XYChart.Data<>(r.beta(), r.bestLenGlobal() * 100));
        }

        qualityChart.getData().clear();
        qualityChart.getData().add(qualitySeries);

        // TODO: Ajouter ligne verticale à β=5.0
    }
}

