package com.myjavaworld.jftp;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.myjavaworld.util.Filter;

class LocalFileTest {

    @TempDir
    Path tempDir;

    // ---------------------------------------------------------------
    // Extension detection
    // ---------------------------------------------------------------

    @Nested
    class ExtensionDetection {

        @Test
        void regularExtension_txt() throws IOException {
            File f = tempDir.resolve("document.txt").toFile();
            f.createNewFile();
            LocalFile lf = new LocalFile(f);
            assertThat(lf.getExtension()).isEqualTo("TXT");
        }

        @Test
        void doubleExtension_tarGz() throws IOException {
            File f = tempDir.resolve("archive.tar.gz").toFile();
            f.createNewFile();
            LocalFile lf = new LocalFile(f);
            assertThat(lf.getExtension()).isEqualTo("GZ");
        }

        @Test
        void noExtension() throws IOException {
            File f = tempDir.resolve("README").toFile();
            f.createNewFile();
            LocalFile lf = new LocalFile(f);
            assertThat(lf.getExtension()).isEmpty();
        }

        @Test
        void dotAtEnd() throws IOException {
            File f = tempDir.resolve("file.").toFile();
            f.createNewFile();
            LocalFile lf = new LocalFile(f);
            // lastIndexOf(".") == name.length()-1, so extension = ""
            assertThat(lf.getExtension()).isEmpty();
        }

        @Test
        void dotPrefix_hidden() throws IOException {
            // ".hidden": lastIndexOf(".")=0, 0 != length-1(6),
            // so extension = "hidden".substring(1).toUpperCase() = "HIDDEN"
            File f = tempDir.resolve(".hidden").toFile();
            f.createNewFile();
            LocalFile lf = new LocalFile(f);
            assertThat(lf.getExtension()).isEqualTo("HIDDEN");
        }

        @Test
        void uppercaseExtension_PDF() throws IOException {
            File f = tempDir.resolve("file.PDF").toFile();
            f.createNewFile();
            LocalFile lf = new LocalFile(f);
            assertThat(lf.getExtension()).isEqualTo("PDF");
        }

        @Test
        void directory_extensionIsNull() {
            File d = tempDir.resolve("subdir").toFile();
            d.mkdir();
            LocalFile lf = new LocalFile(d);
            assertThat(lf.getExtension()).isNull();
        }
    }

    // ---------------------------------------------------------------
    // File vs directory
    // ---------------------------------------------------------------

    @Nested
    class FileVsDirectory {

        @Test
        void regularFile() throws IOException {
            File f = tempDir.resolve("regular.txt").toFile();
            f.createNewFile();
            LocalFile lf = new LocalFile(f);
            assertThat(lf.isFile()).isTrue();
            assertThat(lf.isDirectory()).isFalse();
        }

        @Test
        void directory() {
            File d = tempDir.resolve("mydir").toFile();
            d.mkdir();
            LocalFile lf = new LocalFile(d);
            assertThat(lf.isDirectory()).isTrue();
            assertThat(lf.isFile()).isFalse();
        }
    }

    // ---------------------------------------------------------------
    // Size
    // ---------------------------------------------------------------

    @Nested
    class Size {

        @Test
        void emptyFile_sizeIsZero() throws IOException {
            File f = tempDir.resolve("empty.txt").toFile();
            f.createNewFile();
            LocalFile lf = new LocalFile(f);
            assertThat(lf.getSize()).isZero();
        }

        @Test
        void fileWith100Bytes() throws IOException {
            File f = tempDir.resolve("hundred.bin").toFile();
            try (FileOutputStream fos = new FileOutputStream(f)) {
                fos.write(new byte[100]);
            }
            LocalFile lf = new LocalFile(f);
            assertThat(lf.getSize()).isEqualTo(100L);
        }
    }

    // ---------------------------------------------------------------
    // Last modified
    // ---------------------------------------------------------------

