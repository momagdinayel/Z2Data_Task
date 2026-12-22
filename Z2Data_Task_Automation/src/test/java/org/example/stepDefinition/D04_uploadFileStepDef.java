package org.example.stepDefinition;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import org.example.pages.P04_uploadFilePage;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import java.nio.file.Paths;
import java.time.Duration;

public class D04_uploadFileStepDef {
    P04_uploadFilePage up=new P04_uploadFilePage();
    @And("user upload small image")
    public void uploadImage(){
        up.upload().sendKeys(Paths.get("src/test/resources/WindowHandling.png").toAbsolutePath().toString());
        up.submit().click();
    }
    @Then("image uploaded successfully")
    public void uploadedSuccess(){
        new WebDriverWait(Hooks.driver, Duration.ofSeconds(15)).until(ExpectedConditions.textToBePresentInElementLocated(By.cssSelector("div[class=\"example\"] h3"), "File Uploaded!"));
        Assert.assertTrue(up.header().getText().contains("File Uploaded!"));
    }
}
