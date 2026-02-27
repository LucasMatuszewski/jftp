package com.myjavaworld.jftp;

import com.myjavaworld.ftp.RemoteFile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RemoteFileTableModelTest {

    private RemoteFileTableModel model;

    @BeforeEach
    void setUp() {
        model = new RemoteFileTableModel();
    }

    // --- Default constructor ---

    @Test
    void defaultConstructor_shouldHaveZeroRows() {
        assertThat(model.getRowCount()).isZero();
    }

    @Test
    void defaultConstructor_shouldHaveFiveColumns() {
        assertThat(model.getColumnCount()).isEqualTo(5);
    }

    // --- setData ---

    @Test
    void setDataNull_shouldResultInZeroRows() {
        model.setData(null);
        assertThat(model.getRowCount()).isZero();
    }

    @Test
    void setDataWithThreeFiles_shouldHaveThreeRows() {
        RemoteFile[] files = createMockedRemoteFiles(3);
        model.setData(files);
        assertThat(model.getRowCount()).isEqualTo(3);
    }

    // --- getColumnCount ---

    @Test
    void getColumnCount_shouldReturnFive() {
        assertThat(model.getColumnCount()).isEqualTo(5);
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
        assertThat(model.getColumnName(4)).isEqualTo("Attributes");
    }

    // --- getColumnClass ---

    @Test
    void getColumnClass_column0_shouldReturnRemoteFileClass() {
        assertThat(model.getColumnClass(0)).isEqualTo(RemoteFile.class);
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

    @Test
    void getColumnClass_column4_shouldReturnObjectClass() {
        assertThat(model.getColumnClass(4)).isEqualTo(Object.class);
    }

    // --- getValueAt ---

    @Test
    void getValueAt_column0_shouldReturnRemoteFileItself() {
        RemoteFile mockFile = createMockedRemoteFile("test.txt", "TXT File", 1024L, System.currentTimeMillis(), "rw-r--r--");
        model.setData(new RemoteFile[]{mockFile});

        Object value = model.getValueAt(0, 0);
        assertThat(value).isInstanceOf(RemoteFile.class);
        assertThat(value).isSameAs(mockFile);
    }

    @Test
    void getValueAt_column1_shouldReturnType() {
        RemoteFile mockFile = createMockedRemoteFile("test.txt", "TXT File", 1024L, System.currentTimeMillis(), "rw-r--r--");
        model.setData(new RemoteFile[]{mockFile});

        Object value = model.getValueAt(0, 1);
        assertThat(value).isEqualTo("TXT File");
    }

    @Test
    void getValueAt_column2_shouldReturnLongSize() {
        RemoteFile mockFile = createMockedRemoteFile("test.txt", "TXT File", 2048L, System.currentTimeMillis(), "rw-r--r--");
        model.setData(new RemoteFile[]{mockFile});

        Object value = model.getValueAt(0, 2);
        assertThat(value).isInstanceOf(Long.class);
        assertThat((Long) value).isEqualTo(2048L);
    }

    @Test
    void getValueAt_column3_shouldReturnDate() {
        long timestamp = 1_700_000_000_000L;
        RemoteFile mockFile = createMockedRemoteFile("test.txt", "TXT File", 1024L, timestamp, "rw-r--r--");
        model.setData(new RemoteFile[]{mockFile});

        Object value = model.getValueAt(0, 3);
        assertThat(value).isInstanceOf(Date.class);
        assertThat(((Date) value).getTime()).isEqualTo(timestamp);
    }

    @Test
    void getValueAt_column4_shouldReturnAttributes() {
        RemoteFile mockFile = createMockedRemoteFile("test.txt", "TXT File", 1024L, System.currentTimeMillis(), "drwxr-xr-x");
        model.setData(new RemoteFile[]{mockFile});

        Object value = model.getValueAt(0, 4);
        assertThat(value).isEqualTo("drwxr-xr-x");
    }

    // --- getFileAt ---

    @Test
    void getFileAt_shouldReturnCorrectFile() {
        RemoteFile[] files = createMockedRemoteFiles(2);
        model.setData(files);

        assertThat(model.getFileAt(0)).isSameAs(files[0]);
        assertThat(model.getFileAt(1)).isSameAs(files[1]);
    }

    @Test
    void getFileAt_negativeIndex_shouldThrowArrayIndexOutOfBoundsException() {
        RemoteFile[] files = createMockedRemoteFiles(1);
        model.setData(files);

        assertThatThrownBy(() -> model.getFileAt(-1))
                .isInstanceOf(ArrayIndexOutOfBoundsException.class);
    }

    @Test
    void getFileAt_indexEqualToRowCount_shouldThrowArrayIndexOutOfBoundsException() {
        RemoteFile[] files = createMockedRemoteFiles(2);
        model.setData(files);

        assertThatThrownBy(() -> model.getFileAt(model.getRowCount()))
                .isInstanceOf(ArrayIndexOutOfBoundsException.class);
    }

    // --- getData ---

    @Test
    void getData_afterSetData_shouldReturnSameArray() {
        RemoteFile[] files = createMockedRemoteFiles(1);
        model.setData(files);
        assertThat(model.getData()).isSameAs(files);
    }

    // --- Helpers ---

    private RemoteFile createMockedRemoteFile(String name, String type, long size, long lastModified, String attributes) {
        RemoteFile mockFile = mock(RemoteFile.class);
        lenient().when(mockFile.getName()).thenReturn(name);
        lenient().when(mockFile.getType()).thenReturn(type);
        lenient().when(mockFile.getSize()).thenReturn(size);
        lenient().when(mockFile.getLastModified()).thenReturn(lastModified);
        lenient().when(mockFile.getAttributes()).thenReturn(attributes);
        return mockFile;
    }

    private RemoteFile[] createMockedRemoteFiles(int count) {
        RemoteFile[] files = new RemoteFile[count];
        for (int i = 0; i < count; i++) {
            files[i] = mock(RemoteFile.class);
        }
        return files;
    }
}
