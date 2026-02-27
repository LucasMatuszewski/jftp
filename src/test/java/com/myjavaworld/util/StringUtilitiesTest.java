package com.myjavaworld.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class StringUtilitiesTest {

    @Test
    @DisplayName("getFormattedMessage: short string remains unchanged")
    void shortStringUnchanged() {
        String input = "Hello World";
        String result = StringUtilities.getFormattedMessage(input);
        assertThat(result).isEqualTo("Hello World");
    }

    @Test
    @DisplayName("getFormattedMessage: long string is wrapped with newlines")
    void longStringWraps() {
        // Build a string longer than 120 chars by repeating words
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 30; i++) {
            sb.append("word ");
        }
        String input = sb.toString().trim();
        String result = StringUtilities.getFormattedMessage(input);
        assertThat(result).contains("\n");
    }

    @Test
    @DisplayName("getFormattedMessage: multiline input preserves existing newlines")
    void multilineInput() {
        String input = "Line one\nLine two";
        String result = StringUtilities.getFormattedMessage(input);
        assertThat(result).contains("\n");
        assertThat(result).contains("Line one");
        assertThat(result).contains("Line two");
    }

    @Test
    @DisplayName("getFormattedMessage: empty string returns empty string")
    void emptyString() {
        assertThat(StringUtilities.getFormattedMessage("")).isEmpty();
    }

    @Test
    @DisplayName("getFormattedMessage: null input throws NullPointerException")
    void nullInputThrows() {
        assertThatThrownBy(() -> StringUtilities.getFormattedMessage(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("getFormattedMessage: custom wrap width is respected")
    void customWrapWidth() {
        String input = "aaaa bbbb cccc dddd";
        // With wrap at 10, "aaaa bbbb " is 10 chars, so "cccc" should go to next line
        String result = StringUtilities.getFormattedMessage(input, 10);
        assertThat(result).contains("\n");
    }
}