    @Test
    void lastModified_isPositive() throws IOException {
        File f = tempDir.resolve("timestamped.txt").toFile();
        f.createNewFile();
        LocalFile lf = new LocalFile(f);
        assertThat(lf.getLastModified()).isGreaterThan(0L);
    }

    // ---------------------------------------------------------------
    // exists()
    // ---------------------------------------------------------------

    @Nested
    class Exists {

        @Test
        void existingFile_returnsTrue() throws IOException {
            File f = tempDir.resolve("exists.txt").toFile();
            f.createNewFile();
            LocalFile lf = new LocalFile(f);
            assertThat(lf.exists()).isTrue();
        }

        @Test
        void nonExistentPath_returnsFalse() {
            File f = new File("/nonexistent/path/xyz");
            LocalFile lf = new LocalFile(f);
            assertThat(lf.exists()).isFalse();
        }
    }

    // ---------------------------------------------------------------
    // getName(), getAbsolutePath(), toString()
    // ---------------------------------------------------------------

    @Nested
    class NamePathToString {

        @Test
        void getName_returnsFileName() throws IOException {
            File f = tempDir.resolve("myfile.dat").toFile();
            f.createNewFile();
            LocalFile lf = new LocalFile(f);
            assertThat(lf.getName()).isEqualTo("myfile.dat");
        }

        @Test
        void getAbsolutePath_matchesFile() throws IOException {
            File f = tempDir.resolve("abs.txt").toFile();
            f.createNewFile();
            LocalFile lf = new LocalFile(f);
            assertThat(lf.getAbsolutePath()).isEqualTo(f.getAbsolutePath());
        }

        @Test
        void toString_returnsAbsolutePath() throws IOException {
            File f = tempDir.resolve("str.txt").toFile();
            f.createNewFile();
            LocalFile lf = new LocalFile(f);
            assertThat(lf.toString()).isEqualTo(f.getAbsolutePath());
        }
    }

    // ---------------------------------------------------------------
    // getParent()
    // ---------------------------------------------------------------

    @Test
    void getParent_fileInTempDir() throws IOException {
        File f = tempDir.resolve("child.txt").toFile();
        f.createNewFile();
        LocalFile lf = new LocalFile(f);
        LocalFile parent = lf.getParent();
        // fsv.getParentDirectory may return the canonical parent
        assertThat(parent).isNotNull();
        assertThat(parent.getAbsolutePath())
                .isEqualTo(tempDir.toFile().getAbsolutePath());
    }

    // ---------------------------------------------------------------
    // list() - directory listing
    // ---------------------------------------------------------------

    @Nested
    class ListDirectory {

        @Test
        void directoryWith3Files() throws IOException {
            File dir = tempDir.resolve("listdir").toFile();
            dir.mkdir();
            new File(dir, "a.txt").createNewFile();
            new File(dir, "b.txt").createNewFile();
            new File(dir, "c.txt").createNewFile();

            LocalFile lf = new LocalFile(dir);
            LocalFile[] children = lf.list();
            assertThat(children).hasSize(3);
        }

        @Test
        void emptyDirectory() {
            File dir = tempDir.resolve("emptydir").toFile();
            dir.mkdir();
            LocalFile lf = new LocalFile(dir);
            LocalFile[] children = lf.list();
            // FileSystemView.getFiles on an empty dir returns an empty array
            assertThat(children).isNotNull().isEmpty();
        }
    }

    // ---------------------------------------------------------------
    // list(Filter)
    // ---------------------------------------------------------------

    @Nested
    class ListWithFilter {

        @Test
        void acceptAll_sameAsList() throws IOException {
            File dir = tempDir.resolve("filterdir").toFile();
            dir.mkdir();
            new File(dir, "x.txt").createNewFile();
            new File(dir, "y.txt").createNewFile();

            LocalFile lf = new LocalFile(dir);
            Filter acceptAll = new Filter() {
                @Override
                public boolean accept(Object obj) {
                    return true;
                }
            };
            LocalFile[] filtered = lf.list(acceptAll);
            LocalFile[] unfiltered = lf.list();
            assertThat(filtered).hasSameSizeAs(unfiltered);
        }

