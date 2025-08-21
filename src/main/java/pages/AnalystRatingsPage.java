package pages;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import java.util.List;



public class AnalystRatingsPage {
    private WebDriver driver;
    public AnalystRatingsPage(WebDriver driver) {

        this.driver = driver;

    }

    private By analystRatingsTable = By.xpath("//h2[contains(text(),'Analyst Ratings')]/ancestor::div[contains(@class,'mb-10') or contains(@class,'mb-16')]//table");
    private By showMoreButton = By.xpath("//div[contains(text(),'Show More')]");
    private By tableRows = By.xpath("//h2[contains(text(),'Analyst Ratings')]/ancestor::div[contains(@class,'mb-10') or contains(@class,'mb-16')]//table/tbody/tr");
    private By tableHeaderColumns = By.xpath("//h2[contains(text(),'Analyst Ratings')]/ancestor::div[contains(@class,'mb-10') or contains(@class,'mb-16')]//table/thead/tr/th");
    private By articleIcons = By.xpath("//h2[contains(text(),'Analyst Ratings')]/ancestor::div[contains(@class,'mb-10') or contains(@class,'mb-16')]//table//a");

    public boolean isTableDisplayed() {

        return !driver.findElements(analystRatingsTable).isEmpty();

    }

    public boolean isShowMoreButtonVisible() {

        return !driver.findElements(showMoreButton).isEmpty();

    }

    public void clickShowMoreButton() {

        driver.findElement(showMoreButton).click();

    }

    public List<WebElement> getTableRows() {

        return driver.findElements(tableRows);

    }

    public List<WebElement> getTableHeaderColumns() {

        return driver.findElements(tableHeaderColumns);

    }

    public void clickFirstArticleIcon() {

        driver.findElements(articleIcons).get(0).click();

    }

    public List<WebElement> getCellsInRow(WebElement row) {

        return row.findElements(By.tagName("td"));

    }

    public String getFirmNameFromRow(WebElement row) {

        return row.findElement(By.xpath("./td[1]")).getText().trim();

    }

    public String getPositionFromRow(WebElement row) {

        return row.findElement(By.xpath("./td[3]")).getText().trim();

    }

    public String getPriceTargetFromRow(WebElement row) {

        return row.findElement(By.xpath("./td[4]")).getText().trim();

    }

}