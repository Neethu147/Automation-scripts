import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

public class Register {

	public static void main(String[] args) {

		   WebDriver driver= new ChromeDriver();
	       driver.manage().window().maximize();
	      WebDriverWait Wait = new WebDriverWait(driver, Duration.ofSeconds(10));
	    driver.get("https://khdctest.hodo.im/hms/korambayil/login");
	    driver.findElement(By.id("exampleInputEmail2")).sendKeys("admin");
	    driver.findElement(By.name("password")).sendKeys("123@k");
	    
	    driver.findElement(By.xpath("//*[@id=\"outlet_chosen\"]/a")).click();

	    driver.findElement(By.xpath("//*[@id=\"outlet_chosen\"]")).click();
	    
	    driver.findElement(By.xpath("//*[@id=\"logButtonHere\"]/button")).click();
	
		
	   WebElement btn = Wait.until(ExpectedConditions.presenceOfElementLocated(By.id("registerNewPatientBtn")));
	    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
	 
	    
	   driver.findElement(By.xpath("//*[@id=\"first_name\"]")).sendKeys("Fizza");
	   driver.findElement(By.id("age_year")).sendKeys("30");
	   
	   driver.findElement(By.id("mobile_no")).sendKeys("6698362846");
	    
	    
	    
	    
	    
	    WebElement mobile =driver.findElement(By.id("mobile_no"));

	    mobile.sendKeys("353322434535999");

	    String number = mobile.getAttribute("value");

	    if (number.length() <= 12) {
	        System.out.println("PASS: Mobile number length is valid.");
	    } else {
	        System.out.println("FAIL: Mobile number exceeds 12 digits.");
	    }
	  //   driver.findElement(By.xpath("//*[@id=\"doctor_details_chosen\"]/a")).click();
	     
	     Wait.until(ExpectedConditions.elementToBeClickable(
	    	        By.cssSelector("#doctor_details_chosen a.chosen-single"))).click();

	    	Wait.until(ExpectedConditions.visibilityOfElementLocated(
	    	        By.cssSelector("#doctor_details_chosen ul.chosen-results li")));

	    	// 3. Doctor select
	    	driver.findElement(By.xpath("/html/body/div[5]/section/main/div/div[1]/form/div[1]/div[3]/div[2]/div/div/div[3]/div[2]/div[1]/div[1]/div/div/ul/li[3]")).click();
	    
	    	new Select(Wait.until(ExpectedConditions.presenceOfElementLocated(By.id("shift_type"))))
	        .selectByVisibleText("Day Shift");

	    	
	    	driver.findElement(By.id("save_button")).click();
	    	
	    	
	    	driver.findElement(By.xpath("/html/body/div[5]/section/main/div/div[1]/div[3]/div[2]/div/div[2]/div/a[2]")).click();
	    	
	    	
	    	
	    	WebElement searchBox = Wait.until(ExpectedConditions.elementToBeClickable(
	    	        By.xpath("//input[contains(@placeholder,'Search Patient')]")));
	    	searchBox.clear();
	    	searchBox.sendKeys("835277488475784");   
	    
	    	Wait.until(ExpectedConditions.visibilityOfElementLocated(
	    	        By.cssSelector(".search-result-item, .dropdown-item")));  

	    	driver.findElements(By.cssSelector(".search-result-item, .dropdown-item")).get(0).click();

	    	// Patient profile page-il "Visit History" 
	    	
	    	Wait.until(ExpectedConditions.elementToBeClickable(
	    	        By.xpath("/html/body/div[5]/section/main/div/div[1]/div[3]/div[2]/div/div[2]/div/a[3]"))).click();
	    	
	    	
	    	
	    	
	    	
}

	
		
	}
