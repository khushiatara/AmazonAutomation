package tests;

import base.BaseClass;
import utils.ExcelUtil;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

public class AmazonTest extends BaseClass {

    @Test
    public void searchMobileTest() throws Exception {

        // Launch browser and application
        launchBrowser();

        // Read test data from Excel
        String searchText = ExcelUtil.getSearchText();
        String expectedText = ExcelUtil.getExpectedKeyword();

        // Perform search
        enterSearchText(searchText);
        clickSearchButton();

        // Validate search results
        validateSearchResult(expectedText);

        // Apply sorting and capture screenshot
        applyNewestArrivalsSort();
        takeScreenshot("NewestArrivals_Loaded");
    }

    // Enter text into search box
    public void enterSearchText(String text) {
        driver.findElement(By.id("twotabsearchtextbox"))
                .sendKeys(text);
    }

    // Click search button
    public void clickSearchButton() {
        driver.findElement(By.id("nav-search-submit-button"))
                .click();
    }

    // Validate result text using assertion
    public void validateSearchResult(String expectedKeyword) {

        WebElement searchKeyword =
                driver.findElement(
                        By.xpath("//span[contains(@class,'a-color-state')]")
                );

        String actualText = "results for " + searchKeyword.getText().trim();

        System.out.println("Result Text: " + actualText);

        // Static validation
        Assert.assertTrue(actualText.equalsIgnoreCase(expectedKeyword));

        try {
            ExcelUtil.writeResult(actualText, "PASS");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Select 'Newest Arrivals' from sort dropdown
    public void applyNewestArrivalsSort() {

        WebElement dropdown =
                driver.findElement(By.id("s-result-sort-select"));

        Select select = new Select(dropdown);
        List<WebElement> options = select.getOptions();

        boolean found = false;

        for (int i = 0; i < options.size(); i++) {
            if (options.get(i).getText()
                    .equalsIgnoreCase("Newest Arrivals")) {
                found = true;
                break;
            }
        }

        Assert.assertTrue(found);
        select.selectByVisibleText("Newest Arrivals");

        // Wait for results to reload
        waitForLoaderToDisappear();
        System.out.println("Newest Arrivals applied");
    }
}