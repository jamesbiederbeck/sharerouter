package dev.nobugs.sharerouter;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Plain-JVM test runner for CustomFilterPipeline. Run via `make test`.
 */
public final class CustomFilterPipelineTest {

    private static int failures = 0;

    public static void main(String[] args) {
        check("no filters leaves input untouched",
                "https://example.com/page?is=abc123",
                Collections.emptyList(),
                "https://example.com/page?is=abc123");

        check("a single filter deletes its match",
                "https://example.com/page?ref=homepage&id=1",
                Collections.singletonList("ref=\\w+&?"),
                "https://example.com/page?id=1");

        // README's own example: stripping "is=\w+" before a trailing "?"
        // needs the "is=" filter to run first, since the "?" only becomes
        // trailing after that filter removes the last query param.
        check("order matters: is= filter before trailing-? filter cleans fully",
                "https://example.com/page?is=abc123",
                Arrays.asList("is=\\w+", "\\?$"),
                "https://example.com/page");

        check("order matters: trailing-? filter before is= filter leaves the ? behind",
                "https://example.com/page?is=abc123",
                Arrays.asList("\\?$", "is=\\w+"),
                "https://example.com/page?");

        check("an invalid regex is skipped, later valid filters still apply",
                "https://example.com/page?ref=homepage&id=1",
                Arrays.asList("[", "ref=\\w+&?"),
                "https://example.com/page?id=1");

        check("an invalid regex is skipped, earlier valid filters still apply",
                "https://example.com/page?ref=homepage&id=1",
                Arrays.asList("ref=\\w+&?", "["),
                "https://example.com/page?id=1");

        // Interaction with the stock strip: TrackingUrlCleaner handles the
        // known tracking keys, custom filters pick up whatever it misses
        // (e.g. a site-specific "ref" param), and the two compose cleanly
        // regardless of which runs first in ShareActivity.cleanUrl().
        check("custom filters compose with the stock tracking-param strip",
                TrackingUrlCleaner.stripTrackingParams(
                        "https://example.com/page?utm_source=newsletter&ref=homepage&id=1"),
                Collections.singletonList("ref=\\w+&?"),
                "https://example.com/page?id=1");

        if (failures > 0) {
            System.err.println(failures + " test(s) failed.");
            System.exit(1);
        }
        System.out.println("All CustomFilterPipeline tests passed.");
    }

    private static void check(String description, String input, List<String> regexes, String expected) {
        String actual = CustomFilterPipeline.apply(input, regexes);
        if (expected.equals(actual)) {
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
