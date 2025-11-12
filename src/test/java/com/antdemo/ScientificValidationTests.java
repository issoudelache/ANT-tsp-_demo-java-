package com.antdemo;

import com.antdemo.model.benchmark.ParamLock;
import com.antdemo.model.benchmark.ScientificBenchmarkSuite;
import com.antdemo.model.types.RunConfig;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests de validation scientifique pour garantir qu'une seule variable varie par série.
 */
public class ScientificValidationTests {

    @Test
    public void testParamLock_DetectsMultipleVariations() {
        // Créer une liste de configs où DEUX paramètres varient (alpha et beta)
        List<RunConfig> configs = new ArrayList<>();
        configs.add(new RunConfig(100, 100, 300, 1.0, 5.0, 0.5, 100.0, 42));
        configs.add(new RunConfig(100, 100, 300, 2.0, 7.0, 0.5, 100.0, 42));  // alpha ET beta varient!

        // ParamLock doit détecter cette violation
        ParamLock.Locks locks = ParamLock.Locks.ofConstants(
                null, 5.0, 0.5, 100.0, 300, 100, 100, null, 42L
        );

        assertThrows(IllegalStateException.class, () ->
                ParamLock.assertIsolated("TEST", "alpha", configs, locks),
                "ParamLock devrait détecter que beta varie aussi"
        );
    }

    @Test
    public void testParamLock_AcceptsSingleVariation() {
        // Créer une liste où SEUL alpha varie
        List<RunConfig> configs = new ArrayList<>();
        configs.add(new RunConfig(100, 100, 300, 1.0, 5.0, 0.5, 100.0, 42));
        configs.add(new RunConfig(100, 100, 300, 2.0, 5.0, 0.5, 100.0, 42));
        configs.add(new RunConfig(100, 100, 300, 3.0, 5.0, 0.5, 100.0, 42));

        ParamLock.Locks locks = ParamLock.Locks.ofConstants(
                null, 5.0, 0.5, 100.0, 300, 100, 100, null, 42L
        );

        // Ne doit PAS lever d'exception
        assertDoesNotThrow(() ->
                ParamLock.assertIsolated("TEST", "alpha", configs, locks)
        );
    }

    @Test
    public void testSerieNVilles_FixedM_OnlyNVaries() {
        // Mode fixed_m : m doit rester constant = 100
        List<RunConfig> configs = ScientificBenchmarkSuite.buildSerieNVilles(true, 100);

        assertFalse(configs.isEmpty(), "La série doit générer des configs");

        // Vérifier que m est constant = 100
        for (RunConfig config : configs) {
            assertEquals(100, config.m(), "m devrait être constant = 100");
        }

        // Vérifier que n varie
        long uniqueN = configs.stream().map(RunConfig::n).distinct().count();
        assertTrue(uniqueN > 1, "n devrait varier (plusieurs valeurs uniques)");

        // Vérifier que les autres paramètres sont constants
        assertEquals(1, configs.stream().map(RunConfig::alpha).distinct().count(), "alpha devrait être constant");
        assertEquals(1, configs.stream().map(RunConfig::beta).distinct().count(), "beta devrait être constant");
        assertEquals(1, configs.stream().map(RunConfig::p).distinct().count(), "p devrait être constant");
        assertEquals(1, configs.stream().map(RunConfig::Q).distinct().count(), "Q devrait être constant");
        assertEquals(1, configs.stream().map(RunConfig::cycles).distinct().count(), "cycles devrait être constant");
    }

    @Test
    public void testSerieNVilles_RatioMode_NAndMVaryTogether() {
        // Mode ratio : m = n
        List<RunConfig> configs = ScientificBenchmarkSuite.buildSerieNVilles(false, 100);

        assertFalse(configs.isEmpty(), "La série doit générer des configs");

        // Vérifier que m = n pour tous
        for (RunConfig config : configs) {
            assertEquals(config.n(), config.m(), "m devrait être égal à n (ratio 1:1)");
        }

        // Vérifier que n varie
        long uniqueN = configs.stream().map(RunConfig::n).distinct().count();
        assertTrue(uniqueN > 1, "n devrait varier");
    }

