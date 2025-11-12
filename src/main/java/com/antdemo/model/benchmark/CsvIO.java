package com.antdemo.model.benchmark;

import com.antdemo.model.types.BenchmarkResult;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

/**
 * CsvIO : sauvegarde et chargement des résultats de benchmarks en CSV.
 */
public class CsvIO {

    /**
     * Sauvegarde les résultats dans un fichier CSV.
     * Append si le fichier existe, crée avec en-têtes sinon.
     */
    public static void save(List<BenchmarkResult> results, Path path) throws IOException {
        System.out.println("💾 CsvIO.save() - Sauvegarde vers: " + path.toAbsolutePath());

        boolean fileExists = Files.exists(path);
        System.out.println("📄 Fichier existe déjà: " + (fileExists ? "OUI (mode append)" : "NON (création avec en-tête)"));

        // Créer le dossier parent si nécessaire
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
            System.out.println("📁 Dossier parent créé/vérifié: " + path.getParent().toAbsolutePath());
        }

        List<String> lines = new ArrayList<>();

        // Ajouter l'en-tête si le fichier n'existe pas
        if (!fileExists) {
            lines.add(BenchmarkResult.csvHeader());
            System.out.println("📋 En-tête ajouté");
        }

        // Ajouter les lignes de données
        for (BenchmarkResult result : results) {
            lines.add(result.toCsvRow());
        }

        System.out.println("📊 " + results.size() + " lignes de données à écrire");

        // Écrire dans le fichier
        if (fileExists) {
            Files.write(path, lines, StandardOpenOption.APPEND);
        } else {
            Files.write(path, lines, StandardOpenOption.CREATE);
        }

        System.out.println("✅ Sauvegarde terminée avec succès");
    }

    /**
     * Charge les résultats depuis un fichier CSV.
     * Retourne une liste vide si le fichier n'existe pas.
     */
    public static List<BenchmarkResult> load(Path path) {
        List<BenchmarkResult> results = new ArrayList<>();

        System.out.println("📂 CsvIO.load() - Tentative de lecture: " + path.toAbsolutePath());

        if (!Files.exists(path)) {
            System.out.println("⚠️ Fichier non trouvé: " + path.toAbsolutePath());
            return results;
        }

        System.out.println("✓ Fichier trouvé, lecture en cours...");

        try {
            List<String> lines = Files.readAllLines(path);
            System.out.println("📄 " + lines.size() + " lignes lues (dont 1 ligne d'en-tête)");

            // Sauter l'en-tête
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i).trim();
                if (line.isEmpty()) {
                    continue;
                }

                String[] parts = line.split(",");
                if (parts.length >= 11) {
                    BenchmarkResult result = new BenchmarkResult(
                            Integer.parseInt(parts[0]),      // n
                            Integer.parseInt(parts[1]),      // m
                            Integer.parseInt(parts[2]),      // cycles
                            Double.parseDouble(parts[3]),    // alpha
                            Double.parseDouble(parts[4]),    // beta
                            Double.parseDouble(parts[5]),    // p
                            Double.parseDouble(parts[6]),    // Q
                            Long.parseLong(parts[7]),        // seed
                            Double.parseDouble(parts[8]),    // runtimeSec
                            Double.parseDouble(parts[9]),    // bestLenGlobal
                            parts[10]                        // mode
                    );
                    results.add(result);
                } else {
                    System.err.println("⚠️ Ligne ignorée (colonnes insuffisantes): " + line);
                }
            }

            System.out.println("✅ " + results.size() + " résultats chargés avec succès");
        } catch (IOException e) {
            System.err.println("❌ Erreur lors du chargement du CSV : " + e.getMessage());
            e.printStackTrace();
        } catch (NumberFormatException e) {
            System.err.println("❌ Erreur de format dans le CSV : " + e.getMessage());
            e.printStackTrace();
        }

        return results;
    }
}

