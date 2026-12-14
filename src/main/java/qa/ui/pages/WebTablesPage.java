package qa.ui.pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;

import qa.ui.UiConfig;
import qa.ui.WebTableRecord;

public class WebTablesPage extends BasePage {

    private static final String URL = UiConfig.BASE_URL + "/webtables";
    private static final By ADD_BUTTON = By.id("addNewRecordButton");
    private static final By FIRST_NAME = By.id("firstName");
    private static final By LAST_NAME = By.id("lastName");
    private static final By EMAIL = By.id("userEmail");
    private static final By AGE = By.id("age");
    private static final By SALARY = By.id("salary");
    private static final By DEPARTMENT = By.id("department");
    private static final By SUBMIT_BUTTON = By.id("submit");

    public void open() {
        driver.get(URL);
    }

    public void addRecord(WebTableRecord record) {
        click(ADD_BUTTON);
        type(FIRST_NAME, record.firstName());
        type(LAST_NAME, record.lastName());
        type(EMAIL, record.email());
        type(AGE, record.age());
        type(SALARY, record.salary());
        type(DEPARTMENT, record.department());
        click(SUBMIT_BUTTON);
    }

    public boolean isFormOpen() {
        return isDisplayed(SUBMIT_BUTTON);
    }

    public boolean isFieldValid(String fieldId) {
        return (Boolean) ((JavascriptExecutor) driver).executeScript(
                "return arguments[0].checkValidity();",
                waitForVisible(By.id(fieldId)));
    }

    public boolean isRowDisplayed(String email) {
        return isDisplayed(rowLocator(email));
    }

    public List<String> getRowValues(String email) {
        return waitForVisible(rowLocator(email))
                .findElements(By.tagName("td")).stream()
                .limit(6)
                .map(WebElement::getText)
                .toList();
    }

    private By rowLocator(String email) {
        return By.xpath("//tbody/tr[td[text()='" + email + "']]");
    }
}
