package com.myjavaworld.jftp;

import com.myjavaworld.ftp.RemoteFile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class RemoteFileComparatorTest {

    private RemoteFile dirApple;
    private RemoteFile dirBanana;
    private RemoteFile fileApple;
    private RemoteFile fileBanana;

    @BeforeEach
    void setUp() {
        dirApple = createMockRemoteFile("apple_dir", true, 0L, 1000000L, "Directory");
        dirBanana = createMockRemoteFile("banana_dir", true, 0L, 2000000L, "Directory");
        fileApple = createMockRemoteFile("apple.txt", false, 100L, 1000000L, "TXT File");
        fileBanana = createMockRemoteFile("banana.csv", false, 200L, 2000000L, "CSV File");
    }

    private RemoteFile createMockRemoteFile(String name, boolean isDirectory, long size,
                                            long lastModified, String type) {
        RemoteFile rf = mock(RemoteFile.class);
        when(rf.getName()).thenReturn(name);
        when(rf.isDirectory()).thenReturn(isDirectory);
        when(rf.getSize()).thenReturn(size);
        when(rf.getLastModified()).thenReturn(lastModified);
        when(rf.getType()).thenReturn(type);
        return rf;
    }

    @Test
    void defaultConstructor_setsCompareByNameAscOrder() {
        RemoteFileComparator comparator = new RemoteFileComparator();

        assertThat(comparator.getCompareBy()).isEqualTo(RemoteFileComparator.COMPARE_BY_NAME);
        assertThat(comparator.getOrder()).isEqualTo(RemoteFileComparator.ASC_ORDER);
    }

    @Test
    void singleArgConstructor_setsCompareByGivenCriteriaAndAscOrder() {
        RemoteFileComparator comparator = new RemoteFileComparator(RemoteFileComparator.COMPARE_BY_SIZE);

        assertThat(comparator.getCompareBy()).isEqualTo(RemoteFileComparator.COMPARE_BY_SIZE);
        assertThat(comparator.getOrder()).isEqualTo(RemoteFileComparator.ASC_ORDER);
    }

    @Nested
    class CompareByNameAsc {

        private RemoteFileComparator comparator;

        @BeforeEach
        void setUp() {
            comparator = new RemoteFileComparator(RemoteFileComparator.COMPARE_BY_NAME, RemoteFileComparator.ASC_ORDER);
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
        void sameFileReturnZero() {
            int result = comparator.compare(fileApple, fileApple);
            assertThat(result).isZero();
        }

        @Test
        void caseInsensitiveComparison() {
            RemoteFile upper = createMockRemoteFile("ALPHA.txt", false, 50L, 1000000L, "TXT File");
            RemoteFile lower = createMockRemoteFile("alpha.txt", false, 50L, 1000000L, "TXT File");

            int result = comparator.compare(upper, lower);
            assertThat(result).isZero();
        }
    }

    @Nested
    class CompareByNameDesc {

        private RemoteFileComparator comparator;

        @BeforeEach
        void setUp() {
            comparator = new RemoteFileComparator(RemoteFileComparator.COMPARE_BY_NAME, RemoteFileComparator.DESC_ORDER);
        }

        @Test
        void dirVsFile_descNegatesRawRetVal() {
            // raw retVal for dir vs file = -1; DESC returns -(-1) = 1
            int result = comparator.compare(dirApple, fileApple);
            assertThat(result).isPositive();
        }

        @Test
        void twoFiles_reversedNameOrdering() {
            // ASC: apple < banana => negative. DESC negates => positive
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
            RemoteFileComparator comparator = new RemoteFileComparator(
                    RemoteFileComparator.COMPARE_BY_SIZE, RemoteFileComparator.ASC_ORDER);

            int result = comparator.compare(dirApple, fileApple);
            assertThat(result).isNegative();
        }

        @Test
        void ascOrder_smallerFileBeforeLargerFile() {
            RemoteFileComparator comparator = new RemoteFileComparator(
                    RemoteFileComparator.COMPARE_BY_SIZE, RemoteFileComparator.ASC_ORDER);

            int result = comparator.compare(fileApple, fileBanana);
            assertThat(result).isNegative();
        }

        @Test
        void ascOrder_largerFileAfterSmallerFile() {
            RemoteFileComparator comparator = new RemoteFileComparator(
                    RemoteFileComparator.COMPARE_BY_SIZE, RemoteFileComparator.ASC_ORDER);

            int result = comparator.compare(fileBanana, fileApple);
            assertThat(result).isPositive();
        }

        @Test
        void ascOrder_equalSize_fallsBackToName() {
            RemoteFile rf1 = createMockRemoteFile("alpha.txt", false, 100L, 1000000L, "TXT File");
            RemoteFile rf2 = createMockRemoteFile("zeta.txt", false, 100L, 1000000L, "TXT File");

            RemoteFileComparator comparator = new RemoteFileComparator(
                    RemoteFileComparator.COMPARE_BY_SIZE, RemoteFileComparator.ASC_ORDER);

            int result = comparator.compare(rf1, rf2);
            assertThat(result).isNegative(); // "alpha" < "zeta"
        }

        @Test
        void descOrder_reversesOrdering() {
            RemoteFileComparator comparator = new RemoteFileComparator(
                    RemoteFileComparator.COMPARE_BY_SIZE, RemoteFileComparator.DESC_ORDER);

            int result = comparator.compare(fileApple, fileBanana);
            assertThat(result).isPositive();
        }
    }

    @Nested
    class CompareByDate {

        @Test
        void ascOrder_directoryBeforeFile() {
            RemoteFileComparator comparator = new RemoteFileComparator(
                    RemoteFileComparator.COMPARE_BY_DATE, RemoteFileComparator.ASC_ORDER);

            int result = comparator.compare(dirApple, fileApple);
            assertThat(result).isNegative();
        }

        @Test
        void ascOrder_olderFileBeforeNewerFile() {
            RemoteFileComparator comparator = new RemoteFileComparator(
                    RemoteFileComparator.COMPARE_BY_DATE, RemoteFileComparator.ASC_ORDER);

            int result = comparator.compare(fileApple, fileBanana);
            assertThat(result).isNegative();
        }

        @Test
        void ascOrder_newerFileAfterOlderFile() {
            RemoteFileComparator comparator = new RemoteFileComparator(
                    RemoteFileComparator.COMPARE_BY_DATE, RemoteFileComparator.ASC_ORDER);

            int result = comparator.compare(fileBanana, fileApple);
            assertThat(result).isPositive();
        }

        @Test
        void ascOrder_sameDate_returnsZero() {
            RemoteFile rf1 = createMockRemoteFile("file1.txt", false, 50L, 5000000L, "TXT File");
            RemoteFile rf2 = createMockRemoteFile("file2.txt", false, 100L, 5000000L, "TXT File");

            RemoteFileComparator comparator = new RemoteFileComparator(
                    RemoteFileComparator.COMPARE_BY_DATE, RemoteFileComparator.ASC_ORDER);

            int result = comparator.compare(rf1, rf2);
            assertThat(result).isZero();
        }

        @Test
        void descOrder_reversesOrdering() {
            RemoteFileComparator comparator = new RemoteFileComparator(
                    RemoteFileComparator.COMPARE_BY_DATE, RemoteFileComparator.DESC_ORDER);

            int result = comparator.compare(fileApple, fileBanana);
            assertThat(result).isPositive();
        }
    }

    @Nested
    class CompareByType {

        @Test
        void ascOrder_directoryBeforeFile() {
            RemoteFileComparator comparator = new RemoteFileComparator(
                    RemoteFileComparator.COMPARE_BY_TYPE, RemoteFileComparator.ASC_ORDER);

            int result = comparator.compare(dirApple, fileApple);
            assertThat(result).isNegative();
        }

        @Test
        void ascOrder_fileBeforeDirectory_reversed() {
            RemoteFileComparator comparator = new RemoteFileComparator(
                    RemoteFileComparator.COMPARE_BY_TYPE, RemoteFileComparator.ASC_ORDER);

            int result = comparator.compare(fileApple, dirApple);
            assertThat(result).isPositive();
        }

        @Test
        void ascOrder_differentTypes_sortedAlphabetically() {
            // fileApple has type "TXT File", fileBanana has type "CSV File"
            // "CSV File" < "TXT File"
            RemoteFileComparator comparator = new RemoteFileComparator(
                    RemoteFileComparator.COMPARE_BY_TYPE, RemoteFileComparator.ASC_ORDER);

            int result = comparator.compare(fileBanana, fileApple);
            assertThat(result).isNegative(); // CSV < TXT
        }

        @Test
        void ascOrder_sameType_fallsBackToName() {
            RemoteFile rf1 = createMockRemoteFile("alpha.txt", false, 50L, 1000000L, "TXT File");
            RemoteFile rf2 = createMockRemoteFile("zeta.txt", false, 100L, 1000000L, "TXT File");

            RemoteFileComparator comparator = new RemoteFileComparator(
                    RemoteFileComparator.COMPARE_BY_TYPE, RemoteFileComparator.ASC_ORDER);

            int result = comparator.compare(rf1, rf2);
            assertThat(result).isNegative(); // "alpha" < "zeta"
        }

        @Test
        void descOrder_reversesOrdering() {
            RemoteFile rf1 = createMockRemoteFile("alpha.txt", false, 50L, 1000000L, "TXT File");
            RemoteFile rf2 = createMockRemoteFile("zeta.txt", false, 100L, 1000000L, "TXT File");

            RemoteFileComparator comparator = new RemoteFileComparator(
                    RemoteFileComparator.COMPARE_BY_TYPE, RemoteFileComparator.DESC_ORDER);

            int result = comparator.compare(rf1, rf2);
            assertThat(result).isPositive();
        }
    }

    @Nested
    class SettersAndGetters {

        @Test
        void setCompareBy_updatesValue() {
            RemoteFileComparator comparator = new RemoteFileComparator();
            comparator.setCompareBy(RemoteFileComparator.COMPARE_BY_DATE);
            assertThat(comparator.getCompareBy()).isEqualTo(RemoteFileComparator.COMPARE_BY_DATE);
        }

        @Test
        void setOrder_updatesValue() {
            RemoteFileComparator comparator = new RemoteFileComparator();
            comparator.setOrder(RemoteFileComparator.DESC_ORDER);
            assertThat(comparator.getOrder()).isEqualTo(RemoteFileComparator.DESC_ORDER);
        }
    }
}
