package com.antdemo.view;

import com.antdemo.controller.UiController;
import com.antdemo.model.AcoEngine;
import com.antdemo.model.types.CycleStats;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * AnimatedSimulationView : Vue moderne avec animations de fourmis et phéromones
 */
public class AnimatedSimulationView {

    private final BorderPane root;
    private final UiController controller;

    // Contrôles
    private TextField tfN, tfM, tfCycles, tfAlpha, tfBeta, tfP, tfQ, tfSeed;
    private Button btnInit, btnOneCycle, btnRunCycles, btnPause;
    private Label lblStatus, lblBestLen;
    private ProgressBar progressBar;
    private Slider speedSlider;

    // Canvas pour animations
    private Canvas canvas;
    private GraphicsContext gc;

    // Charts
    private LineChart<Number, Number> convergenceChart;
    private XYChart.Series<Number, Number> bestSeries;
    private XYChart.Series<Number, Number> meanSeries;

    // Animation
    private List<AnimatedAnt> animatedAnts;
    private AnimationTimer animationTimer;
    private boolean isAnimating = false;
    private boolean isPaused = false;
    private double animationSpeed = 1.0;

    // Phéromones (pour visualisation)
    private double[][] pheromoneIntensity;

    public AnimatedSimulationView() {
        root = new BorderPane();
        root.getStyleClass().add("modern-panel");
        controller = new UiController();
        animatedAnts = new ArrayList<>();

        // Panneau de gauche : contrôles
        VBox leftPanel = createControlPanel();
        root.setLeft(leftPanel);

        // Centre : Canvas animé
        VBox centerPanel = createAnimationPanel();
        root.setCenter(centerPanel);

        // Bas : Chart de convergence
        VBox bottomPanel = createChartPanel();
        root.setBottom(bottomPanel);

        // Barre de statut
        HBox statusBar = createStatusBar();
        root.setTop(statusBar);
    }

