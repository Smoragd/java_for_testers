package ru.smoragd.mantis.manager;

import io.swagger.client.ApiClient;
import io.swagger.client.ApiException;
import io.swagger.client.Configuration;
import io.swagger.client.api.IssuesApi;
import io.swagger.client.api.UserApi;
import io.swagger.client.auth.ApiKeyAuth;
import io.swagger.client.model.*;
import ru.smoragd.mantis.model.IssueData;
import ru.smoragd.mantis.model.UserData;

import java.util.List;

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
        //используем объект User, чтобы осуществить вызов через API
        IssuesApi apiInstance = new IssuesApi();
        try {
            apiInstance.issueAdd(issue);
        } catch (ApiException e) {
            throw new RuntimeException(e);
        }
    }

    public void registerUser(UserData userData) {
        User user = new User();
        //конвертируем модельный объект UserData в тот, который был сгенерирован автоматически User
        user.setUsername(userData.username());
        user.setEmail(userData.email());
        user.setPassword(userData.password());
        AccessLevel accessLevel = new AccessLevel();
        accessLevel.setName(userData.accessLevel()); // "reporter", "viewer" и тд
        user.setAccessLevel(accessLevel);
        //используем объект User, чтобы осуществить вызов через API
        UserApi apiInstance = new UserApi();
        try {
            UserAddResponse result = apiInstance.userAdd(user);
            System.out.println(result);
        } catch (ApiException e) {
            throw new RuntimeException(e);
        }
    }
}
