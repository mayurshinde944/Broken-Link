package BrokenLink;

import Utilities.Logs;
import java.util.*;

public class BrokenLinkTracker {

    private static final Map<String, BrokenLinkData> brokenLinkMap =
            new LinkedHashMap<>();

    public static void trackIfBroken(LinkInfo linkInfo, String response) {

        // Ignore unclear / skipped cases
        if (linkInfo == null || response == null) {
            return;
        }

        // Only confirmed broken links
        if (!isConfirmedBroken(response)) {
            return;
        }

        String brokenUrl = linkInfo.getUrl();

        // Avoid duplicates
        if (brokenLinkMap.containsKey(brokenUrl)) {
            return;
        }

        String articleDate =
                ArticleDateExtractor.getArticleDate(
                        linkInfo.getSourcePage()
                );

        BrokenLinkData data = new BrokenLinkData(
                brokenUrl,
                linkInfo.getLinkText(),
                linkInfo.getSourcePage(),
                articleDate,
                response
        );

        brokenLinkMap.put(brokenUrl, data);

        Logs.getLog().getLogger().error(
                "BROKEN FOUND => " + brokenUrl
                        + " | Response: " + response
                        + " | Found on: " + linkInfo.getSourcePage()
        );
    }

    public static Collection<BrokenLinkData> getBrokenLinks() {
        return brokenLinkMap.values();
    }

    /**
     * CONFIRMED broken = explicit HTTP 4xx or 5xx
     */
    private static boolean isConfirmedBroken(String response) {

        try {
            int code = Integer.parseInt(response.trim());
            return code >= 400;
        } catch (Exception e) {
            // Any non-numeric response → ignore
            return false;
        }
    }
}
