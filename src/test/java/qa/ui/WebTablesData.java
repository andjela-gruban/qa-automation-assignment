package qa.ui;

import org.testng.annotations.DataProvider;

public class WebTablesData {

    @DataProvider
    public static Object[][] invalidRecords() {
        return new Object[][] {
            {"userEmail", new WebTableRecord("Ana", "Anic", "invalid-email", "30", "1000", "QA")},
            {"age", new WebTableRecord("Ana", "Anic", "ana@example.com", "ab", "1000", "QA")},
            {"salary", new WebTableRecord("Ana", "Anic", "ana@example.com", "30", "abc", "QA")},
            {"firstName", new WebTableRecord("", "Anic", "ana@example.com", "30", "1000", "QA")}
        };
    }
}
