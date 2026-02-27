package com.myjavaworld.jftp;

import com.myjavaworld.util.DateFilter;
import com.myjavaworld.util.RegexFilter;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;

class LocalFileFilterTest {

    @TempDir
    Path tempDir;

    private LocalFile createFile(String name) throws IOException {
        Path path = tempDir.resolve(name);
        Files.createFile(path);
        return new LocalFile(path.toFile());
    }

    private LocalFile createDirectory(String name) throws IOException {
        Path path = tempDir.resolve(name);
        Files.createDirectory(path);
        return new LocalFile(path.toFile());
    }

    private LocalFile createHiddenFile(String name) throws IOException {
        Path path = tempDir.resolve(name);
        Files.createFile(path);
        // On Linux, files starting with '.' are hidden
        return new LocalFile(path.toFile());
    }

    private LocalFile createFileWithLastModified(String name, long lastModified) throws IOException {
        Path path = tempDir.resolve(name);
        Files.createFile(path);
        File file = path.toFile();
        file.setLastModified(lastModified);
        return new LocalFile(file);
    }

    @Nested
    class DefaultFilter {

        @Test
        void acceptsAnyVisibleFile() throws IOException {
            LocalFileFilter filter = new LocalFileFilter();
            LocalFile file = createFile("readme.txt");

            assertThat(filter.accept(file)).isTrue();
        }

        @Test
        void acceptsDirectory() throws IOException {
            LocalFileFilter filter = new LocalFileFilter();
            LocalFile dir = createDirectory("subdir");

            assertThat(filter.accept(dir)).isTrue();
        }

        @Test
        void acceptsHiddenFileByDefault() throws IOException {
            LocalFileFilter filter = new LocalFileFilter();
            LocalFile hidden = createHiddenFile(".hidden");

            assertThat(filter.accept(hidden)).isTrue();
        }
    }

    @Nested
    class ShowHiddenFiles {

        @Test
        void rejectsHiddenFileWhenShowHiddenFilesIsFalse() throws IOException {
            LocalFileFilter filter = new LocalFileFilter();
            filter.setShowHiddenFiles(false);
            LocalFile hidden = createHiddenFile(".hidden");

            assertThat(filter.accept(hidden)).isFalse();
        }

        @Test
        void acceptsVisibleFileWhenShowHiddenFilesIsFalse() throws IOException {
            LocalFileFilter filter = new LocalFileFilter();
            filter.setShowHiddenFiles(false);
            LocalFile file = createFile("visible.txt");

            assertThat(filter.accept(file)).isTrue();
        }

        @Test
        void acceptsDirectoryEvenWhenShowHiddenFilesIsFalse() throws IOException {
            LocalFileFilter filter = new LocalFileFilter();
            filter.setShowHiddenFiles(false);
            LocalFile dir = createDirectory("mydir");

            assertThat(filter.accept(dir)).isTrue();
        }
    }

    @Nested
    class RegexFilterTests {

        @Test
        void acceptsFileMatchingRegex() throws IOException {
            RegexFilter regex = new RegexFilter(".*\\.txt", 0);
            LocalFileFilter filter = new LocalFileFilter(regex, null);
            LocalFile file = createFile("notes.txt");

            assertThat(filter.accept(file)).isTrue();
        }

        @Test
        void rejectsFileNotMatchingRegex() throws IOException {
            RegexFilter regex = new RegexFilter(".*\\.txt", 0);
            LocalFileFilter filter = new LocalFileFilter(regex, null);
            LocalFile file = createFile("data.log");

            assertThat(filter.accept(file)).isFalse();
        }

        @Test
        void regexDoesNotApplyToDirectories() throws IOException {
            RegexFilter regex = new RegexFilter(".*\\.txt", 0);
            LocalFileFilter filter = new LocalFileFilter(regex, null);
            LocalFile dir = createDirectory("subdir");

            assertThat(filter.accept(dir)).isTrue();
        }
    }

    @Nested
    class DateFilterTests {

        @Test
        void acceptsFileWithinDateRange() throws IOException {
            long now = System.currentTimeMillis();
            Date start = new Date(now - 86_400_000L); // 1 day ago
            Date end = new Date(now + 86_400_000L);   // 1 day from now
            DateFilter dateFilter = new DateFilter(start, end);

            LocalFileFilter filter = new LocalFileFilter(null, dateFilter);
            LocalFile file = createFileWithLastModified("inrange.txt", now);

            assertThat(filter.accept(file)).isTrue();
        }