    @Test
    public void testSerieMFourmis_OnlyMVaries() {
        List<RunConfig> configs = ScientificBenchmarkSuite.buildSerieMFourmis();

        assertFalse(configs.isEmpty(), "La série doit générer des configs");

        // Vérifier que n est constant
        assertEquals(1, configs.stream().map(RunConfig::n).distinct().count(), "n devrait être constant");
        assertEquals(300, configs.get(0).n(), "n devrait être 300");

        // Vérifier que m varie
        long uniqueM = configs.stream().map(RunConfig::m).distinct().count();
        assertTrue(uniqueM > 1, "m devrait varier");

        // Vérifier que les autres paramètres sont constants
        assertEquals(1, configs.stream().map(RunConfig::alpha).distinct().count(), "alpha devrait être constant");
        assertEquals(1, configs.stream().map(RunConfig::beta).distinct().count(), "beta devrait être constant");
        assertEquals(1, configs.stream().map(RunConfig::p).distinct().count(), "p devrait être constant");
        assertEquals(1, configs.stream().map(RunConfig::Q).distinct().count(), "Q devrait être constant");
        assertEquals(1, configs.stream().map(RunConfig::cycles).distinct().count(), "cycles devrait être constant");
    }

    @Test
    public void testSerieCycles_OnlyCyclesVaries() {
        List<RunConfig> configs = ScientificBenchmarkSuite.buildSerieCycles();

        assertFalse(configs.isEmpty(), "La série doit générer des configs");

        // Vérifier que n et m sont constants
        assertEquals(1, configs.stream().map(RunConfig::n).distinct().count(), "n devrait être constant");
        assertEquals(1, configs.stream().map(RunConfig::m).distinct().count(), "m devrait être constant");

        // Vérifier que cycles varie
        long uniqueCycles = configs.stream().map(RunConfig::cycles).distinct().count();
        assertTrue(uniqueCycles > 1, "cycles devrait varier");

        // Vérifier que les autres paramètres sont constants
        assertEquals(1, configs.stream().map(RunConfig::alpha).distinct().count(), "alpha devrait être constant");
        assertEquals(1, configs.stream().map(RunConfig::beta).distinct().count(), "beta devrait être constant");
        assertEquals(1, configs.stream().map(RunConfig::p).distinct().count(), "p devrait être constant");
        assertEquals(1, configs.stream().map(RunConfig::Q).distinct().count(), "Q devrait être constant");
    }

    @Test
    public void testSerieAlpha_OnlyAlphaVaries() {
        List<RunConfig> configs = ScientificBenchmarkSuite.buildSerieAlpha();

        assertFalse(configs.isEmpty(), "La série doit générer des configs");

        // Vérifier que alpha varie
        long uniqueAlpha = configs.stream().map(RunConfig::alpha).distinct().count();
        assertTrue(uniqueAlpha > 1, "alpha devrait varier");

        // Vérifier que les autres paramètres sont constants
        assertEquals(1, configs.stream().map(RunConfig::n).distinct().count(), "n devrait être constant");
        assertEquals(1, configs.stream().map(RunConfig::m).distinct().count(), "m devrait être constant");
        assertEquals(1, configs.stream().map(RunConfig::beta).distinct().count(), "beta devrait être constant");
        assertEquals(1, configs.stream().map(RunConfig::p).distinct().count(), "p devrait être constant");
        assertEquals(1, configs.stream().map(RunConfig::Q).distinct().count(), "Q devrait être constant");
        assertEquals(1, configs.stream().map(RunConfig::cycles).distinct().count(), "cycles devrait être constant");
    }

    @Test
    public void testSerieBeta_OnlyBetaVaries() {
        List<RunConfig> configs = ScientificBenchmarkSuite.buildSerieBeta();

        assertFalse(configs.isEmpty(), "La série doit générer des configs");

        // Vérifier que beta varie
        long uniqueBeta = configs.stream().map(RunConfig::beta).distinct().count();
        assertTrue(uniqueBeta > 1, "beta devrait varier");

        // Vérifier que les autres paramètres sont constants
        assertEquals(1, configs.stream().map(RunConfig::n).distinct().count(), "n devrait être constant");
        assertEquals(1, configs.stream().map(RunConfig::m).distinct().count(), "m devrait être constant");
        assertEquals(1, configs.stream().map(RunConfig::alpha).distinct().count(), "alpha devrait être constant");
        assertEquals(1, configs.stream().map(RunConfig::p).distinct().count(), "p devrait être constant");
        assertEquals(1, configs.stream().map(RunConfig::Q).distinct().count(), "Q devrait être constant");
        assertEquals(1, configs.stream().map(RunConfig::cycles).distinct().count(), "cycles devrait être constant");
    }

