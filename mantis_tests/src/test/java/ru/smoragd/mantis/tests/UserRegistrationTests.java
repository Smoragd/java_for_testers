package ru.smoragd.mantis.tests;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import ru.smoragd.mantis.model.IssueData;
import ru.smoragd.mantis.model.UserData;

import java.time.Duration;

import static ru.smoragd.mantis.common.CommonFunctions.extractUrl;
import static ru.smoragd.mantis.common.CommonFunctions.randomString;

public class UserRegistrationTests extends TestBase{

    @Test
    void canRegisterUser() {
        var username = randomString(8);
        var email = String.format("%s@localhost", username);
        var password = "password";
        //создаем пользователя (адрес) на почтовом сервере с этим email (JamesHelper) через интерфейс командной строки Cli
        app.jamesCli().addUser(email, password);

        //заполняем форму создания в браузере, отправляем (браузер, UserRegistrationHelper)
        app.userRegistration().initUserRegistration(username, email);
        //ждем почту на этот адрес (MailHelper)
        var messages = app.mail().receive(email, password, Duration.ofSeconds(10));
        //извлекаем ссылку из письма
        var url = extractUrl(messages.get(0).content());
        //проходим по ссылке в браузере и завершаем регистрацию пользователя (браузер, UserRegistrationHelper)
        app.userRegistration().completeUserRegistration(url, username, password);
        //проверяем, что пользователь может залогиниться (HttpSessionHelper)
        app.http().login(username, password);
        Assertions.assertTrue(app.http().isLoggedIn());
    }

    @Test
    void canRegisterUserByAdmin() {
        var username = randomString(8);
        var email = String.format("%s@localhost", username);
        var password = "password";
        //создаем юзера (email) в James через интерфейс командной строки Cli
        app.jamesCli().addUser(email, password);

        app.userRegistration().initUserRegistrationByAdmin(username, email);

        var messages = app.mail().receive(email, password, Duration.ofSeconds(10));
        var url = extractUrl(messages.get(0).content());

        app.userRegistration().completeUserRegistration(url, username, password);

        app.http().login(username, password);
        Assertions.assertTrue(app.http().isLoggedIn());
    }

    @Test
    void canRegisterUserByAdminApi() {
        var username = randomString(8);
        var email = String.format("%s@localhost", username);
        var password = "password";
        //создаем юзера (email) в James через API - удаленный программный интерфейс
        app.jamesApi().addUser(email, password);
        System.out.println("Создан пользователь в James: " + email);

        //проверяем, что юзер реально появился в списке James
        var users = app.jamesApi().listUsers();
        Assertions.assertTrue(users.contains(email), "Пользователь " + email + " не найден в списке James");

        app.userRegistration().initUserRegistrationByAdmin(username, email);

        var messages = app.mail().receive(email, password, Duration.ofSeconds(10));
        var url = extractUrl(messages.get(0).content());

        app.userRegistration().completeUserRegistration(url, username, password);

        app.http().login(username, password);
        Assertions.assertTrue(app.http().isLoggedIn());
    }

    @Test
    void canRegisterUserRestApi(){
        var username = randomString(8);
        var email = String.format("%s@localhost", username);
        var password = "password";
        //создаем юзера (email) в James через API - удаленный программный интерфейс
        app.jamesApi().addUser(email, password);
        System.out.println("Создан пользователь в James: " + email);

        //регистрируем пользователя через REST API Mantis
        app.rest().registerUser(new UserData()
                .withUsername(username)
                .withEmail(email)
                .withPassword(password)
                .withAccessLevel("reporter"));

        var messages = app.mail().receive(email, password, Duration.ofSeconds(10));
        var url = extractUrl(messages.get(0).content());

        app.userRegistration().completeUserRegistration(url, username, password);

        app.http().login(username, password);
        Assertions.assertTrue(app.http().isLoggedIn());
    }
}
