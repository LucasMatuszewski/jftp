package com.myjavaworld.jftp;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LocalFileTableModelTest {

    @TempDir
    Path tempDir;

    private LocalFileTableModel model;

    @BeforeEach
    void setUp() {
        model = new LocalFileTableModel();
    }

    // --- Default constructor ---

    @Test
    void defaultConstructor_shouldHaveZeroRows() {
        assertThat(model.getRowCount()).isZero();
    }

    @Test
    void defaultConstructor_shouldHaveFourColumns() {
        assertThat(model.getColumnCount()).isEqualTo(4);
    }

    // --- setData ---

    @Test
    void setDataNull_shouldResultInZeroRows() {
        model.setData(null);
        assertThat(model.getRowCount()).isZero();
    }

    @Test
    void setDataWithThreeFiles_shouldHaveThreeRows() throws IOException {
        LocalFile[] files = createLocalFiles("a.txt", "b.txt", "c.txt");
        model.setData(files);
        assertThat(model.getRowCount()).isEqualTo(3);
    }

    // --- getColumnCount ---

    @Test
    void getColumnCount_shouldReturnFour() {
        assertThat(model.getColumnCount()).isEqualTo(4);
    }

    // --- getColumnName ---

    @Test
    void getColumnName_shouldReturnNonNullNonEmptyForAllColumns() {
        for (int i = 0; i < model.getColumnCount(); i++) {
            assertThat(model.getColumnName(i))
                    .as("Column name at index %d", i)
                    .isNotNull()
                    .isNotEmpty();
        }
    }

    @Test
    void getColumnName_shouldReturnExpectedNames() {
        assertThat(model.getColumnName(0)).isEqualTo("Name");
        assertThat(model.getColumnName(1)).isEqualTo("Type");
        assertThat(model.getColumnName(2)).isEqualTo("Size");
        assertThat(model.getColumnName(3)).isEqualTo("Last Modified");
    }

    // --- getColumnClass ---

    @Test
    void getColumnClass_column0_shouldReturnLocalFileClass() {
        assertThat(model.getColumnClass(0)).isEqualTo(LocalFile.class);
    }

    @Test
    void getColumnClass_column1_shouldReturnObjectClass() {
        assertThat(model.getColumnClass(1)).isEqualTo(Object.class);
    }

    @Test
    void getColumnClass_column2_shouldReturnLongClass() {
        assertThat(model.getColumnClass(2)).isEqualTo(Long.class);
    }

    @Test
    void getColumnClass_column3_shouldReturnDateClass() {
        assertThat(model.getColumnClass(3)).isEqualTo(Date.class);
    }

    // --- getValueAt ---

    @Test
    void getValueAt_column0_shouldReturnLocalFileItself() throws IOException {
        LocalFile[] files = createLocalFiles("test.txt");
        model.setData(files);

        Object value = model.getValueAt(0, 0);
        assertThat(value).isInstanceOf(LocalFile.class);
        assertThat(value).isSameAs(files[0]);
    }

    @Test
    void getValueAt_column1_shouldReturnStringType() throws IOException {
        LocalFile[] files = createLocalFiles("test.txt");
        model.setData(files);

        Object value = model.getValueAt(0, 1);
        assertThat(value).isInstanceOf(String.class);
    }

    @Test
    void getValueAt_column2_shouldReturnLong() throws IOException {
        LocalFile[] files = createLocalFiles("test.txt");
        model.setData(files);

        Object value = model.getValueAt(0, 2);
        assertThat(value).isInstanceOf(Long.class);
    }

    @Test
    void getValueAt_column3_shouldReturnDate() throws IOException {
        LocalFile[] files = createLocalFiles("test.txt");
        model.setData(files);

        Object value = model.getValueAt(0, 3);
        assertThat(value).isInstanceOf(Date.class);
    }

    @Test
    void getValueAt_column2_shouldReturnFileSize() throws IOException {
        File file = tempDir.resolve("sized.txt").toFile();
        Files.writeString(file.toPath(), "hello");
        LocalFile localFile = new LocalFile(file);
        model.setData(new LocalFile[]{localFile});

        Long size = (Long) model.getValueAt(0, 2);
        assertThat(size).isEqualTo(5L);
    }

    // --- getFileAt ---

    @Test
    void getFileAt_shouldReturnCorrectFile() throws IOException {
        LocalFile[] files = createLocalFiles("first.txt", "second.txt");
        model.setData(files);

        assertThat(model.getFileAt(0)).isSameAs(files[0]);
        assertThat(model.getFileAt(1)).isSameAs(files[1]);
    }

    @Test
    void getFileAt_negativeIndex_shouldThrowArrayIndexOutOfBoundsException() throws IOException {
        LocalFile[] files = createLocalFiles("a.txt");
        model.setData(files);

        assertThatThrownBy(() -> model.getFileAt(-1))
                .isInstanceOf(ArrayIndexOutOfBoundsException.class);
    }

    @Test
    void getFileAt_indexEqualToRowCount_shouldThrowArrayIndexOutOfBoundsException() throws IOException {
        LocalFile[] files = createLocalFiles("a.txt", "b.txt");
        model.setData(files);

        assertThatThrownBy(() -> model.getFileAt(model.getRowCount()))
                .isInstanceOf(ArrayIndexOutOfBoundsException.class);
    }

    // --- getData ---

    @Test
    void getData_afterSetData_shouldReturnSameArray() throws IOException {
        LocalFile[] files = createLocalFiles("x.txt");
        model.setData(files);
        assertThat(model.getData()).isSameAs(files);
    }

    // --- Helper ---

    private LocalFile[] createLocalFiles(String... names) throws IOException {
        LocalFile[] files = new LocalFile[names.length];
        for (int i = 0; i < names.length; i++) {
            File f = tempDir.resolve(names[i]).toFile();
            f.createNewFile();
            files[i] = new LocalFile(f);
        }
        return files;
    }
}
