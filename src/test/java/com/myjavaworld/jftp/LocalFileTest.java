package com.myjavaworld.jftp;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.io.File;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("LocalFile Tests")
class LocalFileTest {

    @Test
    @DisplayName("Should correctly identify directory")
    void should_identify_as_directory_when_pointing_to_directory() {
        // Use a directory that definitely exists (the project root)
        File root = new File(System.getProperty("user.dir"));
        LocalFile lf = new LocalFile(root);
        assertTrue(lf.isDirectory());
        assertFalse(lf.isFile());
    }

    @Test
    @DisplayName("Should correctly identify file")
    void should_identify_as_file_when_pointing_to_file() throws IOException {
        // Create a temporary file
        File tempFile = File.createTempFile("jftp_test", ".txt");
        try {
            LocalFile lf = new LocalFile(tempFile);
            assertTrue(lf.isFile());
            assertFalse(lf.isDirectory());
            assertEquals("TXT", lf.getExtension());
        } finally {
            tempFile.delete();
        }
    }

    @Test
    @DisplayName("Should return empty extension for files without dots")
    void should_return_empty_extension_when_file_has_no_dot() throws IOException {
        File tempFile = File.createTempFile("jftp_test_nodot", ""); 
        // File.createTempFile might add .tmp, so we manually rename if needed or create a specific one.
        // Let's just create a file with no extension.
        File noExtFile = new File(System.getProperty("java.io.tmpdir"), "jftp_no_ext");
        noExtFile.createNewFile();
        try {
            LocalFile lf = new LocalFile(noExtFile);
            assertEquals("", lf.getExtension());
        } finally {
            noExtFile.delete();
        }
    }

    @Test
    @DisplayName("Should handle nulls in equals")
    void should_return_false_when_comparing_with_null() {
        File f = new File(".");
        LocalFile lf = new LocalFile(f);
        assertNotEquals(null, lf);
    }

    @Test
    @DisplayName("Should be equal if they point to same file")
    void should_be_equal_when_pointing_to_same_file() {
        File f = new File(".");
        LocalFile lf1 = new LocalFile(f);
        LocalFile lf2 = new LocalFile(f);
        assertEquals(lf1, lf2);
    }
}
