package ru.smoragd.mantis.manager;

import jakarta.mail.*;
import ru.smoragd.mantis.model.MailMessage;

import java.io.IOException;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;

public class MailHelper extends HelperBase {

    public MailHelper(ApplicationManager manager) {
        super(manager);
    }

    //не возвращает результат, если писем нет
    public List<MailMessage> receive(String username, String password, Duration duration) {
        var start = System.currentTimeMillis();//запоминаем время начала
        while (System.currentTimeMillis() < start + duration.toMillis()) {
            try {
                var inbox = getInbox(username, password);
                inbox.open(Folder.READ_ONLY); // открываем почтовый ящик в режиме READ_ONLY - чтение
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
                inbox.getStore().close(); // закрываем хранилище
                if (result.size()>0){
                    return result; //возвращаем результат, только если список не пустой
                }
            } catch (MessagingException e) {
                throw new RuntimeException(e);
            }
            try {
                Thread.sleep(1000); //ждем 1 сек между итерациями цикла проверки почты
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
        throw new RuntimeException("No mail");
    }

    private static Folder getInbox(String username, String password) {
        try {
            var session = Session.getInstance(new Properties());//создаем сессию для работы с почтовым сервером
            Store store = session.getStore("pop3");//в сессии получаем доступ к хранилищу почты по протоколу pop3
            store.connect("localhost", username, password);//устанавливаем соединение: указываем хост, юзера и пароль
            var inbox = store.getFolder("INBOX");//открываем почтовый ящик - у pop3 он только один - INBOX
            return inbox;
        } catch (MessagingException e) {
            throw new RuntimeException(e);
        }

    }

    //метод очистки почтового ящика
    public void drain(String username, String password){

        try {
            var inbox = getInbox(username, password);
            inbox.open(Folder.READ_WRITE); // открываем почтовый ящик в режиме READ_WRITE - чтение и запись
            Arrays.stream(inbox.getMessages()).forEach(m -> {
                        try {
                            m.setFlag(Flags.Flag.DELETED, true);//помечаем все письма как DELETED
                        } catch (MessagingException e) {
                            throw new RuntimeException(e);
                        }
                    });
            inbox.close(); // закрываем ящик
            inbox.getStore().close(); // закрываем хранилище
        } catch (MessagingException e) {
            throw new RuntimeException(e);
        }
    }

    //возвращает количество писем, даже если 0
    public int getMessageCount(String username, String password) {
        try {
            var inbox = getInbox(username, password);
            inbox.open(Folder.READ_ONLY);
            var count = inbox.getMessageCount();
            inbox.close();
            inbox.getStore().close();
            return count;
        } catch (MessagingException e) {
            throw new RuntimeException(e);
        }
    }
}
