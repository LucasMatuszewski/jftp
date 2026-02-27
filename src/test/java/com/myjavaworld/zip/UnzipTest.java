package com.myjavaworld.zip;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class UnzipTest {

    @TempDir
    Path tempDir;

    // ---- State guard tests ----

    @Test
    void unzip_beforeOpen_throwsIllegalStateException() throws IOException {
        // Create a valid zip to pass to Unzip constructor
        File zipFile = createSimpleZip("guard.zip", "file.txt", "content");
        Unzip unzip = new Unzip(zipFile);

        assertThatThrownBy(unzip::unzip)
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void close_beforeOpen_throwsIllegalStateException() throws IOException {
        File zipFile = createSimpleZip("guard2.zip", "file.txt", "content");
        Unzip unzip = new Unzip(zipFile);

        assertThatThrownBy(unzip::close)
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void open_whenAlreadyOpen_throwsIllegalStateException() throws IOException {
        File zipFile = createSimpleZip("guard3.zip", "file.txt", "content");
        Unzip unzip = new Unzip(zipFile);
        unzip.open();

        try {
            assertThatThrownBy(unzip::open)
                    .isInstanceOf(IllegalStateException.class);
        } finally {
            unzip.close();
        }
    }

    // ---- Happy path: unzip and verify content ----

    @Test
    void happyPath_unzipSingleFile_contentMatchesOriginal() throws IOException {
        String originalContent = "Hello from the ZIP!";
        File zipFile = createSimpleZip("happy.zip", "greeting.txt", originalContent);

        Path extractDir = tempDir.resolve("extracted");
        Files.createDirectory(extractDir);

        Unzip unzip = new Unzip(zipFile);
        unzip.setTargetDirectory(extractDir.toFile());
        unzip.open();
        unzip.unzip();
        unzip.close();

        Path extractedFile = extractDir.resolve("greeting.txt");
        assertThat(extractedFile).exists();
        assertThat(Files.readString(extractedFile, StandardCharsets.UTF_8))
                .isEqualTo(originalContent);
    }

    // ---- Directory entries preserved in unzip ----

    @Test
    void directoryEntries_preservedInUnzip() throws IOException {
        // Create a zip with a directory and files inside it
        Path subDir = tempDir.resolve("srcdir");
        Files.createDirectory(subDir);
        Files.write(subDir.resolve("inner.txt"), "inner content".getBytes(StandardCharsets.UTF_8));

        File zipFile = tempDir.resolve("withdir.zip").toFile();
        Zip zip = new Zip(zipFile);
        zip.setRelativeTo(tempDir.toFile());
        zip.open();
        zip.addEntry(subDir.toFile());
        zip.close();

        // Unzip to a different directory
        Path extractDir = tempDir.resolve("extracted_dir");
        Files.createDirectory(extractDir);

        Unzip unzip = new Unzip(zipFile);
        unzip.setTargetDirectory(extractDir.toFile());
        unzip.open();
        unzip.unzip();
        unzip.close();

        Path extractedSubDir = extractDir.resolve("srcdir");
        assertThat(extractedSubDir).exists().isDirectory();

        Path extractedFile = extractedSubDir.resolve("inner.txt");
        assertThat(extractedFile).exists();
        assertThat(Files.readString(extractedFile, StandardCharsets.UTF_8))
                .isEqualTo("inner content");
    }

    // ---- setTargetDirectory works ----

    @Test
    void setTargetDirectory_extractsToSpecifiedDirectory() throws IOException {
        File zipFile = createSimpleZip("target.zip", "target_test.txt", "target dir test");

        Path customTarget = tempDir.resolve("custom_target");
        Files.createDirectory(customTarget);

        Unzip unzip = new Unzip(zipFile);
        unzip.setTargetDirectory(customTarget.toFile());

        assertThat(unzip.getTargetDirectory()).isEqualTo(customTarget.toFile());

        unzip.open();
        unzip.unzip();
        unzip.close();

        assertThat(customTarget.resolve("target_test.txt")).exists();
        assertThat(Files.readString(customTarget.resolve("target_test.txt"), StandardCharsets.UTF_8))
                .isEqualTo("target dir test");
    }

    // ---- Roundtrip: create 3 files, Zip them, Unzip to different dir, verify content ----

    @Test
    void roundtrip_threeFiles_contentMatchesOriginals() throws IOException {
        // Create 3 source files
        Path sourceDir = tempDir.resolve("source");
        Files.createDirectory(sourceDir);
        Files.write(sourceDir.resolve("alpha.txt"), "Alpha content".getBytes(StandardCharsets.UTF_8));
        Files.write(sourceDir.resolve("beta.txt"), "Beta content".getBytes(StandardCharsets.UTF_8));
        Files.write(sourceDir.resolve("gamma.txt"), "Gamma content".getBytes(StandardCharsets.UTF_8));

        // Zip them
        File zipFile = tempDir.resolve("roundtrip.zip").toFile();
        Zip zip = new Zip(zipFile);
        zip.setRelativeTo(sourceDir.toFile());
        zip.open();
        zip.addEntry(sourceDir.resolve("alpha.txt").toFile());
        zip.addEntry(sourceDir.resolve("beta.txt").toFile());
        zip.addEntry(sourceDir.resolve("gamma.txt").toFile());
        zip.close();

        // Unzip to a different directory
        Path extractDir = tempDir.resolve("roundtrip_out");
        Files.createDirectory(extractDir);

        Unzip unzip = new Unzip(zipFile);
        unzip.setTargetDirectory(extractDir.toFile());
        unzip.open();
        unzip.unzip();
        unzip.close();

        // Verify content matches originals
        assertThat(Files.readString(extractDir.resolve("alpha.txt"), StandardCharsets.UTF_8))
                .isEqualTo("Alpha content");
        assertThat(Files.readString(extractDir.resolve("beta.txt"), StandardCharsets.UTF_8))
                .isEqualTo("Beta content");
        assertThat(Files.readString(extractDir.resolve("gamma.txt"), StandardCharsets.UTF_8))
                .isEqualTo("Gamma content");
    }

    // ---- Helper: create a simple zip with one file entry ----

    private File createSimpleZip(String zipName, String entryName, String content) throws IOException {
        // Write the source file
        Path sourceFile = tempDir.resolve(entryName);
        Files.write(sourceFile, content.getBytes(StandardCharsets.UTF_8));

        // Create the zip using the Zip class
        File zipFile = tempDir.resolve(zipName).toFile();
        Zip zip = new Zip(zipFile);
        zip.setRelativeTo(tempDir.toFile());
        zip.open();
        zip.addEntry(sourceFile.toFile());
        zip.close();

        // Clean up source file so unzip results are not confused with it
        Files.delete(sourceFile);

        return zipFile;
    }
}
