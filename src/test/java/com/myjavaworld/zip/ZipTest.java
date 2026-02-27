package com.myjavaworld.zip;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.myjavaworld.util.ProgressEvent;
import com.myjavaworld.util.ProgressListener;

class ZipTest {

    @TempDir
    Path tempDir;

    // ---- State guard tests ----

    @Test
    void addEntry_beforeOpen_throwsIllegalStateException() {
        File zipFile = tempDir.resolve("test.zip").toFile();
        Zip zip = new Zip(zipFile);

        File dummyFile = tempDir.resolve("dummy.txt").toFile();

        assertThatThrownBy(() -> zip.addEntry(dummyFile))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void addEntry_afterClose_throwsIllegalStateException() throws IOException {
        File zipFile = tempDir.resolve("test.zip").toFile();
        Zip zip = new Zip(zipFile);
        zip.open();
        zip.close();

        File dummyFile = tempDir.resolve("dummy.txt").toFile();

        assertThatThrownBy(() -> zip.addEntry(dummyFile))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void close_onNeverOpenedZip_doesNotThrow() {
        File zipFile = tempDir.resolve("test.zip").toFile();
        Zip zip = new Zip(zipFile);

        assertThatCode(zip::close).doesNotThrowAnyException();
    }

    // ---- Single file test ----

    @Test
    void singleFile_zippedCorrectly_hasOneEntryWithCorrectContent() throws IOException {
        // Create a temp file with known content
        Path sourceFile = tempDir.resolve("hello.txt");
        Files.write(sourceFile, "Hello World".getBytes(StandardCharsets.UTF_8));

        // Create zip
        File zipFile = tempDir.resolve("single.zip").toFile();
        Zip zip = new Zip(zipFile);
        zip.setRelativeTo(tempDir.toFile());
        zip.open();
        zip.addEntry(sourceFile.toFile());
        zip.close();

        // Verify
        try (ZipFile zf = new ZipFile(zipFile)) {
            List<String> entryNames = collectEntryNames(zf);
            assertThat(entryNames).hasSize(1);
            assertThat(entryNames.get(0)).isEqualTo("hello.txt");

            ZipEntry entry = zf.getEntry("hello.txt");
            assertThat(entry).isNotNull();

            try (InputStream is = zf.getInputStream(entry)) {
                String content = new String(is.readAllBytes(), StandardCharsets.UTF_8);
                assertThat(content).isEqualTo("Hello World");
            }
        }
    }

    // ---- Empty file test ----

    @Test
    void emptyFile_zipped_entryExistsWithSizeZero() throws IOException {
        Path emptyFile = tempDir.resolve("empty.txt");
        Files.createFile(emptyFile);

        File zipFile = tempDir.resolve("empty.zip").toFile();
        Zip zip = new Zip(zipFile);
        zip.setRelativeTo(tempDir.toFile());
        zip.open();
        zip.addEntry(emptyFile.toFile());
        zip.close();

        try (ZipFile zf = new ZipFile(zipFile)) {
            List<String> entryNames = collectEntryNames(zf);
            assertThat(entryNames).hasSize(1);
            assertThat(entryNames.get(0)).isEqualTo("empty.txt");

            ZipEntry entry = zf.getEntry("empty.txt");
            assertThat(entry).isNotNull();
            assertThat(entry.getSize()).isEqualTo(0L);
        }
    }

    // ---- Directory with 2 files ----

    @Test
    void directoryWithTwoFiles_zippedRecursively_hasBothFileEntries() throws IOException {
        // Create a subdirectory with 2 files
        Path subDir = tempDir.resolve("mydir");
        Files.createDirectory(subDir);
        Files.write(subDir.resolve("a.txt"), "AAA".getBytes(StandardCharsets.UTF_8));
        Files.write(subDir.resolve("b.txt"), "BBB".getBytes(StandardCharsets.UTF_8));

        File zipFile = tempDir.resolve("dir.zip").toFile();
        Zip zip = new Zip(zipFile);
        zip.setRelativeTo(tempDir.toFile());
        zip.open();
        zip.addEntry(subDir.toFile());
        zip.close();

        try (ZipFile zf = new ZipFile(zipFile)) {
            List<String> entryNames = collectEntryNames(zf);
            // Should have the directory entry plus 2 file entries
            assertThat(entryNames).contains("mydir/");
            assertThat(entryNames).anyMatch(n -> n.startsWith("mydir/") && n.endsWith("a.txt"));
            assertThat(entryNames).anyMatch(n -> n.startsWith("mydir/") && n.endsWith("b.txt"));
        }
    }

    // ---- setRelativeTo: entries have relative paths ----

    @Test
    void setRelativeTo_entriesHaveRelativePaths() throws IOException {
        Path sourceFile = tempDir.resolve("reltest.txt");
        Files.write(sourceFile, "relative test".getBytes(StandardCharsets.UTF_8));

        File zipFile = tempDir.resolve("relative.zip").toFile();
        Zip zip = new Zip(zipFile);
        zip.setRelativeTo(tempDir.toFile());
        zip.open();
        zip.addEntry(sourceFile.toFile());
        zip.close();

        try (ZipFile zf = new ZipFile(zipFile)) {
            List<String> entryNames = collectEntryNames(zf);
            assertThat(entryNames).hasSize(1);
            // Entry should be just the file name, not an absolute path
            assertThat(entryNames.get(0)).isEqualTo("reltest.txt");
            assertThat(entryNames.get(0)).doesNotStartWith("/");
        }
    }

    // ---- Self-reference: addEntry(the_zip_file_itself) is silently ignored ----

    @Test
    void selfReference_addEntryOfZipItself_isSilentlyIgnored() throws IOException {
        Path sourceFile = tempDir.resolve("data.txt");
        Files.write(sourceFile, "some data".getBytes(StandardCharsets.UTF_8));

        File zipFile = tempDir.resolve("self.zip").toFile();
        Zip zip = new Zip(zipFile);
        zip.setRelativeTo(tempDir.toFile());
        zip.open();
        zip.addEntry(sourceFile.toFile());
        // Add the zip file itself -- should be silently ignored
        zip.addEntry(zipFile);
        zip.close();

        try (ZipFile zf = new ZipFile(zipFile)) {
            List<String> entryNames = collectEntryNames(zf);
            // Should only contain the data.txt entry, not self.zip
            assertThat(entryNames).hasSize(1);
            assertThat(entryNames.get(0)).isEqualTo("data.txt");
        }
    }

    // ---- Progress listener: progressChanged called at least once ----

    @Test
    void progressListener_calledAtLeastOnce_duringZip() throws IOException {
        // Create a file with enough content to trigger progress events
        Path sourceFile = tempDir.resolve("progress.txt");
        byte[] content = new byte[1024];
        java.util.Arrays.fill(content, (byte) 'X');
        Files.write(sourceFile, content);

        File zipFile = tempDir.resolve("progress.zip").toFile();
        Zip zip = new Zip(zipFile);
        zip.setRelativeTo(tempDir.toFile());

        AtomicInteger progressCallCount = new AtomicInteger(0);
        zip.addProgressListener(new ProgressListener() {
            @Override
            public void progressChanged(ProgressEvent evt) {
                progressCallCount.incrementAndGet();
            }
        });

        zip.open();
        zip.addEntry(sourceFile.toFile());
        zip.close();

        assertThat(progressCallCount.get()).isGreaterThanOrEqualTo(1);
    }

    // ---- Helper ----

    private List<String> collectEntryNames(ZipFile zf) {
        List<String> names = new ArrayList<>();
        Enumeration<? extends ZipEntry> entries = zf.entries();
        while (entries.hasMoreElements()) {
            names.add(entries.nextElement().getName());
        }
        return names;
    }
}
