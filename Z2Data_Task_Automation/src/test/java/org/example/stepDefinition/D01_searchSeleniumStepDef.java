package org.example.stepDefinition;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.example.pages.P01_searchSeleniumPage;
import org.testng.asserts.SoftAssert;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import static org.openqa.selenium.Keys.ENTER;

public class D01_searchSeleniumStepDef {
    P01_searchSeleniumPage q=new P01_searchSeleniumPage();

    @Given("^user navigate to \"(.*)\"$")
    public void navigate_google(String url) {
//        Hooks.driver.navigate().to(url);
        Hooks.driver.get(url);
        // get() already waits for the page load; wait for the page body instead of sleeping a fixed 6 seconds
        new WebDriverWait(Hooks.driver, Duration.ofSeconds(15)).until(ExpectedConditions.presenceOfElementLocated(org.openqa.selenium.By.tagName("body")));
    }

    @When("^user search for \"(.*)\"$")
    public void search(String name){
        q.search().sendKeys(name);
        q.search().sendKeys(ENTER);
        new WebDriverWait(Hooks.driver, Duration.ofSeconds(15)).until(d -> !q.result().isEmpty());
    }

    @And("^user press \"(.*)\" result$")
    public void press(int n){
        int s=n-1;
        q.result().get(s).click();
    }

    @Then("^user get directed to \"(.*)\"$")
    public void directory(String url){
        SoftAssert soft=new SoftAssert();
        soft.assertTrue(Hooks.driver.getCurrentUrl().contains(url),"The link isn't matched");
    }

}
