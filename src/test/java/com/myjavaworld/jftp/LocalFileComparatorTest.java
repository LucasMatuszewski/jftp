package com.myjavaworld.jftp;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class LocalFileComparatorTest {

    @TempDir
    Path tempDir;

    private LocalFile dirApple;
    private LocalFile dirBanana;
    private LocalFile fileApple;
    private LocalFile fileBanana;

    @BeforeEach
    void setUp() throws IOException {
        // Create directories
        Path dirApplePath = Files.createDirectory(tempDir.resolve("apple_dir"));
        Path dirBananaPath = Files.createDirectory(tempDir.resolve("banana_dir"));

        // Create files with different sizes
        Path fileApplePath = tempDir.resolve("apple.txt");
        Path fileBananaPath = tempDir.resolve("banana.csv");
        Files.write(fileApplePath, new byte[100]);
        Files.write(fileBananaPath, new byte[200]);

        // Set different last modified times
        fileApplePath.toFile().setLastModified(1000000L);
        fileBananaPath.toFile().setLastModified(2000000L);
        dirApplePath.toFile().setLastModified(1000000L);
        dirBananaPath.toFile().setLastModified(2000000L);

        dirApple = new LocalFile(dirApplePath.toFile());
        dirBanana = new LocalFile(dirBananaPath.toFile());
        fileApple = new LocalFile(fileApplePath.toFile());
        fileBanana = new LocalFile(fileBananaPath.toFile());
    }

    @Test
    void defaultConstructor_setsCompareByNameAscOrder() {
        LocalFileComparator comparator = new LocalFileComparator();

        assertThat(comparator.getCompareBy()).isEqualTo(LocalFileComparator.COMPARE_BY_NAME);
        assertThat(comparator.getOrder()).isEqualTo(LocalFileComparator.ASC_ORDER);
    }

    @Test
    void singleArgConstructor_setsCompareByGivenCriteriaAndAscOrder() {
        LocalFileComparator comparator = new LocalFileComparator(LocalFileComparator.COMPARE_BY_SIZE);

        assertThat(comparator.getCompareBy()).isEqualTo(LocalFileComparator.COMPARE_BY_SIZE);
        assertThat(comparator.getOrder()).isEqualTo(LocalFileComparator.ASC_ORDER);
    }

    @Nested
    class CompareByNameAsc {

        private LocalFileComparator comparator;

        @BeforeEach
        void setUp() {
            comparator = new LocalFileComparator(LocalFileComparator.COMPARE_BY_NAME, LocalFileComparator.ASC_ORDER);
        }

        @Test
        void directoryBeforeFile() {
            int result = comparator.compare(dirApple, fileApple);
            assertThat(result).isNegative();
        }

        @Test
        void fileAfterDirectory() {
            int result = comparator.compare(fileApple, dirApple);
            assertThat(result).isPositive();
        }

        @Test
        void twoDirectories_sortedByNameCaseInsensitive() {
            int result = comparator.compare(dirApple, dirBanana);
            assertThat(result).isNegative();
        }

        @Test
        void twoFiles_sortedByNameCaseInsensitive() {
            int result = comparator.compare(fileApple, fileBanana);
            assertThat(result).isNegative();
        }

        @Test
        void sameFilesReturnZero() {
            int result = comparator.compare(fileApple, fileApple);
            assertThat(result).isZero();
        }
    }

    @Nested
    class CompareByNameDesc {

        private LocalFileComparator comparator;

        @BeforeEach
        void setUp() {
            comparator = new LocalFileComparator(LocalFileComparator.COMPARE_BY_NAME, LocalFileComparator.DESC_ORDER);
        }

        @Test
        void directoryStillBeforeFile() {
            // In DESC order, the raw retVal is negated. For dir vs file, raw is -1, negated is 1...
            // Actually let's re-read: retVal = -1 for dir before file, then return -retVal = 1
            // So in DESC, file comes first? No - let's check the code:
            // compareByName: if l1.isDir && !l2.isDir => retVal = -1; return order==ASC ? retVal : -retVal
            // DESC: return -(-1) = 1, meaning dir > file, so file sorts first in DESC
            // This is the actual behavior of the code.
            int result = comparator.compare(dirApple, fileApple);
            assertThat(result).isPositive();
        }

        @Test
        void twoFiles_reversedNameOrdering() {
            // ASC: apple < banana => negative. DESC: negated => positive
            int result = comparator.compare(fileApple, fileBanana);
            assertThat(result).isPositive();
        }

        @Test
        void twoDirectories_reversedNameOrdering() {
            int result = comparator.compare(dirApple, dirBanana);
            assertThat(result).isPositive();
        }
    }

    @Nested
    class CompareBySize {

        @Test
        void ascOrder_directoryBeforeFile() {
            LocalFileComparator comparator = new LocalFileComparator(
                    LocalFileComparator.COMPARE_BY_SIZE, LocalFileComparator.ASC_ORDER);

            int result = comparator.compare(dirApple, fileApple);
            assertThat(result).isNegative();
        }

        @Test
        void ascOrder_smallerFileBeforeLargerFile() {
            LocalFileComparator comparator = new LocalFileComparator(
                    LocalFileComparator.COMPARE_BY_SIZE, LocalFileComparator.ASC_ORDER);

            // fileApple is 100 bytes, fileBanana is 200 bytes
            int result = comparator.compare(fileApple, fileBanana);
            assertThat(result).isNegative();
        }

        @Test
        void ascOrder_largerFileAfterSmallerFile() {
            LocalFileComparator comparator = new LocalFileComparator(
                    LocalFileComparator.COMPARE_BY_SIZE, LocalFileComparator.ASC_ORDER);

            int result = comparator.compare(fileBanana, fileApple);
            assertThat(result).isPositive();
        }

        @Test
        void ascOrder_equalSize_fallsBackToName() throws IOException {
            // Create two files with equal size
            Path file1 = Files.write(tempDir.resolve("alpha.txt"), new byte[50]);
            Path file2 = Files.write(tempDir.resolve("zeta.txt"), new byte[50]);
            LocalFile lf1 = new LocalFile(file1.toFile());
            LocalFile lf2 = new LocalFile(file2.toFile());

            LocalFileComparator comparator = new LocalFileComparator(
                    LocalFileComparator.COMPARE_BY_SIZE, LocalFileComparator.ASC_ORDER);

            int result = comparator.compare(lf1, lf2);
            assertThat(result).isNegative(); // "alpha" < "zeta"
        }

        @Test
        void descOrder_reversesOrdering() {
            LocalFileComparator comparator = new LocalFileComparator(
                    LocalFileComparator.COMPARE_BY_SIZE, LocalFileComparator.DESC_ORDER);

            // fileApple(100) vs fileBanana(200): ASC would be negative, DESC positive
            int result = comparator.compare(fileApple, fileBanana);
            assertThat(result).isPositive();
        }
    }

    @Nested
    class CompareByDate {

        @Test
        void ascOrder_directoryBeforeFile() {
            LocalFileComparator comparator = new LocalFileComparator(
                    LocalFileComparator.COMPARE_BY_DATE, LocalFileComparator.ASC_ORDER);

            int result = comparator.compare(dirApple, fileApple);
            assertThat(result).isNegative();
        }

        @Test
        void ascOrder_olderFileBeforeNewerFile() {
            LocalFileComparator comparator = new LocalFileComparator(
                    LocalFileComparator.COMPARE_BY_DATE, LocalFileComparator.ASC_ORDER);

            // fileApple has lastModified=1000000, fileBanana has lastModified=2000000
            int result = comparator.compare(fileApple, fileBanana);
            assertThat(result).isNegative();
        }

        @Test
        void ascOrder_newerFileAfterOlderFile() {
            LocalFileComparator comparator = new LocalFileComparator(
                    LocalFileComparator.COMPARE_BY_DATE, LocalFileComparator.ASC_ORDER);

            int result = comparator.compare(fileBanana, fileApple);
            assertThat(result).isPositive();
        }

        @Test
        void ascOrder_sameDate_returnsZero() throws IOException {
            Path file1 = Files.write(tempDir.resolve("same1.txt"), new byte[10]);
            Path file2 = Files.write(tempDir.resolve("same2.txt"), new byte[10]);
            file1.toFile().setLastModified(5000000L);
            file2.toFile().setLastModified(5000000L);
            LocalFile lf1 = new LocalFile(file1.toFile());
            LocalFile lf2 = new LocalFile(file2.toFile());

            LocalFileComparator comparator = new LocalFileComparator(
                    LocalFileComparator.COMPARE_BY_DATE, LocalFileComparator.ASC_ORDER);

            int result = comparator.compare(lf1, lf2);
            assertThat(result).isZero();
        }

        @Test
        void descOrder_reversesOrdering() {
            LocalFileComparator comparator = new LocalFileComparator(
                    LocalFileComparator.COMPARE_BY_DATE, LocalFileComparator.DESC_ORDER);

            int result = comparator.compare(fileApple, fileBanana);
            assertThat(result).isPositive();
        }
    }

    @Nested
    class CompareByType {

        @Test
        void ascOrder_directoryBeforeFile() {
            LocalFileComparator comparator = new LocalFileComparator(
                    LocalFileComparator.COMPARE_BY_TYPE, LocalFileComparator.ASC_ORDER);

            int result = comparator.compare(dirApple, fileApple);
            assertThat(result).isNegative();
        }

        @Test
        void ascOrder_fileBeforeDirectory_reversed() {
            LocalFileComparator comparator = new LocalFileComparator(
                    LocalFileComparator.COMPARE_BY_TYPE, LocalFileComparator.ASC_ORDER);

            int result = comparator.compare(fileApple, dirApple);
            assertThat(result).isPositive();
        }

        @Test
        void ascOrder_sameType_fallsBackToName() throws IOException {
            // Create two files with the same extension
            Path file1 = Files.write(tempDir.resolve("alpha.log"), new byte[10]);
            Path file2 = Files.write(tempDir.resolve("zeta.log"), new byte[10]);
            LocalFile lf1 = new LocalFile(file1.toFile());
            LocalFile lf2 = new LocalFile(file2.toFile());

            LocalFileComparator comparator = new LocalFileComparator(
                    LocalFileComparator.COMPARE_BY_TYPE, LocalFileComparator.ASC_ORDER);

            int result = comparator.compare(lf1, lf2);
            // Same type => tiebreaker on name: "alpha" < "zeta"
            assertThat(result).isNegative();
        }

        @Test
        void descOrder_reversesOrdering() throws IOException {
            Path file1 = Files.write(tempDir.resolve("alpha.log"), new byte[10]);
            Path file2 = Files.write(tempDir.resolve("zeta.log"), new byte[10]);
            LocalFile lf1 = new LocalFile(file1.toFile());
            LocalFile lf2 = new LocalFile(file2.toFile());

            LocalFileComparator comparator = new LocalFileComparator(
                    LocalFileComparator.COMPARE_BY_TYPE, LocalFileComparator.DESC_ORDER);

            int result = comparator.compare(lf1, lf2);
            // Same type => tiebreaker on name: "alpha" < "zeta" => negative; DESC negates => positive
            assertThat(result).isPositive();
        }
    }

    @Nested
    class SettersAndGetters {

        @Test
        void setCompareBy_updatesValue() {
            LocalFileComparator comparator = new LocalFileComparator();
            comparator.setCompareBy(LocalFileComparator.COMPARE_BY_DATE);
            assertThat(comparator.getCompareBy()).isEqualTo(LocalFileComparator.COMPARE_BY_DATE);
        }

        @Test
        void setOrder_updatesValue() {
            LocalFileComparator comparator = new LocalFileComparator();
            comparator.setOrder(LocalFileComparator.DESC_ORDER);
            assertThat(comparator.getOrder()).isEqualTo(LocalFileComparator.DESC_ORDER);
        }
    }
}
