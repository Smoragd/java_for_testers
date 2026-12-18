package ru.smoragd.mantis.tests;

import org.junit.jupiter.api.Test;

public class UserRegistrationTests extends TestBase{

    @Test
    void canRegisterUser(String username) {
        var email = String.format("%s@localhost", username);
        //создать пользователя (адрес) на почтовом сервере с этим email (JamesHelper)

        //открыть браузер и заполнить форму создания, отправить (браузер, UserRegistrationHelper)

        //ждем почту на этот адрес (MailHelper)

        //извлекаем ссылку из письма

        //в браузере проходим по ссылке и завершаем регистрацию пользователя (браузер, UserRegistrationHelper)

        //проверяем, что пользователь может залогиниться (HttpSessionHelper)

    }
}
