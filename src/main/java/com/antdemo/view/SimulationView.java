package com.antdemo.view;

import com.antdemo.controller.UiController;
import com.antdemo.model.AcoEngine;
import com.antdemo.model.types.CycleStats;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;

import java.util.List;

/**
 * SimulationView : onglet de simulation ACO.
 */
public class SimulationView {

    private final BorderPane root;
    private final UiController controller;

    // Contrôles
    private TextField tfN, tfM, tfCycles, tfAlpha, tfBeta, tfP, tfQ, tfSeed;
    private Button btnInit, btnOneCycle, btnRunCycles;
    private Label lblStatus;
    private ProgressBar progressBar;

    // Zone de rendu
    private Pane cityPane;
    private LineChart<Number, Number> convergenceChart;
    private XYChart.Series<Number, Number> bestSeries;
    private XYChart.Series<Number, Number> meanSeries;

    public SimulationView() {
        root = new BorderPane();
        controller = new UiController();

        // Panneau de paramètres (gauche)
        VBox paramPanel = createParamPanel();
        root.setLeft(paramPanel);

        // Zone centrale : rendu + chart
        VBox centerPanel = createCenterPanel();
        root.setCenter(centerPanel);

        // Barre de statut (bas)
        HBox statusBar = createStatusBar();
        root.setBottom(statusBar);
    }

