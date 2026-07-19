package com.trimit.app.util;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UserAgentParserTest {

    private final UserAgentParser parser = new UserAgentParser();

    @Test
    void detects_chrome_browser() {
        String ua = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36";
        assertThat(parser.extractBrowser(ua)).isEqualTo("Chrome");
    }

    @Test
    void detects_firefox_browser() {
        String ua = "Mozilla/5.0 (X11; Linux x86_64; rv:109.0) Gecko/20100101 Firefox/115.0";
        assertThat(parser.extractBrowser(ua)).isEqualTo("Firefox");
    }

    @Test
    void detects_safari_browser() {
        String ua = "Mozilla/5.0 (Macintosh; Intel Mac OS X 14_0) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.0 Safari/605.1.15";
        assertThat(parser.extractBrowser(ua)).isEqualTo("Safari");
    }

    @Test
    void detects_windows_os() {
        String ua = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36";
        assertThat(parser.extractOs(ua)).isEqualTo("Windows");
    }

    @Test
    void detects_macos() {
        String ua = "Mozilla/5.0 (Macintosh; Intel Mac OS X 14_0) AppleWebKit/605.1.15";
        assertThat(parser.extractOs(ua)).isEqualTo("macOS");
    }

    @Test
    void detects_mobile_device() {
        String ua = "Mozilla/5.0 (iPhone; CPU iPhone OS 17_0 like Mac OS X) AppleWebKit/605.1.15 Mobile/15E148";
        assertThat(parser.extractDeviceType(ua)).isEqualTo("Mobile");
    }

    @Test
    void detects_desktop_device() {
        String ua = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36";
        assertThat(parser.extractDeviceType(ua)).isEqualTo("Desktop");
    }

    @Test
    void handles_null_user_agent() {
        assertThat(parser.extractBrowser(null)).isEqualTo("Unknown");
        assertThat(parser.extractOs(null)).isEqualTo("Unknown");
        assertThat(parser.extractDeviceType(null)).isEqualTo("Unknown");
    }
}
