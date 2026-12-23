package ru.smoragd.mantis.tests;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import ru.smoragd.mantis.model.IssueData;

import static ru.smoragd.mantis.common.CommonFunctions.randomString;

public class IssueCreationTests extends TestBase {

    @Test
    void canCreateIssueRest(){
        var summary = randomString(10);
        var description = randomString(50);
        app.rest().createIssue(new IssueData()
                .withSummary(summary)
                .withDescription(description)
                .withProject(1L)); //id category по умолчанию в конструкторе = 1

        //логин в браузере под админом, чтобы view_all_bug_page.php открылась
        app.session().login("administrator", "root");
        Assertions.assertTrue(app.issue().isIssuePresent(summary),
                "Issue with summary='" + summary + "' is NOT found");
        System.out.println("Issue with summary='" + summary + "' is found");
    }

    @Test
    void canCreateIssueSoap(){
        var summary = randomString(10);
        var description = randomString(50);
        app.soap().createIssue(new IssueData()
                .withSummary(summary)
                .withDescription(description)
                .withProject(1L)); //id category по умолчанию в конструкторе = 1

        //логин в браузере под админом, чтобы view_all_bug_page.php открылась
        app.session().login("administrator", "root");
        Assertions.assertTrue(app.issue().isIssuePresent(summary),
                "Issue with summary='" + summary + "' is NOT found");
        System.out.println("Issue with summary='" + summary + "' is found");
    }
}
