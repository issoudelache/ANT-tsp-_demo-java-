package com.antdemo.view;

import com.antdemo.controller.SeriesController;
import com.antdemo.model.benchmark.BenchmarkRunner;
import com.antdemo.model.benchmark.CsvIO;
import com.antdemo.model.benchmark.ScientificBenchmarkSuite;
import com.antdemo.model.types.BenchmarkResult;
import com.antdemo.model.types.RunConfig;
import com.antdemo.model.types.ScientificBenchmarkResult;
import com.antdemo.view.series.*;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * BenchmarksView : onglet de benchmarks avec 9 séries de tests scientifiques.
 */
public class BenchmarksView {

    private final BorderPane root;
    private final SeriesController seriesController;

    // Contrôles
    private Button btnLoad, btnRunBenchmarks;
    private RadioButton rbSequential, rbParallel;
    private Slider sliderWorkers;
    private Label lblCPU, lblWorkers, lblStatus;
    private ProgressBar progressBar;
    private TabPane seriesTabPane;

    // Vues des séries
    private Serie1VillesView serie1View;
    private Serie2FourmisView serie2View;
    private Serie3CyclesView serie3View;
    private Serie4AlphaView serie4View;
    private Serie5BetaView serie5View;
    private Serie6PersistanceView serie6View;
    private Serie7RatioView serie7View;
    private Serie8ReproductibiliteView serie8View;
    private Serie9ExtremesView serie9View;

    public BenchmarksView() {
        root = new BorderPane();
        seriesController = new SeriesController();

        // Panneau de contrôle (haut)
        VBox controlPanel = createControlPanel();
        root.setTop(controlPanel);

        // TabPane avec 9 séries (centre)
        seriesTabPane = createSeriesTabPane();
        root.setCenter(seriesTabPane);

        // Barre de statut (bas)
        HBox statusBar = createStatusBar();
        root.setBottom(statusBar);

        // Charger les données initiales si disponibles
        loadDataSilently();
    }

