package com.muratdelen.nextlog.common;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SensitiveDataMaskerTest {
    private final SensitiveDataMasker masker = new SensitiveDataMasker();

    @Test
    void masksSecretsIdentityNumbersAndEmails() {
        String masked = masker.mask(
                "password=secret token:abc authorization=Bearer-xyz 12345678901 user.name@example.com"
        );
        assertThat(masked)
                .doesNotContain("secret", "abc", "Bearer-xyz", "12345678901", "user.name@example.com")
                .contains("password=***", "u***@example.com");
    }
}
