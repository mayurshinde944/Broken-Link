package BrokenLink;

import Utilities.Logs;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public class ArticleDateExtractor {

    // Cache so we don't fetch same article page again
    private static final Map<String, String> articleDateCache =
            new HashMap<>();

    // Matches: "6 Feb, 2024"
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("d MMM, yyyy");

    /**
     * Extract article date from article/news/blog page
     */
    public static String getArticleDate(String articleUrl) {

        if (articleUrl == null || articleUrl.isEmpty()) {
            return "";
        }

        if (articleDateCache.containsKey(articleUrl)) {
            return articleDateCache.get(articleUrl);
        }

        try {
            Document doc = Jsoup.connect(articleUrl)
                    .timeout(10000)
                    .userAgent("Mozilla/5.0")
                    .get();

            // Most CMS uses <time> tag
            Element timeElement = doc.selectFirst("time");

            String date = "";

            if (timeElement != null) {
                date = timeElement.text().trim(); // e.g. "6 Feb, 2024"
            }

            articleDateCache.put(articleUrl, date);
            return date;

        } catch (Exception e) {
            Logs.getLog().getLogger().warn(
                    "Failed to extract article date from: " + articleUrl
            );
            return "";
        }
    }

    /**
     * Determines whether a broken link row should be marked RED
     *
     * RED if:
     * 1) No article date (not an article/news page)
     * 2) Article date is within last 1 year
     */
    public static boolean isRed(String articleDate) {

        // Case 1: No date → RED
        if (articleDate == null || articleDate.trim().isEmpty()) {
            return true;
        }

        try {
            LocalDate articleLocalDate =
                    LocalDate.parse(articleDate.trim(), FORMATTER);

            LocalDate oneYearAgo = LocalDate.now().minusYears(1);

            // Case 2: Recent article → RED
            return articleLocalDate.isAfter(oneYearAgo);

        } catch (Exception e) {
            // If parsing fails, treat as RED (safe side)
            return true;
        }
    }
}
