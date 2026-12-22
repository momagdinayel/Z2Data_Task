package org.example.stepDefinition;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.*;

public class Hooks {
    public static WebDriver driver;
    /** Folder Chrome saves downloads into; D05 reads the downloaded workbook from here. */
    public static final Path DOWNLOAD_DIR = Paths.get("target", "downloads").toAbsolutePath();

    @Before
    public static void open_browser() {
        // Selenium Manager (built into Selenium 4.6+) downloads the matching chromedriver automatically.
        // Run headless in CI with: mvn test -Dheadless=true
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "false"));
        ChromeOptions options=new ChromeOptions();
        Map<String,Object> prefs=new HashMap<String,Object>();
        prefs.put("download.default_directory",DOWNLOAD_DIR.toString());
        prefs.put("download.prompt_for_download",false);
        options.setExperimentalOption("prefs",prefs);
        options.setExperimentalOption("excludeSwitches", Arrays.asList("disable-popup-blocking"));
        // Ad-blocker extension (Manifest V2). Recent Chrome versions no longer run MV2 extensions,
        // in which case it is simply inert and the tests run without it.
        options.addExtensions(Paths.get("src/test/resources/app.crx").toAbsolutePath().toFile());
        if (headless) {
            options.addArguments("--headless=new","--window-size=1920,1080");
        }
        driver=new ChromeDriver(options);
        if (!headless) {
            // maximize() would shrink a headless window to 800x600
            driver.manage().window().maximize();
        }
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        closeExtensionTabs();
    }

    /** The ad-blocker opens a welcome tab on first start: wait briefly for it, then keep only the main tab. */
    private static void closeExtensionTabs() {
        String main=driver.getWindowHandle();
        try {
            new WebDriverWait(driver, Duration.ofSeconds(5)).until(d -> d.getWindowHandles().size() > 1);
        } catch (TimeoutException noWelcomeTab) {
            // extension did not open a tab (e.g. MV2 extensions are disabled in this Chrome)
        }
        for(String child:new ArrayList<>(driver.getWindowHandles())){
            if(!child.equalsIgnoreCase(main)){
                driver.switchTo().window(child);
                driver.close();
            }
        }
        driver.switchTo().window(main);
    }

    @After
    public static void quit_browser(){
        driver.quit();
    }

}
