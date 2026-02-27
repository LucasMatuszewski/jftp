package com.myjavaworld.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.File;

import static org.assertj.core.api.Assertions.*;

class SystemUtilTest {

    @Test
    @DisplayName("getOSName returns a non-null value")
    void osNameNonNull() {
        assertThat(SystemUtil.getOSName()).isNotNull();
    }

    @Test
    @DisplayName("getOSVersion returns a non-null value")
    void osVersionNonNull() {
        assertThat(SystemUtil.getOSVersion()).isNotNull();
    }

    @Test
    @DisplayName("getJREVersion returns a non-null value")
    void jreVersionNonNull() {
        assertThat(SystemUtil.getJREVersion()).isNotNull();
    }

    @Test
    @DisplayName("getJREVendor returns a non-null value")
    void jreVendorNonNull() {
        assertThat(SystemUtil.getJREVendor()).isNotNull();
    }

    @Test
    @DisplayName("getJavaHome returns a non-null value")
    void javaHomeNonNull() {
        assertThat(SystemUtil.getJavaHome()).isNotNull();
    }

    @Test
    @DisplayName("getUserHome returns a non-null value")
    void userHomeNonNull() {
        assertThat(SystemUtil.getUserHome()).isNotNull();
    }

    @Test
    @DisplayName("getWorkingDirectory returns a non-null value")
    void workingDirectoryNonNull() {
        assertThat(SystemUtil.getWorkingDirectory()).isNotNull();
    }

    @Test
    @DisplayName("getOSName contains 'Linux' on this platform")
    void osNameContainsLinux() {
        assertThat(SystemUtil.getOSName()).contains("Linux");
    }

    @Test
    @DisplayName("isMac returns false on Linux")
    void isMacFalseOnLinux() {
        assertThat(SystemUtil.isMac()).isFalse();
    }

    @Test
    @DisplayName("getJavaHome points to an existing directory")
    void javaHomePathExists() {
        File javaHome = new File(SystemUtil.getJavaHome());
        assertThat(javaHome).exists().isDirectory();
    }
}
