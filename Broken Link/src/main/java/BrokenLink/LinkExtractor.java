package BrokenLink;

import Utilities.Logs;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

public class LinkExtractor {

    public static List<LinkInfo> extractLinks(
            WebDriver driver,
            String currentPageUrl,
            String baseDomain,
            Queue<String> crawlQueue
    ) {

        List<LinkInfo> extractedLinks = new ArrayList<>();

        List<WebElement> anchorTags = driver.findElements(By.tagName("a"));
        Logs.getLog().getLogger().info("Found " + anchorTags.size() + " anchor tags on page: " + currentPageUrl);

        for (WebElement anchor : anchorTags) {
            try {
                String href = anchor.getAttribute("href");
                String linkText = anchor.getText();

                if (isInvalidLink(href)) {
                    continue;
                }

                if (linkText == null || linkText.trim().isEmpty()) {
                    linkText = href;
                }

                extractedLinks.add(new LinkInfo(href, linkText.trim(), currentPageUrl));

                // Add ONLY internal links to crawl queue
                if (isInternalLink(href, baseDomain)) {
                    crawlQueue.add(normalizeUrl(href));
                }

            } catch (Exception e) {
            	Logs.getLog().getLogger().error("Error extracting link on page: " + currentPageUrl + " | " + e.getMessage());
            }
        }

        return extractedLinks;
    }

    private static boolean isInvalidLink(String href) {
        if (href == null) return true;

        String link = href.trim().toLowerCase();

        return link.isEmpty()
                || link.equals("#")
                || link.startsWith("javascript")
                || link.startsWith("mailto:")
                || link.startsWith("tel:");
    }

    private static boolean isInternalLink(String url, String baseDomain) {
        try {
            URI uri = new URI(url);
            return uri.getHost() != null && uri.getHost().contains(baseDomain);
        } catch (Exception e) {
            return false;
        }
    }

    private static String normalizeUrl(String url) {
        if (url.endsWith("/")) {
            return url.substring(0, url.length() - 1);
        }
        return url;
    }
}
