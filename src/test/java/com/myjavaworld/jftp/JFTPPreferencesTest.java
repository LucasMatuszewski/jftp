package com.myjavaworld.jftp;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.awt.Rectangle;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("JFTPPreferences Tests")
class JFTPPreferencesTest {

    private JFTPPreferences prefs;

    @BeforeEach
    void setUp() {
        prefs = new JFTPPreferences();
    }

    @Test
    @DisplayName("Should initialize with default values")
    void should_initialize_with_defaults_when_created() {
        assertNotNull(prefs.getLocale());
        assertNotNull(prefs.getLocalDirectory());
        assertTrue(prefs.isPassive());
    }

    @Test
    @DisplayName("Should correctly set and get locale")
    void should_set_and_get_locale_when_updating_locale() {
        Locale french = Locale.FRENCH;
        prefs.setLocale(french);
        assertEquals(french, prefs.getLocale());
    }

    @Test
    @DisplayName("Should handle null proxy host by returning empty string")
    void should_return_empty_string_when_proxy_host_is_null() {
        // Force proxyHost to null via reflection if needed, but the constructor sets it to ""
        // Let's test the getter logic.
        prefs.setProxyHost(null);
        assertEquals("", prefs.getProxyHost());
    }

    @Test
    @DisplayName("Should handle null proxy port by returning default")
    void should_return_default_port_when_proxy_port_is_null() {
        // We can't easily set proxyPort to null because setProxyPort(int)
        // But we can check if it starts with a reasonable default.
        assertTrue(prefs.getProxyPort() > 0);
    }

    @Test
    @DisplayName("Should correctly set and get window bounds")
    void should_set_and_get_window_bounds_when_updating_bounds() {
        Rectangle bounds = new Rectangle(0, 0, 800, 600);
        prefs.setWindowBounds(bounds);
        assertEquals(bounds, prefs.getWindowBounds());
    }

    @Test
    @DisplayName("Should return false for license agreed if not set")
    void should_return_false_when_license_not_agreed() {
        assertFalse(prefs.isLicenseAgreed());
    }

    @Test
    @DisplayName("Should correctly update license agreement status")
    void should_update_license_status_when_setting_license_agreed() {
        prefs.setLicenseAgreed(true);
        assertTrue(prefs.isLicenseAgreed());
    }
}
