package ru.smoragd.mantis.tests;

import org.junit.jupiter.api.Test;
import ru.smoragd.mantis.model.IssueData;

import static ru.smoragd.mantis.common.CommonFunctions.randomString;

public class IssueCreationTests extends TestBase {

    @Test
    void canCreateIssue(){
        app.rest().createIssue(new IssueData()
                .withSummary(randomString(10))
                .withDescription(randomString(50))
                .withProject(1L)); //id category по умолчанию в конструкторе = 1
    }
}
