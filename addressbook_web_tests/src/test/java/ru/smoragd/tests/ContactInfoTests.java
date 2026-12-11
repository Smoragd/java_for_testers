package ru.smoragd.tests;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import ru.smoragd.manager.ContactHelper;
import ru.smoragd.model.ContactData;

import java.util.stream.Collectors;
import java.util.stream.Stream;

import static ru.smoragd.manager.ContactHelper.randomPhone;

public class ContactInfoTests extends TestBase {

    @Test
    void testPhonesMainToDb(){
        if (app.hbm().getContactsCountHbm() == 0) {
            app.hbm().createContactHbm(new ContactData()
                    .withFirstname(randomString(10))
                    .withLastname(randomString(15))
                    .withHomePhone(randomPhone())
                    .withMobilePhone(randomPhone())
                    .withWorkPhone(randomPhone())
                    .withAddress(randomString(20))
                    .withEmail(randomString(20))
                    .withEmail2(randomString(20))
                    .withEmail3(randomString(20)));
        }
        var contacts = app.hbm().getContactListHbm();

//Вариант 1: проверка для одного первого попавшегося контакта
        var contact1 = contacts.get(0);
        //берем в интерфейсе: список телефонов контакта из ячейки
        var phones1 = app.contacts().getPhonesMain(contact1);
        //берем из БД: поток из телефонов, фильтруем пустые, объединяем с разделителем "перенос строки \n"
        var expected1 = Stream.of(contact1.homePhone(), contact1.mobilePhone(), contact1.workPhone())
                .filter(s -> s != null && !"".equals(s)) //s !== null И s !== ""
                .collect(Collectors.joining("\n"));
        //вывод на экран
        System.out.println("Main: [" + phones1 + "]");
        System.out.println("DB: [" + expected1 + "]");
        //сравниваем "склеенные" телефоны из БД с тем, что отображается в интерфейсе приложения:
        Assertions.assertEquals(expected1, phones1);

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
        var phones = app.contacts().getPhonesMain();
        //вывод на экран
        System.out.println("Main: [" + phones + "]");
        System.out.println("DB: [" + expected + "]");
        //сравниваем 2 словаря: из БД и из интерфейса
        Assertions.assertEquals(expected, phones);
    }

    @Test
    void testAddressMainToDb(){
        if (app.hbm().getContactsCountHbm() == 0) {
            app.hbm().createContactHbm(new ContactData()
                    .withFirstname(randomString(10))
                    .withLastname(randomString(15))
                    .withHomePhone(randomPhone())
                    .withMobilePhone(randomPhone())
                    .withWorkPhone(randomPhone())
                    .withAddress(randomString(20))
                    .withEmail(randomString(20))
                    .withEmail2(randomString(20))
                    .withEmail3(randomString(20)));
        }
        var contacts = app.hbm().getContactListHbm();
//Проверка для одного первого попавшегося контакта
        var contact = contacts.get(0);
        //берем в интерфейсе: адрес контакта из ячейки
        var address = app.contacts().getAddressMain(contact);
        //берем из БД: поток из адресов, фильтруем пустые, объединяем с разделителем "перенос строки \n"
        var expected = Stream.of(contact.address())
                .filter(s -> s != null && !"".equals(s)) //s !== null И s !== ""
                .collect(Collectors.joining("\n"));
        //вывод на экран
        System.out.println("Main: [" + address + "]");
        System.out.println("DB: [" + expected + "]");
        //сравниваем "склеенные" адреса из БД с тем, что отображается в интерфейсе приложения:
        Assertions.assertEquals(expected, address);
    }

    @Test
    void testEmailsMainToDb(){
        if (app.hbm().getContactsCountHbm() == 0) {
            app.hbm().createContactHbm(new ContactData()
                    .withFirstname(randomString(10))
                    .withLastname(randomString(15))
                    .withHomePhone(randomPhone())
                    .withMobilePhone(randomPhone())
                    .withWorkPhone(randomPhone())
                    .withAddress(randomString(20))
                    .withEmail(randomString(20))
                    .withEmail2(randomString(20))
                    .withEmail3(randomString(20)));
        }
        var contacts = app.hbm().getContactListHbm();
//Проверка для одного первого попавшегося контакта
        var contact = contacts.get(0);
        //берем в интерфейсе: имейл контакта из ячейки
        var emails = app.contacts().getEmailsMain(contact);
        //берем из БД: поток из имейлов, фильтруем пустые, объединяем с разделителем "перенос строки \n"
        var expected = Stream.of(contact.email(), contact.email2(), contact.email3())
                .filter(s -> s != null && !"".equals(s)) //s !== null И s !== ""
                .collect(Collectors.joining("\n"));
        //вывод на экран
        System.out.println("Main: [" + emails + "]");
        System.out.println("DB: [" + expected + "]");
        //сравниваем "склеенные" адреса из БД с тем, что отображается в интерфейсе приложения:
        Assertions.assertEquals(expected, emails);
    }

