package com.trimit.app.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class Base62Test {

    private final Base62 base62 = new Base62();

    @Test
    void encode_zero_returns_single_char() {
        assertThat(base62.encode(0)).isEqualTo("0");
    }

    @Test
    void encode_produces_only_base62_chars() {
        String result = base62.encode(99999999L);
        assertThat(result).matches("[0-9A-Za-z]+");
    }

    @ParameterizedTest
    @ValueSource(longs = {1L, 100L, 9999L, 1_000_000L, Long.MAX_VALUE / 2})
    void encode_produces_consistent_output(long value) {
        assertThat(base62.encode(value)).isEqualTo(base62.encode(value));
    }

    @Test
    void randomCode_generates_correct_length() {
        assertThat(base62.randomCode(7)).hasSize(7);
        assertThat(base62.randomCode(10)).hasSize(10);
    }

    @Test
    void randomCode_produces_base62_chars() {
        assertThat(base62.randomCode(20)).matches("[0-9A-Za-z]+");
    }

    @Test
    void randomCode_is_sufficiently_random() {
        Set<String> codes = new HashSet<>();
        for (int i = 0; i < 100; i++) {
            codes.add(base62.randomCode(7));
        }
        assertThat(codes.size()).isGreaterThan(90);
    }
}