    @Test
    public void testSeriePersistance_OnlyPVaries() {
        List<RunConfig> configs = ScientificBenchmarkSuite.buildSeriePersistance();

        assertFalse(configs.isEmpty(), "La série doit générer des configs");

        // Vérifier que p varie
        long uniqueP = configs.stream().map(RunConfig::p).distinct().count();
        assertTrue(uniqueP > 1, "p devrait varier");

        // Vérifier que les autres paramètres sont constants
        assertEquals(1, configs.stream().map(RunConfig::n).distinct().count(), "n devrait être constant");
        assertEquals(1, configs.stream().map(RunConfig::m).distinct().count(), "m devrait être constant");
        assertEquals(1, configs.stream().map(RunConfig::alpha).distinct().count(), "alpha devrait être constant");
        assertEquals(1, configs.stream().map(RunConfig::beta).distinct().count(), "beta devrait être constant");
        assertEquals(1, configs.stream().map(RunConfig::Q).distinct().count(), "Q devrait être constant");
        assertEquals(1, configs.stream().map(RunConfig::cycles).distinct().count(), "cycles devrait être constant");
    }

    @Test
    public void testSerieRatio_OnlyRatioVaries() {
        List<RunConfig> configs = ScientificBenchmarkSuite.buildSerieRatio();

        assertFalse(configs.isEmpty(), "La série doit générer des configs");

        // Vérifier que n est constant
        assertEquals(1, configs.stream().map(RunConfig::n).distinct().count(), "n devrait être constant");

        // Vérifier que le ratio varie (m/n)
        long uniqueRatio = configs.stream()
                .map(c -> (double) c.m() / c.n())
                .distinct()
                .count();
        assertTrue(uniqueRatio > 1, "ratio m/n devrait varier");

        // Vérifier que les autres paramètres sont constants
        assertEquals(1, configs.stream().map(RunConfig::alpha).distinct().count(), "alpha devrait être constant");
        assertEquals(1, configs.stream().map(RunConfig::beta).distinct().count(), "beta devrait être constant");
        assertEquals(1, configs.stream().map(RunConfig::p).distinct().count(), "p devrait être constant");
        assertEquals(1, configs.stream().map(RunConfig::Q).distinct().count(), "Q devrait être constant");
        assertEquals(1, configs.stream().map(RunConfig::cycles).distinct().count(), "cycles devrait être constant");
    }

    @Test
    public void testSerieReproductibilite_OnlySeedVaries() {
        List<RunConfig> configs = ScientificBenchmarkSuite.buildSerieReproductibilite();

        assertFalse(configs.isEmpty(), "La série doit générer des configs");

        // Vérifier que seed varie
        long uniqueSeed = configs.stream().map(RunConfig::seed).distinct().count();
        assertTrue(uniqueSeed > 1, "seed devrait varier");

        // Vérifier que TOUS les autres paramètres sont constants
        assertEquals(1, configs.stream().map(RunConfig::n).distinct().count(), "n devrait être constant");
        assertEquals(1, configs.stream().map(RunConfig::m).distinct().count(), "m devrait être constant");
        assertEquals(1, configs.stream().map(RunConfig::alpha).distinct().count(), "alpha devrait être constant");
        assertEquals(1, configs.stream().map(RunConfig::beta).distinct().count(), "beta devrait être constant");
        assertEquals(1, configs.stream().map(RunConfig::p).distinct().count(), "p devrait être constant");
        assertEquals(1, configs.stream().map(RunConfig::Q).distinct().count(), "Q devrait être constant");
        assertEquals(1, configs.stream().map(RunConfig::cycles).distinct().count(), "cycles devrait être constant");
    }
}

