package ru.smoragd.mantis.manager;

import io.swagger.client.ApiClient;
import io.swagger.client.ApiException;
import io.swagger.client.Configuration;
import io.swagger.client.api.IssuesApi;
import io.swagger.client.auth.ApiKeyAuth;
import io.swagger.client.model.Identifier;
import io.swagger.client.model.Issue;
import io.swagger.client.model.Project;
import ru.smoragd.mantis.model.IssueData;

public class RestApiHelper extends HelperBase{

    public RestApiHelper(ApplicationManager manager) {
        super(manager);
        ApiClient defaultClient = Configuration.getDefaultApiClient();
        //строка добавляет index.php в базовый путь. При указании правильного пути в swagger.json эта строка не нужна
        //defaultClient.setBasePath(manager.property("web.baseUrl") + "/api/rest/index.php");
        ApiKeyAuth Authorization = (ApiKeyAuth) defaultClient.getAuthentication("Authorization");
        Authorization.setApiKey(manager.property("apiKey"));
    }

    public void createIssue(IssueData issueData) {
        Issue issue = new Issue();
        //конвертируем модельный объект IssueData в тот, который был сгенерирован автоматически Issue
        issue.setSummary(issueData.summary());
        issue.setDescription(issueData.description());
        issue.setSummary(issueData.summary());
        var projectId = new Identifier();
        projectId.setId(issueData.project());
        issue.setProject(projectId);
        var categoryId = new Identifier();
        categoryId.setId(issueData.category());
        issue.setCategory(categoryId);

        //используем объект Issue, чтобы осуществить вызов через API
        IssuesApi apiInstance = new IssuesApi();
        try {
            apiInstance.issueAdd(issue);
        } catch (ApiException e) {
            throw new RuntimeException(e);
        }
    }
}
