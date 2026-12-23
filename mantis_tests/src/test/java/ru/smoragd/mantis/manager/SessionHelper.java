package ru.smoragd.mantis.manager;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class SessionHelper extends HelperBase {

    public SessionHelper(ApplicationManager manager) {
        super(manager);
    }

    public void login(String username, String password) {
        // разлогиниваемся, если уже залогинены
        if (isLoggedIn()) {
            logout();
        }
        //переходим на страницу логина
        manager.driver().get(manager.property("web.baseUrl") + "/login_page.php");
/*        //ждем загрузки
        var wait = new WebDriverWait(manager.driver(), Duration.ofSeconds(5));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("username")));*/
        //вводим данные для логина
        type(By.name("username"), username);
        click(By.cssSelector("input[type='submit']"));
        type(By.name("password"), password);
        click(By.cssSelector("input[type='submit']"));
    }

    public void logout() {
        manager.driver().get(manager.property("web.baseUrl") + "/logout_page.php");
    }

    public boolean isLoggedIn() {
        return isElementPresent(By.cssSelector("span.user-info"));
    }
}
