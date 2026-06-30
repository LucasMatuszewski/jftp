package com.myjavaworld.jftp;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import com.myjavaworld.ftp.FTPClient;
import com.myjavaworld.ftp.RemoteFile;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("FTPSession Tests")
class FTPSessionTest {

    // FTPSession is very tightly coupled to JFTP and Swing components.
    // It's hard to instantiate without a JFTP instance.
    // We'll focus on a few logic-heavy methods that can be tested with mocks.

    @Test
    @DisplayName("Should handle transfer type auto-detection")
    void should_handle_transfer_type_when_auto_detect_is_enabled() {
        // We need a JFTP instance or mock it. 
        // Since JFTP is a Frame, we can try to mock it.
        JFTP mockJftp = mock(JFTP.class);
        JFTPPreferences mockPrefs = mock(JFTPPreferences.class);
        
        // Set static preference for the test
        JFTP.prefs = mockPrefs;
        
        FTPSession session = new FTPSession(mockJftp);
        session.setAutoDetect(true);
        
        java.util.Map<String, Integer> types = new java.util.HashMap<>();
        types.put("TXT", 1); // ASCII
        
        when(mockPrefs.getTransferTypes()).thenReturn(types);
        
        assertEquals(1, session.getTransferType("TXT"));
        
        // Test default
        when(mockPrefs.getTransferTypes()).thenReturn(new java.util.HashMap<>());
        assertEquals(0, session.getTransferType("UNKNOWN")); // Assuming default is 0
    }

    @Test
    @DisplayName("Should use manual transfer type when auto-detect is disabled")
    void should_use_manual_transfer_type_when_auto_detect_is_disabled() {
        JFTP mockJftp = mock(JFTP.class);
        FTPSession session = new FTPSession(mockJftp);
        session.setAutoDetect(false);
        session.setTransferType(2); // Binary
        
        assertEquals(2, session.getTransferType("TXT"));
    }
}
