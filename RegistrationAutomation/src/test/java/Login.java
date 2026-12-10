import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

public class Login {

	public static void main(String[] args) {
		
		
		
		
		   WebDriver driver= new ChromeDriver();
	       driver.manage().window().maximize();
	      WebDriverWait Wait = new WebDriverWait(driver, Duration.ofSeconds(10));
	    driver.get("http://192.168.50.210:8123/testregion/noufa/login?ru=http://192.168.50.210:8123/testregion/dash/registerpatient/index");
	    driver.findElement(By.id("exampleInputEmail2")).sendKeys("admin");
	    driver.findElement(By.name("password")).sendKeys("123");
	    
	    
	    
	    
	   driver.findElement(By.xpath("//*[@id=\"outlet_chosen\"]/a")).click();
	
	 //  driver.findElement(By.xpath("//*[@id=\"outlet_chosen\"]/a/span")).sendKeys("Casuality");
	      
	 //   WebElement dropdown = driver.findElement(By.id("outletname"));

	//   Select select = new Select(dropdown);

	//    select.selectByIndex(0);
			   
	  WebElement outlet = driver.findElement(By.xpath("//*[@id=\"outlet_chosen\"]/a/span"));
	   new Select(outlet).selectByVisibleText("Reception");
	    
    driver.findElement(By.xpath("//*[@id=\"logButtonHere\"]/button")).click();
		
//Wait.until(ExpectedConditions.elementToBeClickable(
      //  By.cssSelector("#logButtonHere button"))).click();
//
// Login success aayo ennu check (URL maarunnathu vare wait cheyyum)
//Wait.until(ExpectedConditions.not(ExpectedConditions.urlToBe("http://192.168.50.210:8123/testregion/noufa/login?ru=http://192.168.50.210:8123/testregion/dash/registerpatient/index")));
//System.out.println("Login success. Current URL: " + driver.getCurrentUrl());
}
		
	}


