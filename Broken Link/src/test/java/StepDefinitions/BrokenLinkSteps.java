package StepDefinitions;

import BrokenLink.HttpBrokenLinkCrawler;
import BrokenLink.BrokenLinkExcelReportWriter;

import Utilities.DriverFactory;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.WebDriver;

public class BrokenLinkSteps {

    private WebDriver driver;
    private BrokenLink.HttpBrokenLinkCrawler crawler;

    @Given("user opens the website")
    public void user_opens_the_website() {
        // Driver is already launched by BaseClass (@Before)
        driver = DriverFactory.getInstance().getWebDriver();
    }

    @When("user crawls the website and validates all links")
    public void user_crawls_the_website_and_validates_all_links() {

        // URL already opened by BaseClass
    	crawler = new HttpBrokenLinkCrawler(
    	        driver.getCurrentUrl()
    	);

        crawler.startCrawling();
    }

    @Then("broken link report should be generated")
    public void generate_report() {
        BrokenLinkExcelReportWriter.generateExcelReport();
    }
}
