package com.myjavaworld.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class EncoderTest {

    @Test
    @DisplayName("hexEncode: zero bytes produce '00' for each byte")
    void hexEncode_zeros() {
        assertThat(Encoder.hexEncode(new byte[]{0x00, 0x00})).isEqualTo("0000");
    }

    @Test
    @DisplayName("hexEncode: 0xFF produces 'FF'")
    void hexEncode_ff() {
        assertThat(Encoder.hexEncode(new byte[]{(byte) 0xFF})).isEqualTo("FF");
    }

    @Test
    @DisplayName("hexEncode: mixed byte values")
    void hexEncode_mixedBytes() {
        byte[] input = {(byte) 0xCA, (byte) 0xFE, (byte) 0xBA, (byte) 0xBE};
        assertThat(Encoder.hexEncode(input)).isEqualTo("CAFEBABE");
    }

    @Test
    @DisplayName("hexEncode: empty array produces empty string")
    void hexEncode_emptyArray() {
        assertThat(Encoder.hexEncode(new byte[]{})).isEmpty();
    }

    @Test
    @DisplayName("hexEncode: all 256 byte values produce 2 uppercase hex chars each")
    void hexEncode_all256Values() {
        byte[] allBytes = new byte[256];
        for (int i = 0; i < 256; i++) {
            allBytes[i] = (byte) i;
        }
        String result = Encoder.hexEncode(allBytes);

        assertThat(result).hasSize(512);
        assertThat(result).matches("[0-9A-F]+");

        // Verify first and last values
        assertThat(result.substring(0, 2)).isEqualTo("00");
        assertThat(result.substring(510, 512)).isEqualTo("FF");
    }

    @Test
    @DisplayName("hexEncode: single byte 0x0A produces '0A'")
    void hexEncode_singleByte() {
        assertThat(Encoder.hexEncode(new byte[]{0x0A})).isEqualTo("0A");
    }
}
