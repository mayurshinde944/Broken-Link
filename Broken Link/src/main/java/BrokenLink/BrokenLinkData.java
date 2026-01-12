package BrokenLink;

public class BrokenLinkData {

    private final String brokenLink;
    private final String linkText;
    private final String pageFound;
    private final String articleDate;     // ✅ NEW FIELD
    private final String serverResponse;

    public BrokenLinkData(String brokenLink,
                          String linkText,
                          String pageFound,
                          String articleDate,
                          String serverResponse) {

        this.brokenLink = brokenLink;
        this.linkText = linkText;
        this.pageFound = pageFound;
        this.articleDate = articleDate;
        this.serverResponse = serverResponse;
    }

    public String getBrokenLink() {
        return brokenLink;
    }

    public String getLinkText() {
        return linkText;
    }

    public String getPageFound() {
        return pageFound;
    }

    // ✅ NEW GETTER
    public String getArticleDate() {
        return articleDate;
    }

    public String getServerResponse() {
        return serverResponse;
    }
}
