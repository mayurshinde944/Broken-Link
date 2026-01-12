package BrokenLink;

public class LinkInfo {

    private final String url;
    private final String linkText;
    private final String sourcePage;

    public LinkInfo(String url, String linkText, String sourcePage) {
        this.url = url;
        this.linkText = linkText;
        this.sourcePage = sourcePage;
    }

    public String getUrl() {
        return url;
    }

    public String getLinkText() {
        return linkText;
    }

    public String getSourcePage() {
        return sourcePage;
    }
}
