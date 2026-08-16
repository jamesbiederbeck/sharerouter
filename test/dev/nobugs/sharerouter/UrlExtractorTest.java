package dev.nobugs.sharerouter;

/**
 * Plain-JVM test runner for UrlExtractor. Run via `make test`.
 */
public final class UrlExtractorTest {

    private static int failures = 0;

    public static void main(String[] args) {
        check("finds a bare URL",
                "https://example.com/page",
                "https://example.com/page");

        check("finds a URL embedded in a sentence",
                "check this out https://example.com/page it's great",
                "https://example.com/page");

        check("trims a trailing period",
                "check this out https://example.com/page?utm_source=z.",
                "https://example.com/page?utm_source=z");

        check("trims a trailing closing paren with no matching open paren",
                "see (https://example.com/page)",
                "https://example.com/page");

        check("keeps a closing paren that matches an open paren in the URL",
                "https://en.wikipedia.org/wiki/Foo_(disambiguation)",
                "https://en.wikipedia.org/wiki/Foo_(disambiguation)");

        check("trims multiple trailing punctuation characters",
                "https://example.com/page!?.",
                "https://example.com/page");

        check("trims a trailing angle bracket",
                "<https://example.com/page>",
                "https://example.com/page");

        check("returns null when no URL is present",
                "no links here",
                null);

        if (failures > 0) {
            System.err.println(failures + " test(s) failed.");
            System.exit(1);
        }
        System.out.println("All UrlExtractor tests passed.");
    }

    private static void check(String description, String input, String expected) {
        String actual = UrlExtractor.extract(input);
        if (java.util.Objects.equals(expected, actual)) {
            System.out.println("PASS: " + description);
        } else {
            failures++;
            System.out.println("FAIL: " + description);
            System.out.println("  input:    " + input);
            System.out.println("  expected: " + expected);
            System.out.println("  actual:   " + actual);
        }
    }
}
