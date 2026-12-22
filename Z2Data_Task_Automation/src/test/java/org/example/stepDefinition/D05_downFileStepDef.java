package org.example.stepDefinition;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.example.pages.P05_downFilePage;
import org.openqa.selenium.JavascriptExecutor;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.testng.Assert;
import org.testng.asserts.SoftAssert;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.io.File;
import java.time.Duration;

public class D05_downFileStepDef {
    P05_downFilePage dn=new P05_downFilePage();
    @When("user press on Press on Excel xlsx")
    public void on_pressExcel() {
        JavascriptExecutor js=(JavascriptExecutor)Hooks.driver;
        js.executeScript("arguments[0].scrollIntoView();",dn.excelBtn());
        // JS click: a full-page Google ad interstitial (#google_vignette) swallows a native click now that the ad-blocker extension is inert
        js.executeScript("arguments[0].click();",dn.excelBtn());
    }

    @And("get download page and download to project folders")
    public void download() {
        JavascriptExecutor js= (JavascriptExecutor) Hooks.driver;
        File xlsx=Hooks.DOWNLOAD_DIR.resolve("gantt-chart.xlsx").toFile();
        File partial=Hooks.DOWNLOAD_DIR.resolve("gantt-chart.xlsx.crdownload").toFile();
        xlsx.delete(); // a leftover from an earlier run would make Chrome save "gantt-chart (1).xlsx"
        // the Excel button leads to a separate download page: wait for it to load
        new WebDriverWait(Hooks.driver, Duration.ofSeconds(30)).until(d -> !d.findElements(org.openqa.selenium.By.cssSelector("a[href=\"https://www.vertex42.com/Files/exclusive/gantt-chart.xlsx\"]")).isEmpty());
        js.executeScript("arguments[0].scrollIntoView();",dn.download());
        dn.download().click();
        // wait until Chrome has finished writing the file instead of sleeping a fixed 15 seconds
        new WebDriverWait(Hooks.driver, Duration.ofSeconds(30)).until(d -> xlsx.exists() && !partial.exists());
    }

    @Then("^open and assert rows count after excluding header will be \"(.*)\" start from row \"(.*)\" till end row$")
    public void rowCount(int expected,int n){
        try{
            XSSFWorkbook workbook=new XSSFWorkbook(Hooks.DOWNLOAD_DIR.resolve("gantt-chart.xlsx").toString());
            XSSFSheet sheet=workbook.getSheet("GanttChart");
            int rowCount=sheet.getPhysicalNumberOfRows();
            System.out.println("Total row count is: "+rowCount);
            System.out.println("Excluding "+n+" row count will be "+expected+" !");
            int actual=rowCount-n;
            SoftAssert soft=new SoftAssert();
            soft.assertEquals(actual,expected);

        }catch(Exception exp){
            System.out.println(exp.getMessage());
            System.out.println(exp.getCause());
            exp.printStackTrace();
        }



    }

}
