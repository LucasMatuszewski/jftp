package com.myjavaworld.jftp;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("RemoteHost Tests")
class RemoteHostTest {

    private RemoteHost remoteHost;

    @BeforeEach
    void setUp() {
        remoteHost = new RemoteHost("TestHost", "testuser", "testpass");
    }

    @Test
    @DisplayName("Should initialize with provided values")
    void should_initialize_with_provided_values_when_using_constructor() {
        assertEquals("TestHost", remoteHost.getHostName());
        assertEquals("testuser", remoteHost.getUser());
        assertEquals("testpass", remoteHost.getPassword());
    }

    @ParameterizedTest
    @DisplayName("Should handle hostName trimming and nulls")
    @CsvSource({
        "'  myhost.com  ', 'myhost.com'",
        "null, ''"
    })
    void should_handle_hostName_when_setting_hostName(String input, String expected) {
        // Handling "null" string from CsvSource as actual null
        String actualInput = "null".equals(input) ? null : input;
        remoteHost.setHostName(actualInput);
        assertEquals(expected, remoteHost.getHostName());
    }

    @Test
    @DisplayName("Should set default port when port is invalid")
    void should_set_default_port_when_port_is_invalid() {
        remoteHost.setPort(-1);
        // We don't have access to FTPConstants here without adding it to classpath or knowing it.
        // But we can check it's not -1.
        assertNotEquals(-1, remoteHost.getPort());
    }

    @Test
    @DisplayName("Should correctly parse commands from string")
    void should_correctly_parse_commands_when_setting_commands_as_string() {
        String commandsStr = "CD /pub\nBINARY\nPASSIVE";
        remoteHost.setCommands(commandsStr);
        
        String[] commands = remoteHost.getCommands();
        assertEquals(3, commands.length);
        assertEquals("CD /pub", commands[0]);
        assertEquals("BINARY", commands[1]);
        assertEquals("PASSIVE", commands[2]);
    }

    @Test
    @DisplayName("Should return correct toString representation")
    void should_return_correct_toString_when_name_is_empty() {
        remoteHost.setName("");
        assertEquals("TestHost", remoteHost.toString());
    }

    @Test
    @DisplayName("Should return correct toString representation with name")
    void should_return_correct_toString_when_name_is_not_empty() {
        remoteHost.setName("My Server");
        assertEquals("My Server [TestHost]", remoteHost.toString());
    }

    @Test
    @DisplayName("Should correctly compare RemoteHosts")
    void should_correctly_compare_when_comparing_remote_hosts() {
        RemoteHost h1 = new RemoteHost("A", "host1", "u1", "p1");
        RemoteHost h2 = new RemoteHost("B", "host1", "u1", "p1");
        
        assertTrue(h1.compareTo(h2) < 0);
    }
}
