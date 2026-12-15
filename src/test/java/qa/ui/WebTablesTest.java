package qa.ui;

import java.util.List;

import org.testng.Assert;
import org.testng.annotations.Test;

import qa.ui.pages.WebTablesPage;

public class WebTablesTest extends BaseTest {

    @Test
    public void shouldAddValidRecord() {
        WebTablesPage page = new WebTablesPage();
        WebTableRecord record = new WebTableRecord(
                "Ana", "Anic", "ana@example.com", "30", "1000", "QA");

        page.open();
        page.addRecord(record);
        Assert.assertEquals(page.getRowValues(record.email()), List.of(
                record.firstName(), record.lastName(), record.age(),
                record.email(), record.salary(), record.department()));
    }

    @Test(dataProvider = "invalidRecords", dataProviderClass = WebTablesData.class)
    public void shouldNotAddInvalidRecord(String invalidField, WebTableRecord record) {
        WebTablesPage page = new WebTablesPage();

        page.open();
        page.addRecord(record);

        Assert.assertTrue(page.isFormOpen(), "Form should stay open");
        Assert.assertFalse(page.isFieldValid(invalidField), invalidField + " should be invalid");
        Assert.assertFalse(page.isRowDisplayed(record.email()), "Record should not be added");
    }

    @Test
    public void shouldNotEditRecordWithInvalidEmail() {
        WebTablesPage page = new WebTablesPage();
        WebTableRecord record = new WebTableRecord(
                "Marko", "Markovic", "marko@example.com", "35", "2000", "Dev");

        page.open();
        page.addRecord(record);
        page.editEmail(record.email(), "invalid-email");

        Assert.assertTrue(page.isFormOpen(), "Form should stay open");
        Assert.assertFalse(page.isFieldValid("userEmail"), "Email should be invalid");
        Assert.assertTrue(page.isRowDisplayed(record.email()), "Old email should stay in the table");
        Assert.assertFalse(page.isRowDisplayed("invalid-email"), "Invalid email should not be saved");
    }

    @Test
    public void shouldNotAddRecordWhenFormIsClosed() {
        WebTablesPage page = new WebTablesPage();
        WebTableRecord record = new WebTableRecord(
                "Jovana", "Jovanovic", "jovana@example.com", "28", "1500", "HR");

        page.open();
        page.fillForm(record);
        page.closeForm();

        Assert.assertFalse(page.isRowDisplayed(record.email()), "Record should not be added");
    }
}
