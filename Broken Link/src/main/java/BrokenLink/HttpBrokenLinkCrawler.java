package BrokenLink;

import Utilities.Logs;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.net.URI;
import java.util.*;

public class HttpBrokenLinkCrawler {

    private static final int MAX_PAGES = 150;

    private final String baseUrl;
    private final String baseDomain;

    private final Queue<String> pagesToVisit = new LinkedList<>();
    private final Set<String> visitedPages = new HashSet<>();
    private final Set<String> validatedLinks = new HashSet<>();

    public HttpBrokenLinkCrawler(String baseUrl) {
        this.baseUrl = normalize(baseUrl);
        this.baseDomain = getDomain(baseUrl);
        pagesToVisit.add(this.baseUrl);
    }

    public void startCrawling() {

        Logs.getLog().getLogger().info(
                "Starting broken link crawl for domain: " + baseDomain
        );

        while (!pagesToVisit.isEmpty()) {

            if (visitedPages.size() >= MAX_PAGES) {
                Logs.getLog().getLogger().warn(
                        "Max page limit reached. Stopping crawl."
                );
                break;
            }

            String pageUrl = pagesToVisit.poll();

            if (visitedPages.contains(pageUrl)) {
                continue;
            }

            visitedPages.add(pageUrl);

            Logs.getLog().getLogger().info("Crawling page: " + pageUrl);

            try {
                Document document = Jsoup.connect(pageUrl)
                        .timeout(15000)
                        .ignoreHttpErrors(true)
                        .followRedirects(true)
                        .userAgent("Mozilla/5.0 (BrokenLinkChecker)")
                        .get();

                Elements links = document.select("a[href]");

                for (Element link : links) {

                    String href = normalize(link.attr("abs:href"));
                    String linkText = link.text().trim().isEmpty()
                            ? href : link.text().trim();

                    if (isInvalidLink(href)) {
                        continue;
                    }

                    if (isInternalLink(href) && !visitedPages.contains(href)) {
                        pagesToVisit.add(href);
                    }

                    if (validatedLinks.contains(href)) {
                        continue;
                    }

                    validatedLinks.add(href);

                    Logs.getLog().getLogger().info("Checking link: " + href);

                    String response = BrokenLinkValidator.validate(href);

                    Logs.getLog().getLogger().info(
                            "Response [" + response + "] for link: " + href
                    );

                    LinkInfo linkInfo = new LinkInfo(href, linkText, pageUrl);
                    BrokenLinkTracker.trackIfBroken(linkInfo, response);
                }

            } catch (Exception e) {
                Logs.getLog().getLogger().error(
                        "Failed to crawl page: " + pageUrl + " | " + e.getMessage()
                );
            }
        }

        Logs.getLog().getLogger().info(
                "Crawling completed. Pages visited: "
                        + visitedPages.size()
                        + ", Links checked: "
                        + validatedLinks.size()
        );
    }

    /* ---------- Helpers ---------- */

    private boolean isInvalidLink(String url) {
        return url == null
                || url.isEmpty()
                || url.equals("#")
                || url.startsWith("mailto:")
                || url.startsWith("tel:")
                || url.startsWith("javascript:");
    }

    private boolean isInternalLink(String url) {
        try {
            return getDomain(url).equalsIgnoreCase(baseDomain);
        } catch (Exception e) {
            return false;
        }
    }

    private String getDomain(String url) {
        try {
            return new URI(url).getHost();
        } catch (Exception e) {
            return "";
        }
    }

    private String normalize(String url) {
        try {
            URI uri = new URI(url);
            URI cleanUri = new URI(
                    uri.getScheme(),
                    uri.getAuthority(),
                    uri.getPath(),
                    null,
                    null
            );

            String normalized = cleanUri.toString();
            if (normalized.endsWith("/")) {
                normalized = normalized.substring(0, normalized.length() - 1);
            }
            return normalized;

        } catch (Exception e) {
            return url;
        }
    }
}
