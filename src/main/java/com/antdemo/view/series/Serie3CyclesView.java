package com.antdemo.view.series;

import com.antdemo.controller.SeriesController;
import com.antdemo.model.types.BenchmarkResult;
import javafx.geometry.Insets;
import javafx.scene.chart.*;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Serie3CyclesView : Analyse de la convergence selon le nombre de cycles
 */
public class Serie3CyclesView extends VBox {

    private final SeriesController controller;
    private LineChart<Number, Number> convergenceChart;
    private BarChart<String, Number> runtimeChart;
    private Label lblKPI;

    public Serie3CyclesView(SeriesController controller) {
        this.controller = controller;

        setPadding(new Insets(10));
        setSpacing(10);

        // En-tête
        Label header = new Label("🔄 Série 3 : Variation du Nombre de Cycles");
        header.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #00d4ff;");

        Label subtitle = new Label("⚠️ Approche scientifique : un seul paramètre varie (cycles), les autres restent constants");
        subtitle.setStyle("-fx-font-size: 12px; -fx-text-fill: #ffa500;");

        // KPI
        lblKPI = new Label("Aucune donnée disponible");
        lblKPI.setStyle("-fx-font-size: 12px; -fx-text-fill: #ffffff; -fx-padding: 5;");

        // LineChart pour convergence
        NumberAxis xAxis1 = new NumberAxis();
        xAxis1.setLabel("Nombre de cycles");
        NumberAxis yAxis1 = new NumberAxis();
        yAxis1.setLabel("Meilleure longueur × 100 (échelle amplifiée)");

        convergenceChart = new LineChart<>(xAxis1, yAxis1);
        convergenceChart.setTitle("Convergence : Qualité vs Cycles (×100)");
        convergenceChart.setCreateSymbols(true);
        convergenceChart.setPrefHeight(250);

        // BarChart pour temps
        CategoryAxis xAxis2 = new CategoryAxis();
        xAxis2.setLabel("Nombre de cycles");
        NumberAxis yAxis2 = new NumberAxis();
        yAxis2.setLabel("Temps d'exécution (secondes)");

        runtimeChart = new BarChart<>(xAxis2, yAxis2);
        runtimeChart.setTitle("Performance : Temps vs Cycles");
        runtimeChart.setPrefHeight(450);
        runtimeChart.setMaxWidth(600);

        getChildren().addAll(header, subtitle, lblKPI, convergenceChart, runtimeChart);
    }

    public void refresh() {
        List<BenchmarkResult> data = controller.getDataSerie3();

        if (data.isEmpty()) {
            lblKPI.setText("⚠️ Aucune donnée disponible. Lancez les benchmarks depuis l'onglet principal.");
            convergenceChart.getData().clear();
            runtimeChart.getData().clear();
            return;
        }

        // Calculer KPI
        double bestQuality = data.stream().mapToDouble(BenchmarkResult::bestLenGlobal).min().orElse(0);
        double improvementAfter100 = 0;

        // Chercher amélioration après 100 cycles
        BenchmarkResult result100 = data.stream().filter(r -> r.cycles() >= 100).findFirst().orElse(null);
        if (result100 != null && !data.isEmpty()) {
            double initialQuality = data.get(0).bestLenGlobal();
            improvementAfter100 = (initialQuality - result100.bestLenGlobal()) / initialQuality * 100;
        }

        lblKPI.setText(String.format(
                "📊 Tests: %d | 🏆 Meilleure qualité: %.2f | 📈 Amélioration après 100 cycles: %.2f%%",
                data.size(), bestQuality, improvementAfter100
        ));

        // Remplir convergence chart (×100 pour verticalité)
        XYChart.Series<Number, Number> qualitySeries = new XYChart.Series<>();
        qualitySeries.setName("Qualité ×100");

        for (BenchmarkResult r : data) {
            qualitySeries.getData().add(new XYChart.Data<>(r.cycles(), r.bestLenGlobal() * 100));
        }

        convergenceChart.getData().clear();
        convergenceChart.getData().add(qualitySeries);

        // Remplir runtime chart
        XYChart.Series<String, Number> runtimeSeries = new XYChart.Series<>();
        runtimeSeries.setName("Temps");

        for (BenchmarkResult r : data) {
            runtimeSeries.getData().add(new XYChart.Data<>("" + r.cycles(), r.runtimeSec()));
        }

        runtimeChart.getData().clear();
        runtimeChart.getData().add(runtimeSeries);
    }
}

