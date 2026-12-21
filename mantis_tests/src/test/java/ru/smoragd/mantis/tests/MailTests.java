package ru.smoragd.mantis.tests;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.regex.Pattern;

import static ru.smoragd.mantis.common.CommonFunctions.extractUrl;
import static ru.smoragd.mantis.common.CommonFunctions.randomString;

public class MailTests extends TestBase {

    @Test
    void canReceiveEmail() {
        var messages = app.mail().receive("user1@localhost", "password", Duration.ofSeconds(10));
        Assertions.assertEquals(1, messages.size());
        System.out.println(messages);
    }

    @Test
    void canDrainInbox() {
        app.mail().drain("user1@localhost", "password");
        var count = app.mail().getMessageCount("user1@localhost", "password");
        Assertions.assertEquals(0, count);
    }

    @Test
    void canDrainInboxApi() {
        app.jamesApi().drainMailbox("user1@localhost", "INBOX");
        var count = app.mail().getMessageCount("user1@localhost", "password");
        Assertions.assertEquals(0, count);
    }

    @Test
    void canExtractUrl() {
        //получаем почту
        var messages = app.mail().receive("user1@localhost", "password", Duration.ofSeconds(10));
        //берем текст первого письма
        var text = messages.get(0).content();

/*        // РЕГУЛЯРНЫЕ ВЫРАЖЕНИЯ - 2 класса Java: Pattern И Matcher
        // Pattern ищет соответствие шаблону
        // \\s значит пробел, а \\S значит НЕ пробел, * значит бесконечное количество (т.е. все символы)
        //то есть ищем в письме весь текст, начинающийся на http:// и до первого пробела/переноса строки
        var pattern = Pattern.compile("http://\\S*");
        //применяем шаблон к тексту письма
        var matcher = pattern.matcher(text);
        if(matcher.find()) {
            var url = text.substring(matcher.start(), matcher.end());//ищем начало и конец найденного фрагмента (ссылки)
            System.out.println(url);
        }*/

        var url = extractUrl(text);
        // проверяем, что ссылка найдена и начинается с http://
        Assertions.assertNotNull(url);
        Assertions.assertTrue(url.startsWith("http://"));
        System.out.println(url);
    }

}
