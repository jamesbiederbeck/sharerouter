package dev.nobugs.sharerouter;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Finds the first URL in shared text. Pure Java (no android.* imports) so
 * it can be unit tested on a plain JVM, matching TrackingUrlCleaner's
 * approach.
 */
final class UrlExtractor {

    private static final Pattern URL_PATTERN = Pattern.compile("https?://\\S+");
    private static final String TRAILING_PUNCTUATION = ".,;:!?)]}>\"'";

    private UrlExtractor() {}

    static String extract(String text) {
        if (text == null) {
            return null;
        }
        Matcher m = URL_PATTERN.matcher(text);
        if (!m.find()) {
            return null;
        }
        return trimTrailingPunctuation(m.group());
    }

    // Trims trailing punctuation a sharer's surrounding sentence tends to
    // glue onto the URL (e.g. "check this out https://x.com/y."). A
    // trailing ')' is kept if it closes a '(' that appears earlier in the
    // URL, since paths like .../Foo_(disambiguation) are legitimate.
    private static String trimTrailingPunctuation(String url) {
        int end = url.length();
        while (end > 0 && TRAILING_PUNCTUATION.indexOf(url.charAt(end - 1)) >= 0) {
            if (url.charAt(end - 1) == ')' && closesUnmatchedParen(url, end - 1)) {
                break;
            }
            end--;
        }
        return url.substring(0, end);
    }

    private static boolean closesUnmatchedParen(String url, int closeIdx) {
        int depth = 0;
        for (int i = 0; i < closeIdx; i++) {
            char c = url.charAt(i);
            if (c == '(') {
                depth++;
            } else if (c == ')') {
                depth--;
            }
        }
        return depth > 0;
    }
}
