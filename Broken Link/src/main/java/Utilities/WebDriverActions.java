package Utilities;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class WebDriverActions {

	
	private WebDriver driver = DriverFactory.getInstance().getWebDriver();

	private JavascriptExecutor javascriptExecutor = (JavascriptExecutor) driver;

	Long timeOut = Long.parseLong(AppProperties.getProperty("src/test/resources/test.properties", "timeOut"));
	
	Long timeOutInMillis = Long.parseLong(AppProperties.getProperty("src/test/resources/test.properties", "timeOutInMillis"));

	private WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeOut));
	

	public WebElement waitUntilElementToBeClickable(By Locator) {
		WebElement element = wait.until(ExpectedConditions.elementToBeClickable(Locator));
		executionOrder(element);
		return element;
	}

	public WebElement waitUntilvisibilityOfElementLocated(By Locator) {
		WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(Locator));
		executionOrder(element);
		return element;
	}

	public void scrollToElement(WebElement element) {
		javascriptExecutor.executeScript("arguments[0].scrollIntoView();", element);

	}

	public void highlightElement(WebElement element) {
		javascriptExecutor.executeScript(
				"arguments[0].setAttribute('style', 'background: Green , border: 2px soild red;');", element);
	}
	
	public void removeHighLight(WebElement element)
	{
		javascriptExecutor.executeScript(
				"arguments[0].setAttribute('style', 'background: White , border: 2px soild Green;');", element);
	}
	
	public void pause()
	{
		try {
			TimeUnit.MILLISECONDS.sleep(timeOutInMillis);
		} catch (InterruptedException e) {
		Logs.getLog().getLogger("WebDriverActions").error("ERROR --> Failed to Load"+ e.getMessage());			
		}
	}
	public void highlightAndPause(WebElement element) {

	    JavascriptExecutor js = (JavascriptExecutor) driver;

	    // Scroll element into view
	    js.executeScript("arguments[0].scrollIntoView({block:'center'});", element);

	    // Highlight element
	    js.executeScript(
	        "arguments[0].style.border='3px solid red';", element
	    );

	    // Optional pause (only for visual debug)
	    try {
	        Thread.sleep(600); // keep small
	    } catch (InterruptedException e) {
	        Thread.currentThread().interrupt();
	    }
	}
		
		public void executionOrder(WebElement element)
		{
			scrollToElement(element);
			highlightElement(element);
			pause();
			removeHighLight(element);
			pause();
			
		}
		
		public String getCurrentUrl()
		{
			return driver.getCurrentUrl();
		}
	

}
