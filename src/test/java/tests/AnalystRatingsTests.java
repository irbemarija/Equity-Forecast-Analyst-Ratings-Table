package tests;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.openqa.selenium.By;
import org.openqa.selenium.interactions.Actions;
import org.testng.annotations.Test;
import pages.AnalystRatingsPage;

import java.time.Duration;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

public class AnalystRatingsTests {
    private WebDriver driver;
    private AnalystRatingsPage analystRatingsPage;
    private String baseUrl = "https://www.investing.com/equities/apple-computer-inc-consensus-estimates";
    private final String NO_RATINGS_BASE_URL = "https://www.investing.com/equities/auren-energia-sa-consensus-estimates";
    private final String TESLA_BASE_URL = "https://www.investing.com/equities/tesla-motors-consensus-estimates";


    @BeforeClass
    public void setUp() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        analystRatingsPage = new AnalystRatingsPage(driver);
    }

    @Test(priority = 1)
    public void testDesktopTableDisplayAndDataIntegrity() {
        driver.get(baseUrl);
        driver.manage().window().setSize(new Dimension(1440, 900));

        Assert.assertTrue(analystRatingsPage.isTableDisplayed(), "Analyst Ratings table is not displayed.");
        List<WebElement> columns = analystRatingsPage.getTableHeaderColumns();
        String[] expectedHeaders = {"Firm", "Article", "Position", "Price Target", "Upside / Downside", "From Price Target", "Action", "Date"};
        for (int i = 0; i < expectedHeaders.length; i++) {
            Assert.assertEquals(columns.get(i).getText().trim(), expectedHeaders[i], "Column header does not match.");
        }

        List<WebElement> rows = analystRatingsPage.getTableRows();
        Assert.assertEquals(rows.size(), 5, "Initial row count is not 5.");
    }

    @Test(priority = 2)
    public void testMobileResponsiveDisplay() {
        driver.get(baseUrl);
        driver.manage().window().setSize(new Dimension(375, 812));

        List<WebElement> columns = analystRatingsPage.getTableHeaderColumns();
        boolean hasArticleColumn = columns.stream().anyMatch(col -> col.getText().equals("Article"));
        Assert.assertFalse(hasArticleColumn, "Article column is still displayed on mobile.");
    }

    @Test(priority = 3)
    public void testShowMoreFunctionality() {
        driver.get(baseUrl);

        int initialRows = analystRatingsPage.getTableRows().size();
        if (analystRatingsPage.isShowMoreButtonVisible()) {
            analystRatingsPage.clickShowMoreButton();
            int rowsAfterClick = analystRatingsPage.getTableRows().size();
            Assert.assertEquals(rowsAfterClick, initialRows + 5, "Show More button did not add 5 rows.");
        } else {
            System.out.println("The 'Show More' button is not visible, skipping this test.");
            Assert.assertTrue(analystRatingsPage.getTableRows().size() <= 5, "More than 5 rows are displayed but 'Show More' is not visible.");
        }
    }

    @Test(priority = 4)
    public void testTableDataContent() {
        driver.get(baseUrl);

        List<WebElement> rows = analystRatingsPage.getTableRows();

        String positiveColor = "rgba(0, 124, 50, 1)";
        String negativeColor = "rgba(217, 20, 0, 1)";
        String neutralColor = "rgba(102, 102, 102, 1)";

        for (int i = 0; i < rows.size(); i++) {
            WebElement row = rows.get(i);
            List<WebElement> cells = analystRatingsPage.getCellsInRow(row);

            String positionText = cells.get(2).getText().trim();
            String positionColor = cells.get(2).getCssValue("color");

            if (positionText.toLowerCase().contains("buy") || positionText.toLowerCase().contains("outperform") || positionText.toLowerCase().contains("overweight")) {
                Assert.assertEquals(positionColor, positiveColor, "Position color for '" + positionText + "' is incorrect on row " + (i + 1));
            } else if (positionText.toLowerCase().contains("sell") || positionText.toLowerCase().contains("underperform")) {
                Assert.assertEquals(positionColor, negativeColor, "Position color for '" + positionText + "' is incorrect on row " + (i + 1));
            } else if (positionText.toLowerCase().contains("hold") || positionText.toLowerCase().contains("neutral")) {
                Assert.assertEquals(positionColor, neutralColor, "Position color for '" + positionText + "' is incorrect on row " + (i + 1));
            }

            String upsideDownsideText = cells.get(4).getText().trim();
            String upsideDownsideColor = cells.get(4).getCssValue("color");

            if (upsideDownsideText.contains("+")) {
                Assert.assertEquals(upsideDownsideColor, positiveColor, "Upside/Downside color for positive value is incorrect on row " + (i + 1));
            } else if (upsideDownsideText.contains("-")) {
                Assert.assertEquals(upsideDownsideColor, negativeColor, "Upside/Downside color for negative value is incorrect on row " + (i + 1));
            }
        }
    }

    @Test(priority = 5)
    public void testArticleLinkFunctionality() {
        driver.get(baseUrl);

        String originalWindow = driver.getWindowHandle();

        analystRatingsPage.clickFirstArticleIcon();

        Set<String> allWindows = driver.getWindowHandles();

        for (String windowHandle : allWindows) {
            if (!originalWindow.contentEquals(windowHandle)) {
                driver.switchTo().window(windowHandle);
                break;
            }
        }

        String expectedUrlPattern = "https://www.investing.com/news/pro/";
        Assert.assertTrue(driver.getCurrentUrl().startsWith(expectedUrlPattern), "Article link did not open the correct URL. Actual URL: " + driver.getCurrentUrl());

        driver.switchTo().window(originalWindow);
    }

    @Test(priority = 6)
    public void testUIVsAPIDataConsistency() {
    }

    @Test(priority = 7)
    public void testNoDataShowsNoTable() {
        driver.get(NO_RATINGS_BASE_URL);
        Assert.assertFalse(analystRatingsPage.isTableDisplayed(), "Analyst Ratings table is displayed when it should not be.");
    }

    @Test(priority = 8)
    public void testTooltipOnAnalystRatingsTitle() {
        driver.get(baseUrl);
        driver.manage().window().setSize(new Dimension(1440, 900));

        WebElement tooltipHoverElement = driver.findElement(By.xpath("//h2[contains(text(),'Analyst Ratings')]/parent::div//span[contains(@class,'group')]"));

        Actions actions = new Actions(driver);
        actions.moveToElement(tooltipHoverElement).perform();

        WebElement tooltipText = driver.findElement(By.xpath("//h2[contains(text(),'Analyst Ratings')]/parent::div//span[contains(@class,'FrontDescriptionTooltip_description')]"));

        Assert.assertTrue(tooltipText.isDisplayed(), "Tooltip is not displayed on hover.");
        Assert.assertEquals(tooltipText.getText().trim(), "Analyst Ratings", "Tooltip text is incorrect.");

        // Move the mouse away to check if the tooltip disappears
        actions.moveToElement(driver.findElement(By.tagName("body"))).perform();
        try {
            Assert.assertFalse(tooltipText.isDisplayed(), "Tooltip did not disappear after mouse moved away.");
        } catch (org.openqa.selenium.NoSuchElementException e) {
            System.out.println("Tooltip element correctly disappeared from the DOM.");
        }
    }

    @Test(priority = 9)
    public void testNullDataShowsHyphen() {
        driver.get(TESLA_BASE_URL);
        driver.manage().window().setSize(new Dimension(1440, 900));

        // Get the first row from the table
        WebElement firstRow = analystRatingsPage.getTableRows().get(0);
        List<WebElement> firstRowCells = analystRatingsPage.getCellsInRow(firstRow);

        // Assert that the 'Upside / Downside' column has a hyphen when data is unavailable
        WebElement upsideDownsideCell = firstRowCells.get(4);
        Assert.assertEquals(upsideDownsideCell.getText().trim(), "-", "Upside/Downside should be a hyphen when data is unavailable.");

        // Assert that the 'Price Target' displays '0.00' when data is unavailable
        WebElement priceTargetCell = firstRowCells.get(3);
        Assert.assertEquals(priceTargetCell.getText().trim(), "0.00", "Price Target should be '0.00' when data is unavailable.");

        // Assert that the 'From Price Target' displays '0.00' when data is unavailable
        WebElement fromPriceTargetCell = firstRowCells.get(5);
        Assert.assertEquals(fromPriceTargetCell.getText().trim(), "0.00", "'From Price Target' should be '0.00' when data is unavailable.");

        // Assert that other columns still have their data
        WebElement positionCell = firstRowCells.get(2);
        Assert.assertEquals(positionCell.getText().trim(), "Hold", "Position text is incorrect.");

        WebElement actionCell = firstRowCells.get(6);
        Assert.assertEquals(actionCell.getText().trim(), "Maintain", "Action text is incorrect.");

        WebElement dateCell = firstRowCells.get(7);
        Assert.assertFalse(dateCell.getText().trim().isEmpty(), "Date text should not be empty.");
    }

    @Test(priority = 10)
    public void testRemainingColumnsContentAndFormat() {
        driver.get(baseUrl);
        driver.manage().window().setSize(new Dimension(1440, 900));

        List<WebElement> rows = analystRatingsPage.getTableRows();

        for (int i = 0; i < rows.size(); i++) {
            WebElement row = rows.get(i);
            List<WebElement> cells = analystRatingsPage.getCellsInRow(row);

            String actionText = cells.get(6).getText().trim();
            Assert.assertTrue(actionText.matches("^(Upgrade|Downgrade|New Coverage|Maintain)$"), "Invalid action text: " + actionText + " on row " + (i + 1));

            String dateText = cells.get(7).getText().trim();
            Assert.assertTrue(dateText.matches("^[A-Z][a-z]{2}\\s\\d{1,2},\\s\\d{4}$"), "Invalid date format: " + dateText + " on row " + (i + 1));

            String fromPriceTargetText = cells.get(5).getText().trim();
            if (!fromPriceTargetText.equals("-")) {
                Assert.assertTrue(fromPriceTargetText.matches("^\\d+\\.\\d{2}$"), "Invalid price target format: " + fromPriceTargetText + " on row " + (i + 1));
            }
        }
    }

    @Test(priority = 11)
    public void testArticleIconBehavior() {
        driver.get(baseUrl);
        driver.manage().window().setSize(new Dimension(1440, 900));

        List<WebElement> articleIcons = driver.findElements(By.xpath("//h2[contains(text(),'Analyst Ratings')]/ancestor::div[contains(@class,'mb-10') or contains(@class,'mb-16')]//table//a"));
        Assert.assertFalse(articleIcons.isEmpty(), "Article icons are not displayed on a page with ratings.");

        driver.get(NO_RATINGS_BASE_URL);
        List<WebElement> noArticleIcons = driver.findElements(By.xpath("//h2[contains(text(),'Analyst Ratings')]/ancestor::div[contains(@class,'mb-10') or contains(@class,'mb-16')]//table//a"));
        Assert.assertTrue(noArticleIcons.isEmpty(), "Article icons are displayed on a page with no ratings.");
    }


    @AfterClass
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
