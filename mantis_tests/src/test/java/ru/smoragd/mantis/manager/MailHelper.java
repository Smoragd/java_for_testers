package ru.smoragd.mantis.manager;

import jakarta.mail.*;
import org.openqa.selenium.WebDriver;
import ru.smoragd.mantis.model.MailMessage;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;

public class MailHelper extends HelperBase {

    public MailHelper(ApplicationManager manager) {
        super(manager);
    }

    public List<MailMessage> receive(String username, String password) {
        try {
            var session = Session.getInstance(new Properties()); //создаем сессию для работы с почтовым сервером
            //в рамках сессии получаем доступ к хранилищу почты по протоколу pop3
            Store store = session.getStore("pop3");
            store.connect("localhost", username, password); //устанавливаем соединение: указываем хост, пользователя и пароль
            var inbox = store.getFolder("INBOX"); //открываем почтовый ящик - у pop3 он только один - INBOX
            inbox.open(Folder.READ_ONLY); // открываем почтовый ящик в режиме READ_ONLY
            var messages = inbox.getMessages(); // получаем массив писем

            // полученный массив сообщений преобразуем в модельные объекты класса MailMessage
            var result = Arrays.stream(messages)
                    .map(m -> {
                        try {
                            return new MailMessage()
                                    .withFrom(m.getFrom()[0].toString())
                                    .withContent((String) m.getContent());//приводим содержимое письма к типу String
                        } catch (MessagingException | IOException e) {
                            throw new RuntimeException(e);
                        }
                    })
                    .toList();
            
            inbox.close(); // закрываем ящик
            store.close(); // закрываем хранилище
            return result;
        } catch (MessagingException e) {
            throw new RuntimeException(e);
        }
    }
}
