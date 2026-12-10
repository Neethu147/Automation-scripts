package Neet;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

public class LabRegister {
	
	
	public static void main(String[] args) throws Exception {

    WebDriver driver = new ChromeDriver();
    driver.manage().window().maximize();
    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    JavascriptExecutor js = (JavascriptExecutor) driver;

    // ---------- 1. Login ----------
    driver.get("http://192.168.50.210:8123/testregion/emr");
    wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("exampleInputEmail2"))).sendKeys("labadmin");
    driver.findElement(By.name("password")).sendKeys("123");

    new Select(wait.until(ExpectedConditions.presenceOfElementLocated(By.id("outlet"))));
       //     .selectByVisibleText("");
    new Select(driver.findElement(By.id("outlet"))).selectByVisibleText("Main Centre");
    Thread.sleep(1000);

    WebElement signIn = wait.until(ExpectedConditions.presenceOfElementLocated(
            By.xpath("//form[@id='loginForm']//button[normalize-space()='Sign In']")));
    js.executeScript("arguments[0].click();", signIn);

    wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("loginForm")));
    System.out.println("1. Logged in: " + driver.getCurrentUrl());
	
	
	
	
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
	
}
}
