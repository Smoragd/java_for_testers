package ru.smoragd.mantis.manager;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class UserRegistrationHelper extends HelperBase {

    public UserRegistrationHelper(ApplicationManager manager) {
        super(manager);
    }

    public void initUserRegistration(String username, String email) {
        if (!manager.driver().getCurrentUrl().contains("login_page.php")) {
            manager.driver().get(manager.property("web.baseUrl") + "/login_page.php");
        }
        click(By.linkText("Signup for a new account"));
        type(By.name("username"), username);
        type(By.name("email"), email);
        click(By.cssSelector("input[type='submit'][value='Signup']"));
    }

    public void completeUserRegistration(String url, String username, String password) {
        //переходим по ссылке из письма
        manager.driver().get(url);
        //ждем, пока отобразится надпись на странице
        var wait = new WebDriverWait(manager.driver(), Duration.ofSeconds(5));
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[contains(text(), 'Your account information has been verified')]")
        ));
        type(By.name("realname"), username);
        type(By.name("password"), password);
        type(By.name("password_confirm"), password);
        click(By.xpath("//button[contains(., 'Update User')]"));
    }

}