        @Test
        void acceptNone_returnsEmpty() throws IOException {
            File dir = tempDir.resolve("filterdir2").toFile();
            dir.mkdir();
            new File(dir, "a.txt").createNewFile();
            new File(dir, "b.txt").createNewFile();

            LocalFile lf = new LocalFile(dir);
            Filter rejectAll = new Filter() {
                @Override
                public boolean accept(Object obj) {
                    return false;
                }
            };
            LocalFile[] filtered = lf.list(rejectAll);
            assertThat(filtered).isEmpty();
        }
    }

    // ---------------------------------------------------------------
    // listRoots()
    // ---------------------------------------------------------------

    @Test
    void listRoots_isNotNullAndHasAtLeast1Element() {
        LocalFile[] roots = LocalFile.listRoots();
        assertThat(roots).isNotNull().hasSizeGreaterThanOrEqualTo(1);
    }

    // ---------------------------------------------------------------
    // equals()
    // ---------------------------------------------------------------

    @Nested
    class Equals {

        @Test
        void samePath_returnsTrue() throws IOException {
            File f = tempDir.resolve("eq.txt").toFile();
            f.createNewFile();
            LocalFile lf1 = new LocalFile(f);
            LocalFile lf2 = new LocalFile(f);
            assertThat(lf1.equals(lf2)).isTrue();
        }

        @Test
        void differentPath_returnsFalse() throws IOException {
            File f1 = tempDir.resolve("one.txt").toFile();
            File f2 = tempDir.resolve("two.txt").toFile();
            f1.createNewFile();
            f2.createNewFile();
            LocalFile lf1 = new LocalFile(f1);
            LocalFile lf2 = new LocalFile(f2);
            assertThat(lf1.equals(lf2)).isFalse();
        }

        @Test
        void null_returnsFalse() throws IOException {
            File f = tempDir.resolve("nn.txt").toFile();
            f.createNewFile();
            LocalFile lf = new LocalFile(f);
            assertThat(lf.equals(null)).isFalse();
        }
    }

    // ---------------------------------------------------------------
    // compareTo()
    // ---------------------------------------------------------------

    @Test
    void compareTo_caseInsensitive() throws IOException {
        File f1 = tempDir.resolve("apple").toFile();
        File f2 = tempDir.resolve("Banana").toFile();
        f1.createNewFile();
        f2.createNewFile();
        LocalFile lf1 = new LocalFile(f1);
        LocalFile lf2 = new LocalFile(f2);
        // "APPLE".compareTo("BANANA") < 0
        assertThat(lf1.compareTo(lf2)).isLessThan(0);
    }

    // ---------------------------------------------------------------
    // isHidden()
    // ---------------------------------------------------------------

    @Nested
    class IsHidden {

        @Test
        void dotPrefixFile_isHidden() throws IOException {
            File f = tempDir.resolve(".hiddenfile").toFile();
            f.createNewFile();
            LocalFile lf = new LocalFile(f);
            assertThat(lf.isHidden()).isTrue();
        }

        @Test
        void normalFile_isNotHidden() throws IOException {
            File f = tempDir.resolve("visible.txt").toFile();
            f.createNewFile();
            LocalFile lf = new LocalFile(f);
            assertThat(lf.isHidden()).isFalse();
        }
    }

    // ---------------------------------------------------------------
    // delete()
    // ---------------------------------------------------------------

    @Test
    void delete_removesFile() throws IOException {
        File f = tempDir.resolve("deleteme.txt").toFile();
        f.createNewFile();
        LocalFile lf = new LocalFile(f);
        assertThat(lf.delete()).isTrue();
        assertThat(lf.exists()).isFalse();
    }
}
