package com.ciq.ui.automation.utils;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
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
 *   <li>If {@code soffice} (or {@code libreoffice}) is found: each oracle
 *       file is converted in place. ~3–6 s per file.</li>
 *   <li>If not found: the refresher attempts to install LibreOffice using
 *       the host's package manager (apt / dnf / pacman / brew / choco /
 *       winget). Progress is streamed to stdout so the user knows the
 *       suite isn't hung. ~1–3 min on a fresh machine.</li>
 *   <li>If the auto-install fails (no package manager, no sudo, network
 *       blocked, etc.): a single block of human-readable instructions
 *       is printed and the suite continues with the previously cached
 *       values — same as before the auto-install support landed.</li>
 *   <li>Opt-out: set {@code -Dskip.libreoffice.install=true} to never
 *       attempt auto-install. Useful for locked-down corp networks or
 *       when the user has decided to manage LibreOffice themselves.</li>
 * </ul>
 */
public final class LibreOfficeRefresher {

    private LibreOfficeRefresher() {}

    /** xlsx files to refresh. Add new entries when more oracle files land. */
    private static final List<String> ORACLE_PATHS = Arrays.asList(
        FrameworkConstants.getDateBlockExcelPath(),
        FrameworkConstants.getLinkingComputationsExcelPath()
    );

    /** Probable binary names; the first one found wins. */
    private static final List<String> SOFFICE_CANDIDATES = Arrays.asList(
        "soffice", "soffice.com", "soffice.exe", "libreoffice"
    );

    /** Fallback install locations checked after PATH (handles Windows/Mac
     *  installs that don't always end up on PATH automatically). */
    private static final List<String> KNOWN_INSTALL_PATHS = Arrays.asList(
        "C:\\Program Files\\LibreOffice\\program\\soffice.exe",
        "C:\\Program Files\\LibreOffice\\program\\soffice.com",
        "C:\\Program Files (x86)\\LibreOffice\\program\\soffice.exe",
        "/Applications/LibreOffice.app/Contents/MacOS/soffice",
        "/usr/bin/soffice",
        "/usr/local/bin/soffice",
        "/snap/bin/libreoffice"
    );

    private static final int REFRESH_TIMEOUT_SECONDS = 60;
    private static final int INSTALL_TIMEOUT_SECONDS = 300;  // 5 min

    public static void refreshAll() {
        String binary = findSoffice();
        if (binary == null) {
            if (skipInstall()) {
                printManualInstructions("auto-install skipped (-Dskip.libreoffice.install=true set)");
                return;
            }
            System.out.println("[LibreOfficeRefresher] soffice not found — attempting auto-install. "
                + "First-time setup may take 1–3 min.");
            binary = attemptInstall();
            if (binary == null) {
                printManualInstructions("auto-install did not produce a usable binary");
                return;
            }
            System.out.println("[LibreOfficeRefresher] installed and ready: " + binary);
        } else {
            System.out.println("[LibreOfficeRefresher] using binary: " + binary);
        }
        for (String path : ORACLE_PATHS) {
            refreshOne(binary, path);
        }
    }

    // ============================ DISCOVERY ============================

    /** Walk PATH then known install locations for the soffice/libreoffice
     *  binary; null if none found. */
    private static String findSoffice() {
        String path = System.getenv("PATH");
        if (path != null) {
            for (String dir : path.split(File.pathSeparator)) {
                for (String name : SOFFICE_CANDIDATES) {
                    File f = Paths.get(dir, name).toFile();
                    if (f.isFile() && f.canExecute()) return f.getAbsolutePath();
                }
            }
        }
        for (String p : KNOWN_INSTALL_PATHS) {
            File f = new File(p);
            if (f.isFile() && f.canExecute()) return f.getAbsolutePath();
        }
        return null;
    }

    private static boolean commandExists(String cmd) {
        String path = System.getenv("PATH");
        if (path == null) return false;
        for (String dir : path.split(File.pathSeparator)) {
            for (String suffix : new String[]{"", ".exe", ".cmd", ".bat"}) {
                File f = new File(dir, cmd + suffix);
                if (f.isFile() && f.canExecute()) return true;
            }
        }
        return false;
    }

    // ============================ AUTO-INSTALL ============================

    private static boolean skipInstall() {
        return "true".equalsIgnoreCase(System.getProperty("skip.libreoffice.install"));
    }

