package com.myjavaworld.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class RandomKeyGeneratorTest {

    @Test
    @DisplayName("generate: length 1 returns single uppercase letter")
    void generate_length1() {
        String key = RandomKeyGenerator.generate(1);
        assertThat(key).hasSize(1).matches("[A-Z]");
    }

    @Test
    @DisplayName("generate: length 4 returns 4 uppercase letters")
    void generate_length4() {
        String key = RandomKeyGenerator.generate(4);
        assertThat(key).hasSize(4).matches("[A-Z]{4}");
    }

    @Test
    @DisplayName("generate: length 16 returns 16 uppercase letters")
    void generate_length16() {
        String key = RandomKeyGenerator.generate(16);
        assertThat(key).hasSize(16).matches("[A-Z]{16}");
    }

    @Test
    @DisplayName("generate: length 100 returns 100 uppercase letters")
    void generate_length100() {
        String key = RandomKeyGenerator.generate(100);
        assertThat(key).hasSize(100).matches("[A-Z]{100}");
    }

    @Test
    @DisplayName("generate: length 0 throws IllegalArgumentException")
    void generate_zeroThrows() {
        assertThatThrownBy(() -> RandomKeyGenerator.generate(0))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("generate: negative length throws IllegalArgumentException")
    void generate_negativeThrows() {
        assertThatThrownBy(() -> RandomKeyGenerator.generate(-1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("formatKey: 'ABCDEFGH' becomes 'ABCD-EFGH'")
    void formatKey_eightChars() {
        assertThat(RandomKeyGenerator.formatKey("ABCDEFGH")).isEqualTo("ABCD-EFGH");
    }

    @Test
    @DisplayName("formatKey: empty string returns empty string")
    void formatKey_empty() {
        assertThat(RandomKeyGenerator.formatKey("")).isEmpty();
    }

    @Test
    @DisplayName("formatKey: 'ABC' (fewer than 4 chars) returns 'ABC' unchanged")
    void formatKey_shortString() {
        assertThat(RandomKeyGenerator.formatKey("ABC")).isEqualTo("ABC");
    }

    @Test
    @DisplayName("formatKey: exactly 4 chars has no hyphen")
    void formatKey_exactlyFour() {
        assertThat(RandomKeyGenerator.formatKey("ABCD")).isEqualTo("ABCD");
    }

    @Test
    @DisplayName("formatKey: 12 chars produces two hyphens")
    void formatKey_twelveChars() {
        assertThat(RandomKeyGenerator.formatKey("ABCDEFGHIJKL")).isEqualTo("ABCD-EFGH-IJKL");
    }
}