    @Test
    void testPhonesMainToModification(){
        if (app.hbm().getContactsCountHbm() == 0) {
            app.hbm().createContactHbm(new ContactData()
                    .withFirstname(randomString(10))
                    .withLastname(randomString(15))
                    .withHomePhone(randomPhone())
                    .withMobilePhone(randomPhone())
                    .withWorkPhone(randomPhone())
                    .withAddress(randomString(20))
                    .withEmail(randomString(20))
                    .withEmail2(randomString(20))
                    .withEmail3(randomString(20)));
        }
        var contacts = app.hbm().getContactListHbm();
//Проверка для одного первого попавшегося контакта
        var contact = contacts.get(0);
        //берем на главной странице: список телефонов контакта из ячейки
        var phonesFromMain = app.contacts().getPhonesMain(contact);
        //берем на странице редактирования контакта: телефоны контакта из инпутов
        var phonesFromModification = app.contacts().getPhonesModification(contact);
        //вывод на экран
        System.out.println("Main: [" + phonesFromMain + "]");
        System.out.println("Modification: [" + phonesFromModification + "]");
        //сравниваем:
        Assertions.assertEquals(phonesFromModification, phonesFromMain);
    }

    @Test
    void testAddressMainToModification(){
        if (app.hbm().getContactsCountHbm() == 0) {
            app.hbm().createContactHbm(new ContactData()
                    .withFirstname(randomString(10))
                    .withLastname(randomString(15))
                    .withHomePhone(randomPhone())
                    .withMobilePhone(randomPhone())
                    .withWorkPhone(randomPhone())
                    .withAddress(randomString(20))
                    .withEmail(randomString(20))
                    .withEmail2(randomString(20))
                    .withEmail3(randomString(20)));
        }
        var contacts = app.hbm().getContactListHbm();
//Проверка для одного первого попавшегося контакта
        var contact = contacts.get(0);
        //берем на главной странице: адрес контакта из ячейки
        var addressFromMain = app.contacts().getAddressMain(contact);
        //берем на странице редактирования контакта: адрес контакта из инпутов
        var addressFromModification = app.contacts().getAddressModification(contact);
        //вывод на экран
        System.out.println("Main: [" + addressFromMain + "]");
        System.out.println("Modification: [" + addressFromModification + "]");
        //сравниваем:
        Assertions.assertEquals(addressFromModification, addressFromMain);
    }

    @Test
    void testEmailsMainToModification(){
        if (app.hbm().getContactsCountHbm() == 0) {
            app.hbm().createContactHbm(new ContactData()
                    .withFirstname(randomString(10))
                    .withLastname(randomString(15))
                    .withHomePhone(randomPhone())
                    .withMobilePhone(randomPhone())
                    .withWorkPhone(randomPhone())
                    .withAddress(randomString(20))
                    .withEmail(randomString(20))
                    .withEmail2(randomString(20))
                    .withEmail3(randomString(20)));
        }
        var contacts = app.hbm().getContactListHbm();
//Проверка для одного первого попавшегося контакта
        var contact = contacts.get(0);
        //берем на главной странице: имейл контакта из ячейки
        var emailsFromMain = app.contacts().getEmailsMain(contact);
        //берем на странице редактирования контакта: имейлы контакта из инпутов
        var emailsFromModification = app.contacts().getEmailsModification(contact);
        //вывод на экран
        System.out.println("Main: [" + emailsFromMain + "]");
        System.out.println("Modification: [" + emailsFromModification + "]");
        //сравниваем:
        Assertions.assertEquals(emailsFromModification, emailsFromMain);
    }

}