    private VBox createControlPanel() {
        VBox panel = new VBox(8);
        panel.setPadding(new Insets(10));
        panel.setPrefWidth(260);
        panel.getStyleClass().add("modern-panel");

        Label title = new Label("⚙️ Paramètres ACO");
        title.getStyleClass().add("title-label");

        tfN = createStyledTextField("30");
        tfM = createStyledTextField("20");
        tfCycles = createStyledTextField("50");
        tfAlpha = createStyledTextField("1.0");
        tfBeta = createStyledTextField("2.0");
        tfP = createStyledTextField("0.5");
        tfQ = createStyledTextField("100.0");
        tfSeed = createStyledTextField("42");

        btnInit = createStyledButton("🚀 Initialiser", "button-success");
        btnInit.setMaxWidth(Double.MAX_VALUE);
        btnInit.setOnAction(e -> handleInit());

        btnOneCycle = createStyledButton("▶️ 1 Cycle Animé", "button");
        btnOneCycle.setMaxWidth(Double.MAX_VALUE);
        btnOneCycle.setDisable(true);
        btnOneCycle.setOnAction(e -> handleOneCycleAnimated());

        btnRunCycles = createStyledButton("⚡ Exécuter N Cycles", "button");
        btnRunCycles.setMaxWidth(Double.MAX_VALUE);
        btnRunCycles.setDisable(true);
        btnRunCycles.setOnAction(e -> handleRunCycles());

        btnPause = createStyledButton("⏸️ Pause", "button-danger");
        btnPause.setMaxWidth(Double.MAX_VALUE);
        btnPause.setDisable(true);
        btnPause.setOnAction(e -> togglePause());

        Label lblSpeed = new Label("🐜 Vitesse Animation:");
        speedSlider = new Slider(0.5, 5.0, 1.0);
        speedSlider.setShowTickLabels(true);
        speedSlider.setShowTickMarks(true);
        speedSlider.setMajorTickUnit(1.0);
        speedSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            animationSpeed = newVal.doubleValue();
        });

        panel.getChildren().addAll(
                title,
                createLabeledField("🏙️ Villes (n):", tfN),
                createLabeledField("🐜 Fourmis (m):", tfM),
                createLabeledField("🔄 Cycles:", tfCycles),
                createLabeledField("α (phéromone):", tfAlpha),
                createLabeledField("β (visibilité):", tfBeta),
                createLabeledField("ρ (persistance):", tfP),
                createLabeledField("Q (dépôt):", tfQ),
                createLabeledField("🎲 Seed:", tfSeed),
                new Separator(),
                btnInit,
                btnOneCycle,
                btnRunCycles,
                btnPause,
                new Separator(),
                lblSpeed,
                speedSlider
        );

        return panel;
    }

    private VBox createAnimationPanel() {
        VBox panel = new VBox(8);
        panel.setPadding(new Insets(10));

        Label title = new Label("🎨 Visualisation en Temps Réel");
        title.getStyleClass().add("title-label");

        // Canvas pour les animations
        canvas = new Canvas(600, 280);
        canvas.getStyleClass().add("canvas-container");
        gc = canvas.getGraphicsContext2D();

        // Fond sombre
        gc.setFill(Color.rgb(24, 24, 37));
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        StackPane canvasContainer = new StackPane(canvas);
        canvasContainer.getStyleClass().add("canvas-container");
        canvasContainer.setPadding(new Insets(5));

        panel.getChildren().addAll(title, canvasContainer);

        return panel;
    }

    private VBox createChartPanel() {
        VBox panel = new VBox(8);
        panel.setPadding(new Insets(10));
        panel.setPrefHeight(200);
        panel.setMaxHeight(200);

        Label title = new Label("📈 Convergence de l'Algorithme");
        title.getStyleClass().add("title-label");

        NumberAxis xAxis = new NumberAxis();
        xAxis.setLabel("Cycle");
        xAxis.setForceZeroInRange(false);

        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Longueur du Tour");
        yAxis.setForceZeroInRange(false);

        convergenceChart = new LineChart<>(xAxis, yAxis);
        convergenceChart.setTitle("Évolution de la Qualité");
        convergenceChart.setCreateSymbols(false);
        convergenceChart.setLegendVisible(true);
        convergenceChart.setPrefHeight(160);
        convergenceChart.setMaxHeight(160);

        bestSeries = new XYChart.Series<>();
        bestSeries.setName("🏆 Meilleur Global");

        meanSeries = new XYChart.Series<>();
        meanSeries.setName("📊 Moyenne Cycle");

        convergenceChart.getData().addAll(bestSeries, meanSeries);

        panel.getChildren().addAll(title, convergenceChart);

        return panel;
    }

    private HBox createStatusBar() {
        HBox bar = new HBox(15);
        bar.setPadding(new Insets(10));
        bar.getStyleClass().add("status-bar");

        lblStatus = new Label("✨ Prêt à commencer");
        lblStatus.getStyleClass().add("label");

        lblBestLen = new Label("🏆 Meilleur: --");
        lblBestLen.getStyleClass().add("label");
        lblBestLen.setStyle("-fx-font-weight: bold; -fx-text-fill: #a6e3a1;");

        progressBar = new ProgressBar(0);
        progressBar.setPrefWidth(200);
        progressBar.setVisible(false);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        bar.getChildren().addAll(lblStatus, spacer, lblBestLen, progressBar);

        return bar;
    }

    private TextField createStyledTextField(String defaultValue) {
        TextField tf = new TextField(defaultValue);
        tf.getStyleClass().add("text-field");
        return tf;
    }

    private Button createStyledButton(String text, String styleClass) {
        Button btn = new Button(text);
        btn.getStyleClass().addAll("button", styleClass);
        return btn;
    }

    private VBox createLabeledField(String labelText, TextField field) {
        VBox box = new VBox(3);
        Label label = new Label(labelText);
        label.getStyleClass().add("label");
        box.getChildren().addAll(label, field);
        return box;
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

            // Initialiser la matrice de phéromones pour visualisation
            pheromoneIntensity = new double[n][n];
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    pheromoneIntensity[i][j] = 1.0;
                }
            }

            // Effacer les données précédentes
            bestSeries.getData().clear();
            meanSeries.getData().clear();
            animatedAnts.clear();

            // Dessiner les villes
            drawCities();

            btnOneCycle.setDisable(false);
            btnRunCycles.setDisable(false);
            lblStatus.setText("✨ Initialisé : " + n + " villes, " + m + " fourmis");
            lblBestLen.setText("🏆 Meilleur: --");

        } catch (NumberFormatException e) {
            showAlert("Erreur", "Paramètres invalides");
        }
    }

    private void handleOneCycleAnimated() {
        if (controller.getEngine() == null) return;

        btnOneCycle.setDisable(true);
        btnRunCycles.setDisable(true);
        btnPause.setDisable(false);

        // Créer les fourmis animées
        AcoEngine engine = controller.getEngine();
        int m = Integer.parseInt(tfM.getText());
        int n = engine.getN();

        animatedAnts.clear();
        for (int i = 0; i < m; i++) {
            int startCity = i % n;
            AnimatedAnt ant = new AnimatedAnt(startCity, engine.getCoords());
            animatedAnts.add(ant);
        }

        // Démarrer l'animation
        startAnimation();

        // Exécuter le cycle en arrière-plan
        Task<CycleStats> task = controller.runOneCycleTask();

        task.setOnSucceeded(e -> {
            CycleStats stats = task.getValue();
            updateCharts(stats);

            // Mettre à jour les phéromones pour visualisation
            double[][] tau = engine.getTau();
            if (tau != null) {
                pheromoneIntensity = tau.clone();
            }

            lblStatus.setText(String.format("🐜 Cycle %d terminé", stats.cycle()));
            lblBestLen.setText(String.format("🏆 Meilleur: %.4f", stats.bestLenGlobal()));

            // Arrêter l'animation après un délai
            Timeline delay = new Timeline(new KeyFrame(Duration.seconds(2), ev -> {
                stopAnimation();
                drawCities();
                drawTour();
                btnOneCycle.setDisable(false);
                btnRunCycles.setDisable(false);
                btnPause.setDisable(true);
            }));
            delay.play();
        });

        task.setOnFailed(e -> {
            stopAnimation();
            showAlert("Erreur", "Erreur lors de l'exécution");
            btnOneCycle.setDisable(false);
            btnRunCycles.setDisable(false);
            btnPause.setDisable(true);
        });

        new Thread(task).start();
    }

    private void handleRunCycles() {
        try {
            int numCycles = Integer.parseInt(tfCycles.getText());

            btnInit.setDisable(true);
            btnOneCycle.setDisable(true);
            btnRunCycles.setDisable(true);
            btnPause.setDisable(false);
            progressBar.setVisible(true);

            // Créer les fourmis animées pour la visualisation
            AcoEngine engine = controller.getEngine();
            if (engine != null) {
                int m = Integer.parseInt(tfM.getText());
                int n = engine.getN();

                animatedAnts.clear();
                for (int i = 0; i < m; i++) {
                    int startCity = i % n;
                    AnimatedAnt ant = new AnimatedAnt(startCity, engine.getCoords());
                    animatedAnts.add(ant);
                }

                // Démarrer l'animation
                startAnimation();
            }

            Task<List<CycleStats>> task = controller.runMultipleCyclesTask(numCycles, stats -> {
                updateCharts(stats);

                // Mettre à jour les phéromones pour visualisation
                if (engine != null && engine.getTau() != null) {
                    pheromoneIntensity = engine.getTau().clone();
                }

                drawTour();
                lblStatus.setText(String.format("🐜 Cycle %d/%d - Meilleur: %.4f",
                    stats.cycle(), numCycles, stats.bestLenGlobal()));
                lblBestLen.setText(String.format("🏆 Meilleur: %.4f", stats.bestLenGlobal()));
            });

            progressBar.progressProperty().bind(task.progressProperty());

            task.setOnSucceeded(e -> {
                // Arrêter l'animation après un délai
                Timeline delay = new Timeline(new KeyFrame(Duration.seconds(1), ev -> {
                    stopAnimation();
                    drawCities();
                    drawTour();
                }));
                delay.play();

                btnInit.setDisable(false);
                btnOneCycle.setDisable(false);
                btnRunCycles.setDisable(false);
                btnPause.setDisable(true);
                progressBar.setVisible(false);

                List<CycleStats> allStats = task.getValue();
                if (!allStats.isEmpty()) {
                    CycleStats lastStats = allStats.get(allStats.size() - 1);
                    lblStatus.setText(String.format("✅ Terminé ! %d cycles", numCycles));
                    lblBestLen.setText(String.format("🏆 Meilleur: %.4f", lastStats.bestLenGlobal()));
                }
            });

            task.setOnFailed(e -> {
                stopAnimation();
                btnInit.setDisable(false);
                btnOneCycle.setDisable(false);
                btnRunCycles.setDisable(false);
                btnPause.setDisable(true);
                progressBar.setVisible(false);
                showAlert("Erreur", "Erreur lors de l'exécution");
            });

            new Thread(task).start();

        } catch (NumberFormatException e) {
            showAlert("Erreur", "Nombre de cycles invalide");
        }
    }

    private void togglePause() {
        isPaused = !isPaused;
        btnPause.setText(isPaused ? "▶️ Reprendre" : "⏸️ Pause");
    }

    private void startAnimation() {
        isAnimating = true;
        animationTimer = new AnimationTimer() {
            private long lastUpdate = 0;

            @Override
            public void handle(long now) {
                if (isPaused) return;

                if (now - lastUpdate >= 16_000_000 / animationSpeed) {  // ~60 FPS ajusté par vitesse
                    drawAnimationFrame();
                    lastUpdate = now;
                }
            }
        };
        animationTimer.start();
    }

    private void stopAnimation() {
        isAnimating = false;
        if (animationTimer != null) {
            animationTimer.stop();
        }
    }

    private void drawAnimationFrame() {
        AcoEngine engine = controller.getEngine();
        if (engine == null) return;

        double width = canvas.getWidth();
        double height = canvas.getHeight();

        // Fond sombre
        gc.setFill(Color.rgb(24, 24, 37));
        gc.fillRect(0, 0, width, height);

        // Dessiner les phéromones (trails)
        drawPheromones();

        // Dessiner les villes
        double[][] coords = engine.getCoords();
        for (int i = 0; i < coords.length; i++) {
            double x = coords[i][0] * (width - 40) + 20;
            double y = coords[i][1] * (height - 40) + 20;

            // Glow effect pour les villes
            gc.setFill(Color.rgb(137, 180, 250, 0.3));
            gc.fillOval(x - 10, y - 10, 20, 20);

            gc.setFill(Color.rgb(137, 180, 250));
            gc.fillOval(x - 6, y - 6, 12, 12);
        }

        // Mettre à jour et dessiner les fourmis
        for (AnimatedAnt ant : animatedAnts) {
            ant.update(animationSpeed);
            ant.draw(gc, width, height);
        }
    }

    private void drawPheromones() {
        if (pheromoneIntensity == null) return;

        AcoEngine engine = controller.getEngine();
        if (engine == null) return;

        double[][] coords = engine.getCoords();
        double width = canvas.getWidth();
        double height = canvas.getHeight();

        // Trouver max pour normalisation
        double maxPheromone = 1.0;
        for (int i = 0; i < pheromoneIntensity.length; i++) {
            for (int j = 0; j < pheromoneIntensity[i].length; j++) {
                maxPheromone = Math.max(maxPheromone, pheromoneIntensity[i][j]);
            }
        }

        // Dessiner les phéromones comme des lignes
        for (int i = 0; i < coords.length; i++) {
            for (int j = i + 1; j < coords.length; j++) {
                double intensity = pheromoneIntensity[i][j] / maxPheromone;
                if (intensity > 0.1) {  // Ne dessiner que les phéromones significatives
                    double x1 = coords[i][0] * (width - 40) + 20;
                    double y1 = coords[i][1] * (height - 40) + 20;
                    double x2 = coords[j][0] * (width - 40) + 20;
                    double y2 = coords[j][1] * (height - 40) + 20;

                    gc.setStroke(Color.rgb(166, 227, 161, intensity * 0.5));
                    gc.setLineWidth(intensity * 3);
                    gc.strokeLine(x1, y1, x2, y2);
                }
            }
        }
    }

    private void drawCities() {
        AcoEngine engine = controller.getEngine();
        if (engine == null) return;

        double width = canvas.getWidth();
        double height = canvas.getHeight();

        // Fond sombre
        gc.setFill(Color.rgb(24, 24, 37));
        gc.fillRect(0, 0, width, height);

        double[][] coords = engine.getCoords();
        for (int i = 0; i < coords.length; i++) {
            double x = coords[i][0] * (width - 40) + 20;
            double y = coords[i][1] * (height - 40) + 20;

            // Glow effect
            gc.setFill(Color.rgb(137, 180, 250, 0.3));
            gc.fillOval(x - 10, y - 10, 20, 20);

            gc.setFill(Color.rgb(137, 180, 250));
            gc.fillOval(x - 6, y - 6, 12, 12);
        }
    }

    private void drawTour() {
        AcoEngine engine = controller.getEngine();
        if (engine == null || engine.getBestTourGlobal() == null) return;

        Platform.runLater(() -> {
            drawCities();

            int[] tour = engine.getBestTourGlobal();
            double[][] coords = engine.getCoords();
            double width = canvas.getWidth();
            double height = canvas.getHeight();

            // Dessiner le tour optimal
            gc.setStroke(Color.rgb(243, 139, 168));
            gc.setLineWidth(3);

            for (int i = 0; i < tour.length; i++) {
                int from = tour[i];
                int to = tour[(i + 1) % tour.length];

                double x1 = coords[from][0] * (width - 40) + 20;
                double y1 = coords[from][1] * (height - 40) + 20;
                double x2 = coords[to][0] * (width - 40) + 20;
                double y2 = coords[to][1] * (height - 40) + 20;

                gc.strokeLine(x1, y1, x2, y2);
            }
        });
    }

    private void updateCharts(CycleStats stats) {
        Platform.runLater(() -> {
            bestSeries.getData().add(new XYChart.Data<>(stats.cycle(), stats.bestLenGlobal()));
            meanSeries.getData().add(new XYChart.Data<>(stats.cycle(), stats.meanLenCycle()));
        });
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public ScrollPane getRoot() {
        ScrollPane scrollPane = new ScrollPane(root);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        return scrollPane;
    }

    /**
     * Classe interne pour représenter une fourmi animée
     */
    private static class AnimatedAnt {
        private double x, y;
        private double targetX, targetY;
        private final double[][] cityCoords;
        private int currentCity;
        private final Random rng = new Random();
        private final Color color;

        public AnimatedAnt(int startCity, double[][] coords) {
            this.cityCoords = coords;
            this.currentCity = startCity;
            this.x = coords[startCity][0];
            this.y = coords[startCity][1];

            // Choisir une destination aléatoire
            chooseNextTarget();

            // Couleur aléatoire pour chaque fourmi
            color = Color.rgb(
                    200 + rng.nextInt(56),
                    150 + rng.nextInt(106),
                    100 + rng.nextInt(156)
            );
        }

        private void chooseNextTarget() {
            int nextCity = rng.nextInt(cityCoords.length);
            targetX = cityCoords[nextCity][0];
            targetY = cityCoords[nextCity][1];
            currentCity = nextCity;
        }

        public void update(double speed) {
            double dx = targetX - x;
            double dy = targetY - y;
            double distance = Math.sqrt(dx * dx + dy * dy);

            if (distance < 0.01) {
                chooseNextTarget();
            } else {
                double moveSpeed = 0.01 * speed;
                x += (dx / distance) * moveSpeed;
                y += (dy / distance) * moveSpeed;
            }
        }

        public void draw(GraphicsContext gc, double width, double height) {
            double screenX = x * (width - 40) + 20;
            double screenY = y * (height - 40) + 20;

            // Corps de la fourmi avec glow
            gc.setFill(Color.rgb((int)color.getRed()*255, (int)color.getGreen()*255, (int)color.getBlue()*255, 0.5));
            gc.fillOval(screenX - 6, screenY - 6, 12, 12);

            gc.setFill(color);
            gc.fillOval(screenX - 4, screenY - 4, 8, 8);
        }
    }
}

