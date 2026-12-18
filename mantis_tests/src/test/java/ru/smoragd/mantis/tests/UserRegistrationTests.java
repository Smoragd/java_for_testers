package ru.smoragd.mantis.tests;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.regex.Pattern;

import static ru.smoragd.mantis.common.CommonFunctions.randomString;

public class UserRegistrationTests extends TestBase{

    @Test
    void canRegisterUser() {
        var username = randomString(8);
        var email = String.format("%s@localhost", username);
        var password = "password";

        //создаем пользователя (адрес) на почтовом сервере с этим email (JamesHelper)
        app.jamesCli().addUser(email, password);
        //заполняем форму создания в браузере, отправляем (браузер, UserRegistrationHelper)
        app.userRegistration().initUserRegistration(username, email);
        //ждем почту на этот адрес (MailHelper)
        var messages = app.mail().receive(email, password, Duration.ofSeconds(10));
        //извлекаем ссылку из письма
        var text = messages.get(0).content();
        var pattern = Pattern.compile("http://\\S*");
        var matcher = pattern.matcher(text);
        String url = null;
        if(matcher.find()) {
            url = text.substring(matcher.start(), matcher.end());
            System.out.println(url);
        }
        Assertions.assertNotNull(url, "В письме не найдена ссылка для подтверждения");
        //проходим по ссылке в браузере и завершаем регистрацию пользователя (браузер, UserRegistrationHelper)
        app.userRegistration().completeUserRegistration(url, username, password);
        //проверяем, что пользователь может залогиниться (HttpSessionHelper)
        app.http().login(username, password);
        Assertions.assertTrue(app.http().isLoggedIn());
    }
}
