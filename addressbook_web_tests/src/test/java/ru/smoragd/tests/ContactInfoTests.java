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
        var contact = contacts.get(0);
        var phones = app.contacts().getPhones(contact); //берем в интерфейсе: список телефонов контакта из ячейки
        //берем из БД: поток из телефонов, фильтруем пустые, объединяем с разделителем "перенос строки \n"
        var expected = Stream.of(contact.homePhone(), contact.mobilePhone(), contact.workPhone())
                .filter(s -> s != null && !"".equals(s)) //s !== null И s !== ""
                .collect(Collectors.joining("\n"));
        //сравниваем "склеенные" телефоны из БД с тем, что отображается в интерфейсе приложения:
        Assertions.assertEquals(expected, phones);
    }
}
