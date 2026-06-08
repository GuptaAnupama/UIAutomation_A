package com.ciq.ui.automation.utils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

import com.ciq.ui.automation.constants.FrameworkConstants;

/**
 * Recalculates and re-saves xlsx oracle files at suite start via headless
 * LibreOffice, so the cached formula values consumed by POI at test time
 * are derived from today's TODAY() rather than from whenever the file was
 * last opened in Excel.
 *
 * <p>Why: POI 5.4.1's formula evaluator handles simple WORKDAY.INTL calls
 * but throws on nested patterns like {@code WORKDAY.INTL(...,ABS(...))}
 * which the Date_Block and Linking_Computations xlsx files use heavily.
 * LibreOffice's Calc engine handles the full grammar — we let it do the
 * math once at suite start, write the freshened cached values back to the
 * file, then POI reads those cached values as cheap strings during tests.</p>
 *
 * <h3>Behaviour</h3>
 * <ul>
 *   <li>If {@code soffice} (or {@code libreoffice}) is on PATH: each file
 *       is converted in place. Cached values come from a fresh recalc.</li>
 *   <li>If neither binary is on PATH: logs a single warning and returns —
 *       tests still run, just against whatever the xlsx was last saved
 *       with. Mirrors the historical behaviour, so dev machines without
 *       LibreOffice continue working.</li>
 *   <li>If conversion fails for an individual file: warning, continue with
 *       the others. Never throws.</li>
 * </ul>
 *
 * <h3>Operating cost</h3>
 *
 * Each headless conversion is ~3–6 seconds per file. We refresh two files
 * (Date_Block.xlsx, Linking_Computations.xlsx) so the per-suite overhead
 * is ~10s — paid once per {@code mvn test} invocation, not per test.
 */
public final class LibreOfficeRefresher {

    private LibreOfficeRefresher() {}

    /** xlsx files to refresh. Add new entries when more oracle files land. */
    private static final List<String> ORACLE_PATHS = Arrays.asList(
        FrameworkConstants.getDateBlockExcelPath(),
        FrameworkConstants.getLinkingComputationsExcelPath()
    );

    /** Probable binary names; the first one found on PATH wins. */
    private static final List<String> SOFFICE_CANDIDATES = Arrays.asList(
        "soffice", "libreoffice"
    );

    private static final int TIMEOUT_SECONDS = 60;

    public static void refreshAll() {
        String binary = findSoffice();
        if (binary == null) {
            System.out.println("[LibreOfficeRefresher] soffice / libreoffice not found on PATH — "
                + "xlsx oracle values left as Excel-cached (last save). "
                + "Install LibreOffice to enable fresh recalculation.");
            return;
        }
        System.out.println("[LibreOfficeRefresher] using binary: " + binary);
        for (String path : ORACLE_PATHS) {
            refreshOne(binary, path);
        }
    }

    private static void refreshOne(String binary, String filePath) {
        File src = new File(filePath);
        if (!src.exists()) {
            System.out.println("[LibreOfficeRefresher] file missing, skipping: " + filePath);
            return;
        }
        try {
            Path outDir = Files.createTempDirectory("ciq-xlsx-refresh-");
            ProcessBuilder pb = new ProcessBuilder(
                binary, "--headless", "--calc",
                "--convert-to", "xlsx",
                "--outdir", outDir.toString(),
                src.getAbsolutePath()
            ).redirectErrorStream(true);
            // soffice needs a writable HOME-like dir for its user profile;
            // override to the temp dir so it doesn't poke at the dev's profile.
            pb.environment().put("HOME", outDir.toString());
            Process p = pb.start();
            boolean finished = p.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS);
            if (!finished) {
                p.destroyForcibly();
                System.out.println("[LibreOfficeRefresher] timeout refreshing " + src.getName()
                    + " after " + TIMEOUT_SECONDS + "s — keeping previous cached values");
                return;
            }
            if (p.exitValue() != 0) {
                System.out.println("[LibreOfficeRefresher] non-zero exit (" + p.exitValue()
                    + ") refreshing " + src.getName() + " — keeping previous cached values");
                return;
            }
            // The converted file lands as <outDir>/<basename>.xlsx — copy back over the source.
            Path produced = outDir.resolve(src.getName());
            if (!Files.exists(produced)) {
                System.out.println("[LibreOfficeRefresher] expected output not found: "
                    + produced + " — keeping previous cached values");
                return;
            }
            Files.copy(produced, src.toPath(), StandardCopyOption.REPLACE_EXISTING);
            System.out.println("[LibreOfficeRefresher] refreshed: " + src.getName());
        } catch (IOException | InterruptedException e) {
            System.out.println("[LibreOfficeRefresher] error refreshing " + src.getName()
                + ": " + e.getClass().getSimpleName() + " — keeping previous cached values");
            if (e instanceof InterruptedException) Thread.currentThread().interrupt();
        }
    }

    /** Walk PATH for the first soffice/libreoffice binary; null if none. */
    private static String findSoffice() {
        String path = System.getenv("PATH");
        if (path == null) return null;
        for (String dir : path.split(File.pathSeparator)) {
            for (String name : SOFFICE_CANDIDATES) {
                File f = Paths.get(dir, name).toFile();
                if (f.isFile() && f.canExecute()) return f.getAbsolutePath();
            }
        }
        return null;
    }
}
