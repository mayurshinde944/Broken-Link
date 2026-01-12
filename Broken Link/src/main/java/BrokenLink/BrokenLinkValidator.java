package BrokenLink;

import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;

public class BrokenLinkValidator {

    private static final int TIMEOUT = 8000;

    /**
     * @return HTTP status code as String ONLY if confirmed response.
     *         Returns null for timeout / blocked / unclear cases.
     */
    public static String validate(String url) {

        HttpURLConnection connection = null;

        try {
            URL encodedUrl = encodeUrl(url);
            connection = (HttpURLConnection) encodedUrl.openConnection();

            if (isPdf(url)) {
                connection.setRequestMethod("HEAD");
                connection.setRequestProperty("Accept", "application/pdf");
            } else {
                connection.setRequestMethod("GET");
            }

            connection.setConnectTimeout(TIMEOUT);
            connection.setReadTimeout(TIMEOUT);
            connection.setInstanceFollowRedirects(true);
            connection.setRequestProperty(
                    "User-Agent", "Mozilla/5.0 (BrokenLinkChecker)"
            );

            int status = connection.getResponseCode();

            // Only return confirmed error codes
            if (status >= 400) {
                return String.valueOf(status);
            }

            // Valid link → ignore
            return null;

        } catch (Exception e) {
            // Timeout / blocked / ambiguous → ignore
            return null;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private static boolean isPdf(String url) {
        return url != null && url.toLowerCase().endsWith(".pdf");
    }

    private static URL encodeUrl(String url) throws Exception {

        URL rawUrl = new URL(url);

        URI uri = new URI(
                rawUrl.getProtocol(),
                rawUrl.getUserInfo(),
                rawUrl.getHost(),
                rawUrl.getPort(),
                rawUrl.getPath(),
                rawUrl.getQuery(),
                rawUrl.getRef()
        );

        return uri.toURL();
    }
}