    /** Try to install LibreOffice using the host's package manager.
     *  Returns the resolved binary path on success, null on failure. */
    private static String attemptInstall() {
        String os = System.getProperty("os.name", "").toLowerCase();
        boolean ok;
        if (os.contains("windows")) ok = installWindows();
        else if (os.contains("mac")) ok = installMac();
        else ok = installLinux();
        return ok ? findSoffice() : null;
    }

    private static boolean installLinux() {
        // sudo -n: non-interactive — fails fast if password is required
        // instead of hanging the suite waiting for input.
        if (commandExists("apt-get")) {
            return runInstall(new String[]{"sudo", "-n", "apt-get", "install", "-y", "libreoffice-calc"});
        }
        if (commandExists("dnf")) {
            return runInstall(new String[]{"sudo", "-n", "dnf", "install", "-y", "libreoffice-calc"});
        }
        if (commandExists("pacman")) {
            return runInstall(new String[]{"sudo", "-n", "pacman", "-Sy", "--noconfirm", "libreoffice-fresh"});
        }
        System.out.println("[LibreOfficeRefresher] no supported Linux package manager found "
            + "(tried apt-get, dnf, pacman)");
        return false;
    }

    private static boolean installMac() {
        if (commandExists("brew")) {
            return runInstall(new String[]{"brew", "install", "--cask", "libreoffice"});
        }
        System.out.println("[LibreOfficeRefresher] Homebrew not found; cannot auto-install on Mac. "
            + "Install Homebrew (https://brew.sh) then re-run, or install LibreOffice manually.");
        return false;
    }

    private static boolean installWindows() {
        if (commandExists("choco")) {
            return runInstall(new String[]{"choco", "install", "libreoffice-still",
                "-y", "--no-progress"});
        }
        if (commandExists("winget")) {
            return runInstall(new String[]{"winget", "install", "--id",
                "TheDocumentFoundation.LibreOffice", "-e", "--silent",
                "--accept-package-agreements", "--accept-source-agreements"});
        }
        System.out.println("[LibreOfficeRefresher] Chocolatey / winget not found on PATH. "
            + "Install one of them or install LibreOffice manually from libreoffice.org.");
        return false;
    }

    /** Run an install command, streaming output to stdout, with a 5-min cap. */
    private static boolean runInstall(String[] cmd) {
        System.out.println("[LibreOfficeRefresher] running: " + String.join(" ", cmd));
        try {
            Process p = new ProcessBuilder(cmd).redirectErrorStream(true).start();
            try (BufferedReader r = new BufferedReader(
                    new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = r.readLine()) != null) {
                    System.out.println("[LibreOfficeRefresher] " + line);
                }
            }
            boolean done = p.waitFor(INSTALL_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            if (!done) {
                p.destroyForcibly();
                System.out.println("[LibreOfficeRefresher] install timeout after "
                    + INSTALL_TIMEOUT_SECONDS + "s");
                return false;
            }
            if (p.exitValue() != 0) {
                System.out.println("[LibreOfficeRefresher] install exited " + p.exitValue());
                return false;
            }
            return true;
        } catch (IOException | InterruptedException e) {
            System.out.println("[LibreOfficeRefresher] install error: "
                + e.getClass().getSimpleName() + ": " + e.getMessage());
            if (e instanceof InterruptedException) Thread.currentThread().interrupt();
            return false;
        }
    }

    private static void printManualInstructions(String reason) {
        System.out.println("[LibreOfficeRefresher] " + reason
            + " — falling back to previously cached xlsx values. To enable fresh recalc:");
        System.out.println("  • Ubuntu/Debian:  sudo apt install libreoffice-calc");
        System.out.println("  • Fedora:         sudo dnf install libreoffice-calc");
        System.out.println("  • Mac (brew):     brew install --cask libreoffice");
        System.out.println("  • Windows (choco): choco install libreoffice-still -y");
        System.out.println("  • Windows (winget): winget install -e --id TheDocumentFoundation.LibreOffice");
    }

    // ============================ PER-FILE REFRESH ============================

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
            boolean finished = p.waitFor(REFRESH_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            if (!finished) {
                p.destroyForcibly();
                System.out.println("[LibreOfficeRefresher] timeout refreshing " + src.getName()
                    + " after " + REFRESH_TIMEOUT_SECONDS + "s — keeping previous cached values");
                return;
            }
            if (p.exitValue() != 0) {
                System.out.println("[LibreOfficeRefresher] non-zero exit (" + p.exitValue()
                    + ") refreshing " + src.getName() + " — keeping previous cached values");
                return;
            }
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
}
