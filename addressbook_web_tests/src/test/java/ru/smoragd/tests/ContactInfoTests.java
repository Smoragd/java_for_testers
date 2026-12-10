package ru.smoragd.tests;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import ru.smoragd.model.ContactData;

import java.util.stream.Collectors;
import java.util.stream.Stream;

import static ru.smoragd.manager.ContactHelper.randomPhone;

public class ContactInfoTests extends TestBase {

    @Test
    void testPhones(){
        if (app.hbm().getContactsCountHbm() == 0) {
            app.hbm().createContactHbm(new ContactData()
                    .withFirstname(randomString(10))
                    .withLastname(randomString(15))
                    .withHomePhone(randomPhone())
                    .withMobilePhone(randomPhone())
                    .withWorkPhone(randomPhone()));
        }

        var contacts = app.hbm().getContactListHbm();

/*//Вариант 1: проверка для одного первого попавшегося контакта
        var contact = contacts.get(0);
        //берем в интерфейсе: список телефонов контакта из ячейки
        var phones = app.contacts().getPhones(contact);
        //берем из БД: поток из телефонов, фильтруем пустые, объединяем с разделителем "перенос строки \n"
        var expected = Stream.of(contact.homePhone(), contact.mobilePhone(), contact.workPhone())
                .filter(s -> s != null && !"".equals(s)) //s !== null И s !== ""
                .collect(Collectors.joining("\n"));
        //сравниваем "склеенные" телефоны из БД с тем, что отображается в интерфейсе приложения:
        Assertions.assertEquals(expected, phones);*/

//Вариант 2: проверка для всех контактов - используем словарь <id, phones>
        //превращаем список в поток, собираем элементы в словарь Map
        //в Map передаем 2 функции: одна из Id элемента делает ключ, а вторая записывает значение (телефоны)
        var expected = contacts.stream().collect(Collectors.toMap(
                contact -> contact.id(),
                contact -> {
                    return Stream.of(contact.homePhone(), contact.mobilePhone(), contact.workPhone())
                            .filter(s -> s != null && !"".equals(s)) //s !== null И s !== ""
                            .collect(Collectors.joining("\n"));
                }));
        //создаем словарь <id, phones> из интерфейса
        var phones = app.contacts().getPhones();
        //сравниваем 2 словаря: из БД и из интерфейса
        Assertions.assertEquals(expected, phones);
    }

    @Test
    void testAddress(){
        if (app.hbm().getContactsCountHbm() == 0) {
            app.hbm().createContactHbm(new ContactData()
                    .withFirstname(randomString(10))
                    .withLastname(randomString(15))
                    .withAddress(randomString(20)));
        }

        var contacts = app.hbm().getContactListHbm();

//Проверка для одного первого попавшегося контакта
        var contact = contacts.get(0);
        //берем в интерфейсе: адрес контакта из ячейки
        var address = app.contacts().getAddress(contact);
        //берем из БД: поток из адресов, фильтруем пустые, объединяем с разделителем "перенос строки \n"
        var expected = Stream.of(contact.address())
                .filter(s -> s != null && !"".equals(s)) //s !== null И s !== ""
                .collect(Collectors.joining("\n"));
        //сравниваем "склеенные" адреса из БД с тем, что отображается в интерфейсе приложения:
        Assertions.assertEquals(expected, address);

    }

    @Test
    void testEmails(){
        if (app.hbm().getContactsCountHbm() == 0) {
            app.hbm().createContactHbm(new ContactData()
                    .withFirstname(randomString(10))
                    .withLastname(randomString(15))
                    .withEmail(randomString(20))
                    .withEmail2(randomString(20))
                    .withEmail3(randomString(20)));
        }

        var contacts = app.hbm().getContactListHbm();

//Проверка для одного первого попавшегося контакта
        var contact = contacts.get(0);
        //берем в интерфейсе: имейл контакта из ячейки
        var emails = app.contacts().getEmails(contact);
        //берем из БД: поток из имейлов, фильтруем пустые, объединяем с разделителем "перенос строки \n"
        var expected = Stream.of(contact.email(), contact.email2(), contact.email3())
                .filter(s -> s != null && !"".equals(s)) //s !== null И s !== ""
                .collect(Collectors.joining("\n"));
        //сравниваем "склеенные" адреса из БД с тем, что отображается в интерфейсе приложения:
        Assertions.assertEquals(expected, emails);

    }

}
