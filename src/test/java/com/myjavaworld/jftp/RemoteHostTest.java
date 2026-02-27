package com.myjavaworld.jftp;

import com.myjavaworld.ftp.FTPConstants;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class RemoteHostTest {

    // ---- Default constructor defaults ----

    @Test
    void defaultConstructor_setsPortTo21() {
        RemoteHost host = new RemoteHost();
        assertThat(host.getPort()).isEqualTo(FTPConstants.DEFAULT_PORT);
    }

    @Test
    void defaultConstructor_setsNameToEmptyString() {
        RemoteHost host = new RemoteHost();
        assertThat(host.getName()).isEmpty();
    }

    @Test
    void defaultConstructor_setsHostNameToEmptyString() {
        RemoteHost host = new RemoteHost();
        assertThat(host.getHostName()).isEmpty();
    }

    @Test
    void defaultConstructor_setsPassiveToTrue() {
        RemoteHost host = new RemoteHost();
        assertThat(host.isPassive()).isTrue();
    }

    // ---- Null guards ----

    @Test
    void setHostName_null_replacedWithEmptyString() {
        RemoteHost host = new RemoteHost();
        host.setHostName(null);
        assertThat(host.getHostName()).isEmpty();
    }

    @Test
    void setUser_null_replacedWithEmptyString() {
        RemoteHost host = new RemoteHost();
        host.setUser(null);
        assertThat(host.getUser()).isEmpty();
    }

    @Test
    void setPassword_null_replacedWithEmptyString() {
        RemoteHost host = new RemoteHost();
        host.setPassword(null);
        assertThat(host.getPassword()).isEmpty();
    }

    // ---- Trimming ----

    @Test
    void setHostName_trims_whitespace() {
        RemoteHost host = new RemoteHost();
        host.setHostName("  host  ");
        assertThat(host.getHostName()).isEqualTo("host");
    }

    // ---- Port validation ----

    @Test
    void setPort_zero_fallsBackToDefaultPort() {
        RemoteHost host = new RemoteHost();
        host.setPort(0);
        assertThat(host.getPort()).isEqualTo(FTPConstants.DEFAULT_PORT);
    }

    @Test
    void setPort_negative_fallsBackToDefaultPort() {
        RemoteHost host = new RemoteHost();
        host.setPort(-5);
        assertThat(host.getPort()).isEqualTo(FTPConstants.DEFAULT_PORT);
    }

    @Test
    void setPort_validValue_isAccepted() {
        RemoteHost host = new RemoteHost();
        host.setPort(2121);
        assertThat(host.getPort()).isEqualTo(2121);
    }

    // ---- Commands parsing ----

    @Test
    void setCommands_fromString_parsesThreeCommands() {
        RemoteHost host = new RemoteHost();
        host.setCommands("CMD1\r\nCMD2\r\nCMD3");
        assertThat(host.getCommands()).hasSize(3);
        assertThat(host.getCommands()).containsExactly("CMD1", "CMD2", "CMD3");
    }

    @Test
    void setCommands_fromString_skipsBlankLines() {
        RemoteHost host = new RemoteHost();
        host.setCommands("CMD1\r\n\r\n  \r\nCMD2");
        assertThat(host.getCommands()).hasSize(2);
        assertThat(host.getCommands()).containsExactly("CMD1", "CMD2");
    }

    // ---- toString() ----

    @Test
    void toString_blankName_returnsHostName() {
        RemoteHost host = new RemoteHost();
        host.setName("");
        host.setHostName("ftp.example.com");
        assertThat(host.toString()).isEqualTo("ftp.example.com");
    }

    @Test
    void toString_withName_returnsNameAndHostName() {
        RemoteHost host = new RemoteHost();
        host.setName("My Server");
        host.setHostName("ftp.example.com");
        assertThat(host.toString()).isEqualTo("My Server [ftp.example.com]");
    }

    // ---- equals() ----

    @Test
    void equals_sameValues_returnsTrue() {
        RemoteHost a = new RemoteHost("name", "host", 21, "user", "pass", "acct");
        RemoteHost b = new RemoteHost("name", "host", 21, "user", "pass", "acct");
        assertThat(a).isEqualTo(b);
    }

    @Test
    void equals_null_returnsFalse() {
        RemoteHost host = new RemoteHost();
        assertThat(host.equals(null)).isFalse();
    }

    @Test
    void equals_differentPort_returnsFalse() {
        RemoteHost a = new RemoteHost("name", "host", 21, "user", "pass", "acct");
        RemoteHost b = new RemoteHost("name", "host", 2121, "user", "pass", "acct");
        assertThat(a).isNotEqualTo(b);
    }

    // ---- compareTo() ----

    @Test
    void compareTo_caseInsensitive() {
        RemoteHost a = new RemoteHost();
        a.setName("Alpha");
        RemoteHost b = new RemoteHost();
        b.setName("alpha");
        assertThat(a.compareTo(b)).isZero();
    }

    @Test
    void compareTo_ordering() {
        RemoteHost a = new RemoteHost();
        a.setName("Alpha");
        RemoteHost b = new RemoteHost();
        b.setName("Beta");
        assertThat(a.compareTo(b)).isNegative();
        assertThat(b.compareTo(a)).isPositive();
    }
}