    private VBox createControlPanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(10));
        panel.getStyleClass().add("panel");
        panel.setStyle("-fx-background-color: rgba(15, 52, 96, 0.6); -fx-background-radius: 15; -fx-border-radius: 15; -fx-border-color: rgba(0, 212, 255, 0.3); -fx-border-width: 2;");

        Label title = new Label("📊 Benchmarks Scientifiques ACO");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #00d4ff;");

        // Info CPU
        int maxCores = Runtime.getRuntime().availableProcessors();
        lblCPU = new Label(String.format("💻 Cette machine dispose de %d cœurs CPU", maxCores));
        lblCPU.setStyle("-fx-font-size: 12px; -fx-text-fill: #a6e3a1;");

        // Mode d'exécution
        Label lblMode = new Label("⚙️ Mode d'exécution:");
        lblMode.setStyle("-fx-font-weight: bold; -fx-text-fill: #00d4ff;");

        ToggleGroup modeGroup = new ToggleGroup();
        rbSequential = new RadioButton("🔹 Séquentiel (1 cœur)");
        rbSequential.setToggleGroup(modeGroup);
        rbSequential.setSelected(true);
        rbSequential.setStyle("-fx-text-fill: #ffffff;");

        rbParallel = new RadioButton(String.format("⚡ Parallèle (%d cœurs)", maxCores));
        rbParallel.setToggleGroup(modeGroup);
        rbParallel.setStyle("-fx-text-fill: #ffffff;");

        // Slider pour maxWorkers
        lblWorkers = new Label("🔢 Nombre de workers: " + maxCores);
        lblWorkers.setStyle("-fx-text-fill: #e0e0e0;");

        sliderWorkers = new Slider(1, maxCores, maxCores);
        sliderWorkers.setMajorTickUnit(Math.max(1, maxCores / 4));
        sliderWorkers.setMinorTickCount(0);
        sliderWorkers.setSnapToTicks(true);
        sliderWorkers.setShowTickLabels(true);
        sliderWorkers.setShowTickMarks(true);
        sliderWorkers.valueProperty().addListener((obs, oldVal, newVal) ->
                lblWorkers.setText("🔢 Nombre de workers: " + newVal.intValue()));

        // Activer/désactiver slider selon mode
        sliderWorkers.setDisable(true);
        rbParallel.selectedProperty().addListener((obs, oldVal, newVal) ->
                sliderWorkers.setDisable(!newVal));

        // Boutons
        btnLoad = new Button("📂 Recharger CSV");
        btnLoad.setStyle("-fx-background-color: linear-gradient(to bottom, #00d4ff, #0096c7); -fx-text-fill: white; -fx-font-weight: bold;");
        btnLoad.setOnAction(e -> handleLoad());

        btnRunBenchmarks = new Button("🚀 Lancer TOUS les Benchmarks (9 Séries)");
        btnRunBenchmarks.setStyle("-fx-font-size: 14px; -fx-background-color: linear-gradient(to bottom, #00ff88, #00cc6a); -fx-text-fill: white; -fx-font-weight: bold;");
        btnRunBenchmarks.setOnAction(e -> handleRunAllBenchmarks());

        Button btnRunScientific = new Button("🔬 Suite Scientifique (~15 min)");
        btnRunScientific.setStyle("-fx-font-size: 14px; -fx-background-color: linear-gradient(to bottom, #ff6b6b, #ee5a6f); -fx-text-fill: white; -fx-font-weight: bold;");
        btnRunScientific.setOnAction(e -> handleRunScientificSuite());

        HBox btnRow = new HBox(10, btnLoad, btnRunBenchmarks, btnRunScientific);

        panel.getChildren().addAll(
                title,
                lblCPU,
                new Separator(),
                lblMode,
                rbSequential,
                rbParallel,
                lblWorkers,
                sliderWorkers,
                new Separator(),
                btnRow
        );

        return panel;
    }

    private TabPane createSeriesTabPane() {
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        // Créer les 9 vues de séries
        serie1View = new Serie1VillesView(seriesController);
        serie2View = new Serie2FourmisView(seriesController);
        serie3View = new Serie3CyclesView(seriesController);
        serie4View = new Serie4AlphaView(seriesController);
        serie5View = new Serie5BetaView(seriesController);
        serie6View = new Serie6PersistanceView(seriesController);
        serie7View = new Serie7RatioView(seriesController);
        serie8View = new Serie8ReproductibiliteView(seriesController);
        serie9View = new Serie9ExtremesView(seriesController);

        // Créer les tabs
        Tab tab1 = new Tab("📊 Série 1: Villes", createScrollableView(serie1View));
        Tab tab2 = new Tab("🐜 Série 2: Fourmis", createScrollableView(serie2View));
        Tab tab3 = new Tab("🔄 Série 3: Cycles", createScrollableView(serie3View));
        Tab tab4 = new Tab("α Série 4: Alpha", createScrollableView(serie4View));
        Tab tab5 = new Tab("β Série 5: Beta", createScrollableView(serie5View));
        Tab tab6 = new Tab("💧 Série 6: Persistance", createScrollableView(serie6View));
        Tab tab7 = new Tab("⚖️ Série 7: Ratio m/n", createScrollableView(serie7View));
        Tab tab8 = new Tab("🎲 Série 8: Reproductibilité", createScrollableView(serie8View));
        Tab tab9 = new Tab("🔥 Série 9: Extrêmes", createScrollableView(serie9View));

        tabPane.getTabs().addAll(tab1, tab2, tab3, tab4, tab5, tab6, tab7, tab8, tab9);

        return tabPane;
    }

    private ScrollPane createScrollableView(VBox view) {
        ScrollPane scrollPane = new ScrollPane(view);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent;");
        return scrollPane;
    }

    private HBox createStatusBar() {
        HBox bar = new HBox(10);
        bar.setPadding(new Insets(5));
        bar.setStyle("-fx-background-color: rgba(30, 30, 46, 0.8);");

        lblStatus = new Label("✨ Prêt - Sélectionnez une série et lancez les benchmarks");
        lblStatus.setStyle("-fx-text-fill: #ffffff;");

        progressBar = new ProgressBar(0);
        progressBar.setPrefWidth(200);
        progressBar.setVisible(false);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        bar.getChildren().addAll(lblStatus, spacer, progressBar);

        return bar;
    }

    private void handleLoad() {
        try {
            // Créer un FileChooser pour sélectionner le CSV
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Sélectionner un fichier CSV de benchmarks");
            fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Fichiers CSV", "*.csv")
            );

            // Définir le dossier initial sur exports/ si il existe
            File exportsDir = new File("exports");
            if (exportsDir.exists() && exportsDir.isDirectory()) {
                fileChooser.setInitialDirectory(exportsDir);
            }

            // Afficher la boîte de dialogue
            Stage stage = (Stage) root.getScene().getWindow();
            File selectedFile = fileChooser.showOpenDialog(stage);

            if (selectedFile == null) {
                // L'utilisateur a annulé
                lblStatus.setText("⚠️ Chargement annulé");
                return;
            }

            Path csvPath = selectedFile.toPath();
            System.out.println("📂 Tentative de chargement depuis: " + csvPath);

            List<BenchmarkResult> results = CsvIO.load(csvPath);

            if (results.isEmpty()) {
                System.out.println("⚠️ Aucun résultat trouvé dans le fichier CSV");
                lblStatus.setText("⚠️ Fichier CSV vide - Sélectionnez un autre fichier");
                showAlert("Information",
                    "Aucun résultat trouvé dans " + selectedFile.getName() + "\n\n" +
                    "Chemin: " + csvPath + "\n\n" +
                    "Sélectionnez un fichier CSV valide contenant des résultats de benchmarks.");
            } else {
                seriesController.setResults(results);
                refreshAllSeries();
                System.out.println("✅ " + results.size() + " résultats chargés avec succès");
                lblStatus.setText(String.format("✅ %d résultats chargés depuis %s", results.size(), selectedFile.getName()));
            }
        } catch (Exception e) {
            System.err.println("❌ Erreur lors du chargement: " + e.getMessage());
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger le fichier CSV:\n\n" +
                e.getMessage());
            lblStatus.setText("❌ Erreur de chargement");
        }
    }

    private void loadDataSilently() {
        try {
            Path csvPath = Paths.get("exports/benchmarks.csv").toAbsolutePath();
            List<BenchmarkResult> results = CsvIO.load(csvPath);
            if (!results.isEmpty()) {
                seriesController.setResults(results);
                refreshAllSeries();
                System.out.println("📊 Chargement initial: " + results.size() + " résultats depuis " + csvPath);
            }
        } catch (Exception e) {
            // Silencieux - pas de CSV disponible au démarrage
            System.out.println("ℹ️ Aucun CSV trouvé au démarrage (normal si première exécution)");
        }
    }

    private void loadAndRefreshSilently() {
        try {
            Path csvPath = Paths.get("exports/benchmarks.csv").toAbsolutePath();
            List<BenchmarkResult> results = CsvIO.load(csvPath);
            if (!results.isEmpty()) {
                seriesController.setResults(results);
                refreshAllSeries();
                System.out.println("📊 Rechargement: " + results.size() + " résultats depuis " + csvPath);
            }
        } catch (Exception e) {
            System.err.println("❌ Erreur lors du rechargement: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void handleRunAllBenchmarks() {
        // Générer toutes les configurations pour les 9 séries
        List<RunConfig> allConfigs = new ArrayList<>();

        System.out.println("\n" + "=".repeat(80));
        System.out.println("🚀 DÉMARRAGE DES BENCHMARKS - 9 SÉRIES COMPLÈTES");
        System.out.println("=".repeat(80));

        for (int seriesNum = 1; seriesNum <= 9; seriesNum++) {
            List<RunConfig> seriesConfigs = generateConfigsForSeries(seriesNum);
            System.out.printf("📊 Série %d: %d configurations générées%n", seriesNum, seriesConfigs.size());
            allConfigs.addAll(seriesConfigs);
        }

        System.out.printf("%n✅ TOTAL: %d configurations à exécuter%n", allConfigs.size());
        System.out.println("=".repeat(80) + "\n");

        if (allConfigs.isEmpty()) {
            showAlert("Info", "Aucune configuration à exécuter");
            return;
        }

        boolean isParallel = rbParallel.isSelected();
        int maxWorkers = (int) sliderWorkers.getValue();

        btnLoad.setDisable(true);
        btnRunBenchmarks.setDisable(true);
        progressBar.setVisible(true);

        Task<List<BenchmarkResult>> task = new Task<>() {
            @Override
            protected List<BenchmarkResult> call() throws Exception {
                long globalStartTime = System.currentTimeMillis();

                updateMessage(String.format("🔄 Exécution de %d benchmarks en mode %s...",
                    allConfigs.size(), isParallel ? "parallèle" : "séquentiel"));

                System.out.println("\n" + "─".repeat(80));
                System.out.println(isParallel ?
                    String.format("⚡ MODE PARALLÈLE - %d workers", maxWorkers) :
                    "🔹 MODE SÉQUENTIEL");
                System.out.println("─".repeat(80) + "\n");

                List<BenchmarkResult> results;
                int completed = 0;

                // Exécuter série par série pour un meilleur suivi
                results = new ArrayList<>();
                for (int seriesNum = 1; seriesNum <= 9; seriesNum++) {
                    List<RunConfig> seriesConfigs = generateConfigsForSeries(seriesNum);
                    if (seriesConfigs.isEmpty()) continue;

                    long seriesStartTime = System.currentTimeMillis();
                    System.out.printf("%n╔═══════════════════════════════════════════════════════════════════════════════╗%n");
                    System.out.printf("║ 📊 SÉRIE %d - %d configurations                                                %n",
                        seriesNum, seriesConfigs.size());
                    System.out.printf("╚═══════════════════════════════════════════════════════════════════════════════╝%n%n");

                    List<BenchmarkResult> seriesResults;
                    if (isParallel) {
                        seriesResults = BenchmarkRunner.runParallel(seriesConfigs, maxWorkers);
                    } else {
                        seriesResults = BenchmarkRunner.runSequential(seriesConfigs);
                    }

                    results.addAll(seriesResults);
                    completed += seriesConfigs.size();

                    long seriesEndTime = System.currentTimeMillis();
                    double seriesTime = (seriesEndTime - seriesStartTime) / 1000.0;

                    System.out.printf("%n✅ Série %d terminée en %.2f secondes%n", seriesNum, seriesTime);
                    System.out.printf("   Meilleure longueur trouvée: %.4f%n",
                        seriesResults.stream().mapToDouble(BenchmarkResult::bestLenGlobal).min().orElse(0.0));

                    updateProgress(completed, allConfigs.size());
                    updateMessage(String.format("✅ Série %d/%d terminée (%d/%d configs)",
                        seriesNum, 9, completed, allConfigs.size()));
                }

                long globalEndTime = System.currentTimeMillis();
                double totalTime = (globalEndTime - globalStartTime) / 1000.0;

                System.out.println("\n" + "═".repeat(80));
                System.out.println("🎉 BENCHMARKS TERMINÉS");
                System.out.println("═".repeat(80));
                System.out.printf("⏱️  Temps total d'exécution: %.2f secondes (%.2f minutes)%n",
                    totalTime, totalTime / 60.0);
                System.out.printf("📊 Total de configurations exécutées: %d%n", results.size());
                System.out.printf("⚡ Mode: %s%n", isParallel ? String.format("Parallèle (%d workers)", maxWorkers) : "Séquentiel");
                System.out.printf("🏆 Meilleure longueur globale: %.4f%n",
                    results.stream().mapToDouble(BenchmarkResult::bestLenGlobal).min().orElse(0.0));
                System.out.printf("📈 Temps moyen par configuration: %.3f secondes%n", totalTime / results.size());
                System.out.println("═".repeat(80) + "\n");

                updateMessage("💾 Sauvegarde des résultats dans exports/benchmarks.csv...");
                CsvIO.save(results, Paths.get("exports/benchmarks.csv"));

                return results;
            }
        };

        progressBar.progressProperty().bind(task.progressProperty());
        lblStatus.textProperty().bind(task.messageProperty());

        task.setOnSucceeded(e -> {
            // Délier le label avant de le modifier
            lblStatus.textProperty().unbind();
            progressBar.progressProperty().unbind();

            btnLoad.setDisable(false);
            btnRunBenchmarks.setDisable(false);
            progressBar.setVisible(false);

            // Recharger et rafraîchir
            loadAndRefreshSilently();
            lblStatus.setText(String.format("✅ Benchmarks terminés ! %d résultats sauvegardés", allConfigs.size()));
        });

        task.setOnFailed(e -> {
            // Délier le label avant de le modifier
            lblStatus.textProperty().unbind();
            progressBar.progressProperty().unbind();

            btnLoad.setDisable(false);
            btnRunBenchmarks.setDisable(false);
            progressBar.setVisible(false);
            showAlert("Erreur", "Erreur lors des benchmarks: " + task.getException().getMessage());
            lblStatus.setText("❌ Erreur lors de l'exécution");
            task.getException().printStackTrace();
        });

        new Thread(task).start();
    }

    private void handleRunBenchmarks() {
        int activeIndex = seriesTabPane.getSelectionModel().getSelectedIndex();
        List<RunConfig> configs = generateConfigsForSeries(activeIndex + 1);

        if (configs.isEmpty()) {
            showAlert("Info", "Aucune configuration à exécuter pour cette série");
            return;
        }

        boolean isParallel = rbParallel.isSelected();
        int maxWorkers = (int) sliderWorkers.getValue();

        btnLoad.setDisable(true);
        btnRunBenchmarks.setDisable(true);
        progressBar.setVisible(true);

        Task<List<BenchmarkResult>> task = new Task<>() {
            @Override
            protected List<BenchmarkResult> call() throws Exception {
                updateMessage("🔄 Exécution des benchmarks...");

                List<BenchmarkResult> results;
                if (isParallel) {
                    results = BenchmarkRunner.runParallel(configs, maxWorkers);
                } else {
                    results = BenchmarkRunner.runSequential(configs);
                }

                updateMessage("💾 Sauvegarde des résultats...");
                CsvIO.save(results, Paths.get("exports/benchmarks.csv"));

                return results;
            }
        };

        progressBar.progressProperty().bind(task.progressProperty());
        lblStatus.textProperty().bind(task.messageProperty());

        task.setOnSucceeded(e -> {
            // Délier le label avant de le modifier
            lblStatus.textProperty().unbind();
            progressBar.progressProperty().unbind();

            btnLoad.setDisable(false);
            btnRunBenchmarks.setDisable(false);
            progressBar.setVisible(false);

            // Recharger et rafraîchir
            loadAndRefreshSilently();
            lblStatus.setText(String.format("✅ Benchmarks terminés ! %d résultats ajoutés", configs.size()));
        });

        task.setOnFailed(e -> {
            // Délier le label avant de le modifier
            lblStatus.textProperty().unbind();
            progressBar.progressProperty().unbind();

            btnLoad.setDisable(false);
            btnRunBenchmarks.setDisable(false);
            progressBar.setVisible(false);
            showAlert("Erreur", "Erreur lors des benchmarks: " + task.getException().getMessage());
            lblStatus.setText("❌ Erreur lors de l'exécution");
        });

        new Thread(task).start();
    }

    private List<RunConfig> generateConfigsForSeries(int seriesNumber) {
        List<RunConfig> configs = new ArrayList<>();
        long baseSeed = 42;

        switch (seriesNumber) {
            case 1: // Série 1: Variation de n (scalabilité progressive)
                // Variation UNIQUEMENT de n, cycles réduits pour ~15min total
                for (int n : new int[]{20, 30, 40, 50, 60, 80, 100, 120, 150}) {
                    configs.add(new RunConfig(n, n, 50, 1.0, 5.0, 0.5, 100.0, baseSeed));
                }
                System.out.println("  📊 Série 1 : n de 20 à 150, 50 cycles → 9 configs");
                break;

            case 2: // Série 2: Variation de m (fourmis progressives)
                int n2 = 50;
                // Variation UNIQUEMENT de m
                for (int m : new int[]{10, 20, 30, 40, 50, 60, 80, 100, 120, 150}) {
                    configs.add(new RunConfig(n2, m, 50, 1.0, 5.0, 0.5, 100.0, baseSeed));
                }
                System.out.println("  🐜 Série 2 : m de 10 à 150 sur n=50, 50 cycles → 10 configs");
                break;

            case 3: // Série 3: Variation de cycles (convergence)
                // Variation UNIQUEMENT des cycles
                for (int cycles : new int[]{20, 40, 60, 80, 100, 150, 200, 300, 400, 500}) {
                    configs.add(new RunConfig(50, 50, cycles, 1.0, 5.0, 0.5, 100.0, baseSeed));
                }
                System.out.println("  🔄 Série 3 : cycles de 20 à 500 sur n=50, m=50 → 10 configs");
                break;

            case 4: // Série 4: Variation d'alpha (phéromone)
                // Variation UNIQUEMENT d'alpha
                for (double alpha : new double[]{0.1, 0.3, 0.5, 0.75, 1.0, 1.5, 2.0, 3.0, 4.0, 5.0}) {
                    configs.add(new RunConfig(50, 50, 50, alpha, 5.0, 0.5, 100.0, baseSeed));
                }
                System.out.println("  α Série 4 : α de 0.1 à 5.0, n=50, m=50, 50 cycles → 10 configs");
                break;

            case 5: // Série 5: Variation de beta (heuristique)
                // Variation UNIQUEMENT de beta
                for (double beta : new double[]{0.5, 1.0, 2.0, 3.0, 5.0, 7.0, 10.0, 12.0, 15.0, 20.0}) {
                    configs.add(new RunConfig(50, 50, 50, 1.0, beta, 0.5, 100.0, baseSeed));
                }
                System.out.println("  β Série 5 : β de 0.5 à 20.0, n=50, m=50, 50 cycles → 10 configs");
                break;

            case 6: // Série 6: Variation de p (persistance)
                // Variation UNIQUEMENT de p
                for (double p : new double[]{0.1, 0.2, 0.3, 0.4, 0.5, 0.6, 0.7, 0.8, 0.9, 0.95}) {
                    configs.add(new RunConfig(50, 50, 50, 1.0, 5.0, p, 100.0, baseSeed));
                }
                System.out.println("  💧 Série 6 : p de 0.1 à 0.95, n=50, m=50, 50 cycles → 10 configs");
                break;

            case 7: // Série 7: Variation du ratio m/n
                int n7 = 50;
                // Variation UNIQUEMENT du ratio m/n
                for (double ratio : new double[]{0.2, 0.4, 0.6, 0.8, 1.0, 1.2, 1.5, 2.0, 2.5, 3.0}) {
                    int m7 = (int) Math.round(ratio * n7);
                    configs.add(new RunConfig(n7, m7, 50, 1.0, 5.0, 0.5, 100.0, baseSeed));
                }
                System.out.println("  ⚖️ Série 7 : ratio m/n de 0.2 à 3.0, n=50, 50 cycles → 10 configs");
                break;

            case 8: // Série 8: Reproductibilité
                // Tests avec différents seeds
                for (int n : new int[]{30, 50, 80}) {
                    for (long seed : new long[]{42, 123, 456, 789, 1011}) {
                        configs.add(new RunConfig(n, n, 50, 1.0, 5.0, 0.5, 100.0, seed));
                    }
                }
                System.out.println("  🎲 Série 8 : 3 tailles × 5 seeds, 50 cycles → 15 configs");
                break;

            case 9: // Série 9: Configs extrêmes
                // Quelques configs plus lourdes
                configs.add(new RunConfig(100, 100, 100, 1.0, 5.0, 0.5, 100.0, baseSeed));
                configs.add(new RunConfig(150, 150, 80, 1.0, 5.0, 0.5, 100.0, baseSeed));
                configs.add(new RunConfig(80, 160, 60, 2.0, 10.0, 0.8, 100.0, baseSeed));
                configs.add(new RunConfig(120, 80, 60, 0.5, 8.0, 0.7, 100.0, baseSeed));
                configs.add(new RunConfig(200, 100, 50, 1.5, 7.0, 0.6, 100.0, baseSeed));
                System.out.println("  🔥 Série 9 : 5 configs extrêmes (n/m jusqu'à 200, cycles 50-100)");
                break;
        }

        return configs;
    }

    private void refreshAllSeries() {
        Platform.runLater(() -> {
            serie1View.refresh();
            serie2View.refresh();
            serie3View.refresh();
            serie4View.refresh();
            serie5View.refresh();
            serie6View.refresh();
            serie7View.refresh();
            serie8View.refresh();
            serie9View.refresh();
        });
    }

    /**
     * Lance la suite scientifique complète (durée cible ~15 minutes).
     * Utilise ScientificBenchmarkSuite pour une approche rigoureuse.
     */
    private void handleRunScientificSuite() {
        // Confirmer avec l'utilisateur
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Suite Scientifique");
        confirm.setHeaderText("🔬 Lancement de la Suite Scientifique");
        confirm.setContentText(
            "Cette suite va exécuter des benchmarks scientifiques rigoureux :\n\n" +
            "• 9 séries de tests (un paramètre varie par série)\n" +
            "• Durée estimée : ~15 minutes\n" +
            "• Mode : " + (rbParallel.isSelected() ? "Parallèle (" + (int)sliderWorkers.getValue() + " workers)" : "Séquentiel") + "\n" +
            "• Résultats : exports/benchmarks_scientific_suite.csv\n\n" +
            "Continuer ?"
        );

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        boolean isParallel = rbParallel.isSelected();
        int maxWorkers = (int) sliderWorkers.getValue();
        double targetDuration = 900.0; // 15 minutes

        btnLoad.setDisable(true);
        btnRunBenchmarks.setDisable(true);
        progressBar.setVisible(true);
        progressBar.setProgress(ProgressBar.INDETERMINATE_PROGRESS);

        Task<List<ScientificBenchmarkResult>> task = new Task<>() {
            @Override
            protected List<ScientificBenchmarkResult> call() throws Exception {
                updateMessage("🔬 Suite scientifique en cours... (cela peut prendre ~15 minutes)");

                // Lancer la suite scientifique
                List<ScientificBenchmarkResult> results = ScientificBenchmarkSuite.runFullScientificSuite(
                    targetDuration,
                    isParallel,
                    maxWorkers
                );

                updateMessage("✅ Suite scientifique terminée, résultats sauvegardés");
                return results;
            }
        };

        lblStatus.textProperty().bind(task.messageProperty());

        task.setOnSucceeded(e -> {
            lblStatus.textProperty().unbind();
            progressBar.progressProperty().unbind();

            btnLoad.setDisable(false);
            btnRunBenchmarks.setDisable(false);
            progressBar.setVisible(false);

            List<ScientificBenchmarkResult> results = task.getValue();
            lblStatus.setText(String.format("✅ Suite scientifique terminée ! %d résultats dans benchmarks_scientific_suite.csv",
                results.size()));

            // Afficher un résumé
            Alert summary = new Alert(Alert.AlertType.INFORMATION);
            summary.setTitle("Suite Scientifique Terminée");
            summary.setHeaderText("🎉 Benchmarks Scientifiques Terminés");
            summary.setContentText(String.format(
                "✅ %d résultats générés\n\n" +
                "📊 8 séries exécutées :\n" +
                "  • N_VILLES\n" +
                "  • M_FOURMIS\n" +
                "  • CYCLES\n" +
                "  • ALPHA\n" +
                "  • BETA\n" +
                "  • P_PERSISTANCE\n" +
                "  • RATIO_M_SUR_N\n" +
                "  • REPRODUCTIBILITE\n\n" +
                "📁 Résultats : exports/benchmarks_scientific_suite.csv\n\n" +
                "Vous pouvez maintenant analyser les résultats dans chaque onglet de série.",
                results.size()
            ));
            summary.showAndWait();

            // Recharger les données normales aussi
            loadAndRefreshSilently();
        });

        task.setOnFailed(e -> {
            lblStatus.textProperty().unbind();
            progressBar.progressProperty().unbind();

            btnLoad.setDisable(false);
            btnRunBenchmarks.setDisable(false);
            progressBar.setVisible(false);

            showAlert("Erreur", "Erreur lors de la suite scientifique:\n\n" + task.getException().getMessage());
            lblStatus.setText("❌ Erreur lors de l'exécution");
            task.getException().printStackTrace();
        });

        new Thread(task).start();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public BorderPane getRoot() {
        return root;
    }
}