        @Test
        void rejectsFileOutsideDateRange() throws IOException {
            long now = System.currentTimeMillis();
            Date start = new Date(now - 86_400_000L * 10); // 10 days ago
            Date end = new Date(now - 86_400_000L * 5);    // 5 days ago
            DateFilter dateFilter = new DateFilter(start, end);

            LocalFileFilter filter = new LocalFileFilter(null, dateFilter);
            LocalFile file = createFileWithLastModified("recent.txt", now);

            assertThat(filter.accept(file)).isFalse();
        }
    }

    @Nested
    class CombinedRegexAndDateFilter {

        @Test
        void rejectsWhenMatchesRegexButNotDate() throws IOException {
            long now = System.currentTimeMillis();
            RegexFilter regex = new RegexFilter(".*\\.txt", 0);
            Date start = new Date(now - 86_400_000L * 10);
            Date end = new Date(now - 86_400_000L * 5);
            DateFilter dateFilter = new DateFilter(start, end);

            LocalFileFilter filter = new LocalFileFilter(regex, dateFilter);
            LocalFile file = createFileWithLastModified("match.txt", now);

            assertThat(filter.accept(file)).isFalse();
        }

        @Test
        void rejectsWhenMatchesDateButNotRegex() throws IOException {
            long now = System.currentTimeMillis();
            RegexFilter regex = new RegexFilter(".*\\.txt", 0);
            Date start = new Date(now - 86_400_000L);
            Date end = new Date(now + 86_400_000L);
            DateFilter dateFilter = new DateFilter(start, end);

            LocalFileFilter filter = new LocalFileFilter(regex, dateFilter);
            LocalFile file = createFileWithLastModified("data.log", now);

            assertThat(filter.accept(file)).isFalse();
        }

        @Test
        void acceptsWhenMatchesBothRegexAndDate() throws IOException {
            long now = System.currentTimeMillis();
            RegexFilter regex = new RegexFilter(".*\\.txt", 0);
            Date start = new Date(now - 86_400_000L);
            Date end = new Date(now + 86_400_000L);
            DateFilter dateFilter = new DateFilter(start, end);

            LocalFileFilter filter = new LocalFileFilter(regex, dateFilter);
            LocalFile file = createFileWithLastModified("notes.txt", now);

            assertThat(filter.accept(file)).isTrue();
        }
    }

    @Nested
    class ExclusionFilter {

        @Test
        void rejectsFileThatWouldNormallyBeAccepted() throws IOException {
            LocalFileFilter filter = new LocalFileFilter(null, null, true, true);
            LocalFile file = createFile("readme.txt");

            assertThat(filter.accept(file)).isFalse();
        }

        @Test
        void acceptsFileThatWouldNormallyBeRejected() throws IOException {
            RegexFilter regex = new RegexFilter(".*\\.txt", 0);
            LocalFileFilter filter = new LocalFileFilter(regex, null, true, true);
            LocalFile file = createFile("data.log");

            assertThat(filter.accept(file)).isTrue();
        }

        @Test
        void acceptsHiddenFileWhenShowHiddenFalseAndExclusionTrue() throws IOException {
            LocalFileFilter filter = new LocalFileFilter(null, null, false, true);
            LocalFile hidden = createHiddenFile(".secret");

            assertThat(filter.accept(hidden)).isTrue();
        }
    }

    @Nested
    class GettersAndSetters {

        @Test
        void regexFilterRoundTrip() {
            LocalFileFilter filter = new LocalFileFilter();
            assertThat(filter.getRegexFilter()).isNull();

            RegexFilter regex = new RegexFilter(".*", 0);
            filter.setRegexFilter(regex);
            assertThat(filter.getRegexFilter()).isSameAs(regex);
        }

        @Test
        void dateFilterRoundTrip() {
            LocalFileFilter filter = new LocalFileFilter();
            assertThat(filter.getDateFilter()).isNull();

            DateFilter dateFilter = new DateFilter(new Date(), null);
            filter.setDateFilter(dateFilter);
            assertThat(filter.getDateFilter()).isSameAs(dateFilter);
        }

        @Test
        void showHiddenFilesRoundTrip() {
            LocalFileFilter filter = new LocalFileFilter();
            assertThat(filter.isShowHiddenFiles()).isTrue();

            filter.setShowHiddenFiles(false);
            assertThat(filter.isShowHiddenFiles()).isFalse();
        }

        @Test
        void exclusionFilterRoundTrip() {
            LocalFileFilter filter = new LocalFileFilter();
            assertThat(filter.isExclusionFilter()).isFalse();

            filter.setExclusionFilter(true);
            assertThat(filter.isExclusionFilter()).isTrue();
        }
    }
}
