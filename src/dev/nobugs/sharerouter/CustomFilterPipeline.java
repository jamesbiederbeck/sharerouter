package dev.nobugs.sharerouter;

import java.util.List;
import java.util.regex.PatternSyntaxException;

/**
 * Applies a saved list of subtractive regex filters to a string, in order.
 * Pure Java (no android.* imports) so it can be unit tested on a plain
 * JVM, matching TrackingUrlCleaner/UrlExtractor's approach.
 *
 * Order matters: each filter runs against the previous filter's output, so
 * a filter that only matches after an earlier filter has run (e.g.
 * stripping a now-trailing "?" after a preceding "key=value" filter
 * removed the last query param) depends on being listed after it.
 */
final class CustomFilterPipeline {

    private CustomFilterPipeline() {}

    static String apply(String input, List<String> regexes) {
        String result = input;
        for (String regex : regexes) {
            try {
                result = result.replaceAll(regex, "");
            } catch (PatternSyntaxException e) {
                // Filters are user-edited SharedPreferences entries and can
                // stop compiling (e.g. hand-edited prefs); skip rather than
                // aborting the rest of the pipeline.
            }
        }
        return result;
    }
}