    private VBox createParamPanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(10));
        panel.setPrefWidth(250);
        panel.setStyle("-fx-background-color: #f0f0f0;");

        Label title = new Label("Paramètres ACO");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        tfN = new TextField("30");
        tfM = new TextField("30");
        tfCycles = new TextField("20");
        tfAlpha = new TextField("1.0");
        tfBeta = new TextField("2.0");
        tfP = new TextField("0.5");
        tfQ = new TextField("100.0");
        tfSeed = new TextField("42");

        btnInit = new Button("Initialiser");
        btnInit.setMaxWidth(Double.MAX_VALUE);
        btnInit.setOnAction(e -> handleInit());

        btnOneCycle = new Button("1 Cycle");
        btnOneCycle.setMaxWidth(Double.MAX_VALUE);
        btnOneCycle.setDisable(true);
        btnOneCycle.setOnAction(e -> handleOneCycle());

        btnRunCycles = new Button("Exécuter N Cycles");
        btnRunCycles.setMaxWidth(Double.MAX_VALUE);
        btnRunCycles.setDisable(true);
        btnRunCycles.setOnAction(e -> handleRunCycles());

        panel.getChildren().addAll(
                title,
                new Label("Nombre de villes (n):"), tfN,
                new Label("Nombre de fourmis (m):"), tfM,
                new Label("Nombre de cycles:"), tfCycles,
                new Label("Alpha (phéromone):"), tfAlpha,
                new Label("Beta (visibilité):"), tfBeta,
                new Label("p (persistance):"), tfP,
                new Label("Q (dépôt):"), tfQ,
                new Label("Seed:"), tfSeed,
                new Separator(),
                btnInit,
                btnOneCycle,
                btnRunCycles
        );

        return panel;
    }

    private VBox createCenterPanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(10));

        // Zone de rendu des villes
        Label lblCities = new Label("Visualisation du tour");
        lblCities.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        cityPane = new Pane();
        cityPane.setPrefSize(800, 500);
        cityPane.setStyle("-fx-background-color: white; -fx-border-color: gray;");

        // Chart de convergence
        Label lblChart = new Label("Convergence");
        lblChart.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        NumberAxis xAxis = new NumberAxis();
        xAxis.setLabel("Cycle");
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Longueur du tour");

        convergenceChart = new LineChart<>(xAxis, yAxis);
        convergenceChart.setTitle("Évolution de la longueur du tour");
        convergenceChart.setPrefHeight(250);
        convergenceChart.setCreateSymbols(false);

        bestSeries = new XYChart.Series<>();
        bestSeries.setName("Meilleur global");

        meanSeries = new XYChart.Series<>();
        meanSeries.setName("Moyenne du cycle");

        convergenceChart.getData().addAll(bestSeries, meanSeries);

        panel.getChildren().addAll(lblCities, cityPane, lblChart, convergenceChart);

        return panel;
    }

    private HBox createStatusBar() {
        HBox bar = new HBox(10);
        bar.setPadding(new Insets(5));
        bar.setStyle("-fx-background-color: #e0e0e0;");

        lblStatus = new Label("Prêt");
        progressBar = new ProgressBar(0);
        progressBar.setPrefWidth(200);
        progressBar.setVisible(false);

        bar.getChildren().addAll(lblStatus, progressBar);

        return bar;
    }

    private void handleInit() {
        try {
            int n = Integer.parseInt(tfN.getText());
            int m = Integer.parseInt(tfM.getText());
            double alpha = Double.parseDouble(tfAlpha.getText());
            double beta = Double.parseDouble(tfBeta.getText());
            double p = Double.parseDouble(tfP.getText());
            double Q = Double.parseDouble(tfQ.getText());
            long seed = Long.parseLong(tfSeed.getText());

            controller.initialize(n, m, alpha, beta, p, Q, seed);

            // Effacer les données précédentes
            bestSeries.getData().clear();
            meanSeries.getData().clear();
            cityPane.getChildren().clear();

            // Afficher les villes
            drawCities();

            btnOneCycle.setDisable(false);
            btnRunCycles.setDisable(false);
            lblStatus.setText("Initialisé : " + n + " villes, " + m + " fourmis");

        } catch (NumberFormatException e) {
            showAlert("Erreur", "Paramètres invalides");
        }
    }

    private void handleOneCycle() {
        Task<CycleStats> task = controller.runOneCycleTask();

        task.setOnSucceeded(e -> {
            CycleStats stats = task.getValue();
            updateCharts(stats);
            drawTour();
            lblStatus.setText(String.format("Cycle %d - Best: %.4f",
                    stats.cycle(), stats.bestLenGlobal()));
        });

        task.setOnFailed(e -> {
            showAlert("Erreur", "Erreur lors de l'exécution : " + task.getException().getMessage());
        });

        new Thread(task).start();
    }

    private void handleRunCycles() {
        try {
            int numCycles = Integer.parseInt(tfCycles.getText());

            btnInit.setDisable(true);
            btnOneCycle.setDisable(true);
            btnRunCycles.setDisable(true);
            progressBar.setVisible(true);

            Task<List<CycleStats>> task = controller.runMultipleCyclesTask(numCycles, stats -> {
                updateCharts(stats);
                drawTour();
            });

            progressBar.progressProperty().bind(task.progressProperty());
            lblStatus.textProperty().bind(task.messageProperty());

            task.setOnSucceeded(e -> {
                btnInit.setDisable(false);
                btnOneCycle.setDisable(false);
                btnRunCycles.setDisable(false);
                progressBar.setVisible(false);

                List<CycleStats> allStats = task.getValue();
                if (!allStats.isEmpty()) {
                    CycleStats lastStats = allStats.get(allStats.size() - 1);
                    lblStatus.setText(String.format("Terminé ! Meilleur: %.4f", lastStats.bestLenGlobal()));
                }
            });

            task.setOnFailed(e -> {
                btnInit.setDisable(false);
                btnOneCycle.setDisable(false);
                btnRunCycles.setDisable(false);
                progressBar.setVisible(false);
                showAlert("Erreur", "Erreur lors de l'exécution : " + task.getException().getMessage());
            });

            new Thread(task).start();

        } catch (NumberFormatException e) {
            showAlert("Erreur", "Nombre de cycles invalide");
        }
    }

    private void updateCharts(CycleStats stats) {
        Platform.runLater(() -> {
            bestSeries.getData().add(new XYChart.Data<>(stats.cycle(), stats.bestLenGlobal()));
            meanSeries.getData().add(new XYChart.Data<>(stats.cycle(), stats.meanLenCycle()));
        });
    }

    private void drawCities() {
        AcoEngine engine = controller.getEngine();
        if (engine == null) return;

        double[][] coords = engine.getCoords();
        double width = cityPane.getWidth();
        double height = cityPane.getHeight();

        for (int i = 0; i < coords.length; i++) {
            double x = coords[i][0] * (width - 20) + 10;
            double y = coords[i][1] * (height - 20) + 10;

            Circle circle = new Circle(x, y, 5, Color.BLUE);
            cityPane.getChildren().add(circle);
        }
    }

    private void drawTour() {
        AcoEngine engine = controller.getEngine();
        if (engine == null || engine.getBestTourGlobal() == null) return;

        Platform.runLater(() -> {
            // Supprimer les lignes précédentes (garder les cercles)
            cityPane.getChildren().removeIf(node -> node instanceof Line);

            int[] tour = engine.getBestTourGlobal();
            double[][] coords = engine.getCoords();
            double width = cityPane.getWidth();
            double height = cityPane.getHeight();

            for (int i = 0; i < tour.length; i++) {
                int from = tour[i];
                int to = tour[(i + 1) % tour.length];

                double x1 = coords[from][0] * (width - 20) + 10;
                double y1 = coords[from][1] * (height - 20) + 10;
                double x2 = coords[to][0] * (width - 20) + 10;
                double y2 = coords[to][1] * (height - 20) + 10;

                Line line = new Line(x1, y1, x2, y2);
                line.setStroke(Color.RED);
                line.setStrokeWidth(2);
                cityPane.getChildren().add(0, line);  // Ajouter en arrière-plan
            }
        });
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public BorderPane getRoot() {
        return root;
    }
}

