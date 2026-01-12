package Utilities;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.safari.SafariDriver;

import io.github.bonigarcia.wdm.WebDriverManager;

public class WebDriverFactory {

    public WebDriver getWebDriverSession() {

        WebDriver driver = null;

        String browserName =
            AppProperties.getProperty(
                "src/test/resources/test.properties", "browser"
            );

        try {
            if (browserName != null) {

                if (browserName.equalsIgnoreCase("chrome")) {

                    WebDriverManager.chromedriver().setup();

                    ChromeOptions options = new ChromeOptions();
                    options.addArguments("--incognito");
                    options.addArguments("--disable-notifications");
                    options.addArguments("--start-maximized");

                    driver = new ChromeDriver(options);

                } else if (browserName.equalsIgnoreCase("firefox")) {

                    WebDriverManager.firefoxdriver().setup();

                    FirefoxOptions options = new FirefoxOptions();
                    options.addArguments("-private");

                    driver = new FirefoxDriver(options);

                } else if (browserName.equalsIgnoreCase("safari")) {

                    WebDriverManager.safaridriver().setup();

                    driver = new SafariDriver(); // Safari handles private mode differently

                } else {

                    Logs.getLog().getLogger()
                        .error("Invalid BrowserName : " + browserName);
                }
            } else {
                Logs.getLog().getLogger().error("Browser name not found");
            }

        } catch (Exception ex) {
            Logs.getLog().getLogger()
                .error("ERROR --> getWebDriverSession failure : " + browserName, ex);
        }

        if (driver != null) {
            Logs.getLog().getLogger()
                .info("INFO --> getWebDriverSession success : " + browserName);
        } else {
            Logs.getLog().getLogger()
                .error("ERROR --> getWebDriverSession failure : " + browserName);
        }

        return driver;
    }
}
