package ru.smoragd.mantis.manager;

import org.openqa.selenium.By;

public class IssueHelper extends HelperBase {

    public IssueHelper(ApplicationManager manager) {
        super(manager);
    }

    public boolean isIssuePresent(String summary) {
        manager.driver().get(manager.property("web.baseUrl") + "/view_all_bug_page.php");
        var rows = manager.driver().findElements(By.xpath(
                String.format("//td[@class='column-summary']//a[contains(text(), '%s')]", summary)
        ));
        return !rows.isEmpty();
    }
}
