package com.muratdelen.nextlog.common;

import org.springframework.stereotype.Component;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class SensitiveDataMasker {

    private static final Pattern KEY_VALUE = Pattern.compile(
            "(?i)(password|token|authorization|cookie|secret|access_token|refresh_token)(\\s*[=:]\\s*)([^\\s,;}&]+)"
    );
    private static final Pattern JSON_VALUE = Pattern.compile(
            "(?i)(\"(?:password|token|authorization|cookie|secret|access_token|refresh_token)\"\\s*:\\s*\")([^\"]*)(\")"
    );
    private static final Pattern TURKISH_ID = Pattern.compile("(?<!\\d)\\d{11}(?!\\d)");
    private static final Pattern EMAIL = Pattern.compile(
            "(?i)([a-z0-9._%+-])([a-z0-9._%+-]*)(@)([a-z0-9.-]+\\.[a-z]{2,})"
    );

    public String mask(String value) {
        if (value == null || value.isBlank()) {
            return value;
        }
        String masked = JSON_VALUE.matcher(value).replaceAll("$1***$3");
        masked = KEY_VALUE.matcher(masked).replaceAll("$1$2***");
        masked = TURKISH_ID.matcher(masked).replaceAll("***********");
        return maskEmails(masked);
    }

    private String maskEmails(String value) {
        Matcher matcher = EMAIL.matcher(value);
        StringBuffer result = new StringBuffer();
        while (matcher.find()) {
            matcher.appendReplacement(
                    result,
                    Matcher.quoteReplacement(matcher.group(1) + "***@" + matcher.group(4))
            );
        }
        matcher.appendTail(result);
        return result.toString();
    }
}
