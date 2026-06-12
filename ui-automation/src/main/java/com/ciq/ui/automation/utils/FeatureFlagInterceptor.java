package com.ciq.ui.automation.utils;

import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.RouteFromHarUpdateContentPolicy;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Intercepts the ConstructivIQ subscription-level feature-flag query
 * (Hasura GraphQL operation {@code ProductEntitlementsQuery}) and
 * overrides individual flag {@code enabled} values before the response
 * reaches the React app.
 *
 * <p>Use case: a QA env has a flag turned off in the subscription, but
 * the test wants to verify the flagged-on behaviour. Rather than asking
 * BE to flip the flag (which would affect every other user of that
 * subscription) or skipping the test, this utility flips the flag for
 * the lifetime of one {@link Page}.</p>
 *
 * <p>Discovered live on 2026-06-03 against CIQ-10767 / Sprint 86: the
 * upstream returns an array of {@code {feature: string, enabled: boolean}}.
 * Mutating {@code enabled} is sufficient — no other shape changes.</p>
 *
 * <h3>Usage</h3>
 * <pre>{@code
 * FeatureFlagInterceptor.attach(page, Map.of(
 *     "MATERIAL_CSI_CLASSIFICATION", true,
 *     "EXCEL_EXPORT", true
 * ));
 * // ... navigate and test as usual
 * }</pre>
 *
 * <p>Safe to call multiple times; latest call wins per page.</p>
 */
public final class FeatureFlagInterceptor {

    // The Hasura endpoint pattern used by qa.constructiviq.com (and the
    // other env subdomains). We match by the operation name in the query
    // string (?op=ProductEntitlementsQuery), which is stable and unique.
    private static final String ROUTE_GLOB = "**/v1/graphql?op=ProductEntitlementsQuery*";

    // {"feature":"NAME","enabled":false} — match the value and rewrite.
    private static final Pattern FLAG_ENTRY = Pattern.compile(
        "\\{\\s*\"enabled\"\\s*:\\s*(true|false)\\s*,\\s*\"feature\"\\s*:\\s*\"([A-Z0-9_]+)\""
        + "|"
        + "\\{\\s*\"feature\"\\s*:\\s*\"([A-Z0-9_]+)\"\\s*,\\s*\"enabled\"\\s*:\\s*(true|false)"
    );

    private FeatureFlagInterceptor() {}

    /**
     * Attach an interceptor to the given page that rewrites the
     * {@code enabled} field of the named flags in the next (and every
     * subsequent) ProductEntitlementsQuery response.
     *
     * @param page Playwright page to attach to
     * @param overrides map of flag name → desired enabled state
     */
    public static void attach(Page page, Map<String, Boolean> overrides) {
        Map<String, Boolean> snapshot = (overrides == null || overrides.isEmpty())
            ? Collections.emptyMap()
            : new HashMap<>(overrides);
        page.route(ROUTE_GLOB, route -> {
            if (snapshot.isEmpty()) { route.resume(); return; }
            // Let the request go upstream, then mutate the response body.
            APIResponse upstream = route.fetch();
            String body = upstream.text();
            String mutated = applyOverrides(body, snapshot);
            route.fulfill(new com.microsoft.playwright.Route.FulfillOptions()
                .setStatus(upstream.status())
                .setHeaders(upstream.headers())
                .setBody(mutated));
        });
    }

    /**
     * Detach the interceptor — useful when one test in a class wants
     * the real flags and you've already attached for an earlier test.
     */
    public static void detach(Page page) {
        page.unroute(ROUTE_GLOB);
    }

    /** Visible for testing — applies the overrides in-place via regex. */
    static String applyOverrides(String body, Map<String, Boolean> overrides) {
        if (body == null || body.isEmpty() || overrides.isEmpty()) return body;
        Matcher m = FLAG_ENTRY.matcher(body);
        StringBuffer sb = new StringBuffer(body.length() + 32);
        while (m.find()) {
            String currentEnabled;
            String featureName;
            String shape; // 1 = enabled-first, 2 = feature-first
            if (m.group(2) != null) {
                currentEnabled = m.group(1);
                featureName = m.group(2);
                shape = "enabledFirst";
            } else {
                featureName = m.group(3);
                currentEnabled = m.group(4);
                shape = "featureFirst";
            }
            Boolean want = overrides.get(featureName);
            if (want == null || want.toString().equals(currentEnabled)) {
                m.appendReplacement(sb, Matcher.quoteReplacement(m.group(0)));
                continue;
            }
            String replacement = "enabledFirst".equals(shape)
                ? "{\"enabled\":" + want + ",\"feature\":\"" + featureName + "\""
                : "{\"feature\":\"" + featureName + "\",\"enabled\":" + want;
            m.appendReplacement(sb, Matcher.quoteReplacement(replacement));
        }
        m.appendTail(sb);
        return sb.toString();
    }
}
