package com.myjavaworld.jftp.ssl;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class DNParserTest {

    // -------------------------------------------------------------------------
    // Standard DN parsing (instance method via constructor)
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("Standard DN parsing")
    class StandardDnParsing {

        private final DNParser parser = new DNParser("CN=John Doe,O=My Org,C=US");

        @Test
        @DisplayName("extracts CN from a standard DN")
        void extractsCn() {
            assertThat(parser.getParameter("CN")).isEqualTo("John Doe");
        }

        @Test
        @DisplayName("extracts O from a standard DN")
        void extractsO() {
            assertThat(parser.getParameter("O")).isEqualTo("My Org");
        }

        @Test
        @DisplayName("extracts C (last element, no trailing comma)")
        void extractsLastElement() {
            assertThat(parser.getParameter("C")).isEqualTo("US");
        }

        @Test
        @DisplayName("returns null for a parameter not present in the DN")
        void returnsNullForMissingParameter() {
            assertThat(parser.getParameter("OU")).isNull();
        }
    }

    // -------------------------------------------------------------------------
    // Quoted values
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("Quoted values")
    class QuotedValues {

        @Test
        @DisplayName("extracts value that contains a comma inside double quotes")
        void extractsQuotedValueWithComma() {
            DNParser parser = new DNParser("CN=\"Smith, John\",O=Org,C=US");
            assertThat(parser.getParameter("CN")).isEqualTo("Smith, John");
        }

        @Test
        @DisplayName("unclosed quote reads to end of string, stripping the opening quote")
        void unclosedQuoteReadsToEnd() {
            // BUG DOCUMENTATION: When the opening quote is never closed, the parser
            // strips the leading '"' and returns everything from after it to the end
            // of the DN string. This means O=Org is included in the returned value.
            DNParser parser = new DNParser("CN=\"Unclosed,O=Org");
            assertThat(parser.getParameter("CN")).isEqualTo("Unclosed,O=Org");
        }
    }

    // -------------------------------------------------------------------------
    // Parameter at end of DN
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("extracts parameter that appears at the end of the DN")
    void parameterAtEnd() {
        DNParser parser = new DNParser("O=Org,CN=LastParam");
        assertThat(parser.getParameter("CN")).isEqualTo("LastParam");
    }

    // -------------------------------------------------------------------------
    // Case sensitivity
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("getParameter is case-sensitive -- lowercase key returns null when DN has uppercase")
    void caseSensitiveLookup() {
        // BUG DOCUMENTATION: The parser uses String.indexOf which is case-sensitive.
        // Real X.500 DNs treat attribute types as case-insensitive (RFC 4514),
        // but this parser does NOT -- "cn" will not match "CN".
        DNParser parser = new DNParser("CN=Test,O=Org");
        assertThat(parser.getParameter("cn")).isNull();
    }

    // -------------------------------------------------------------------------
    // Empty / minimal DNs
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("Empty and minimal DNs")
    class EmptyAndMinimalDns {

        @Test
        @DisplayName("single-attribute DN returns the value correctly")
        void singleAttribute() {
            DNParser parser = new DNParser("CN=Solo");
            assertThat(parser.getParameter("CN")).isEqualTo("Solo");
        }

        @Test
        @DisplayName("empty DN string returns null for any parameter")
        void emptyDn() {
            DNParser parser = new DNParser("");
            assertThat(parser.getParameter("CN")).isNull();
        }
    }

    // -------------------------------------------------------------------------
    // Static method
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("static getParameter extracts value from a DN string")
    void staticGetParameter() {
        assertThat(DNParser.getParameter("CN=John,O=Org", "CN")).isEqualTo("John");
    }

    // -------------------------------------------------------------------------
    // Prefix match edge case
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("'C' does not falsely match 'COUNTRY' because 'C=' is not a substring of 'COUNTRY='")
    void prefixMatchCountryDoesNotMatchC() {
        // The parser searches for "C=" via indexOf. In "COUNTRY=US,CN=Test",
        // neither "COUNTRY=" nor "CN=" contains the substring "C=" (the character
        // after 'C' is 'O' and 'N' respectively, never '='). So getParameter("C")
        // correctly returns null here.
        DNParser parser = new DNParser("COUNTRY=US,CN=Test");
        assertThat(parser.getParameter("C")).isNull();
    }

    @Test
    @DisplayName("prefix match BUG: 'CN' falsely matches inside 'ACN' because 'CN=' is a substring of 'ACN='")
    void prefixMatchBugSubstringInLargerName() {
        // BUG DOCUMENTATION: The parser uses indexOf("CN=") which finds a match
        // inside "ACN=" at position 1. This is a false positive -- "ACN" is a
        // different attribute than "CN", but the parser cannot distinguish them
        // because it does not check for a word boundary before the match.
        DNParser parser = new DNParser("ACN=Fake,CN=Real");
        // Ideally this should return "Real", but due to the bug it returns "Fake".
        assertThat(parser.getParameter("CN")).isEqualTo("Fake");
    }

    // -------------------------------------------------------------------------
    // Null input
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("constructor throws NullPointerException when DN is null")
    void nullDnThrowsNpe() {
        assertThatThrownBy(() -> new DNParser(null))
                .isInstanceOf(NullPointerException.class);
    }
}
