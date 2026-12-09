package ru.smoragd.tests;

import ru.smoragd.model.ContactData;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import ru.smoragd.model.GroupData;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Random;

import static ru.smoragd.manager.ContactHelper.*;

public class ContactModificationTests extends TestBase {

    @Test
    void canModifyContact() {
        if (app.contacts().getContactsCount() == 0) {
            app.contacts().createContact(new ContactData().withFirstname("Петр").withLastname("Петров"));
        }
        var oldContacts = app.contacts().getList();
        var rnd = new Random();
        var index = rnd.nextInt(oldContacts.size());

        var testData = new ContactData().withFirstname("New_firstname").withLastname("New_lastname");
        app.contacts().modifyContact(oldContacts.get(index), testData);

        var newContacts = app.contacts().getList();
        var expectedList = new ArrayList<>(oldContacts);
        // новому объекту/контакту testData (у него пустой id) присваиваем id,
        // который был у контакта под этим же индексом до изменения,
        // и записываем в ожидаемый список.
        // expectedList — это старый список, где на месте index стоит контакт с новыми ФИ и старым id.
        expectedList.set(index, testData.withId(oldContacts.get(index).id()));

        //compareById — компаратор, который упорядочивает группы по возрастанию id (от меньшего id  к бОльшему)
        Comparator<ContactData> compareById = (o1, o2) -> {
            return Integer.compare(Integer.parseInt(o1.id()), Integer.parseInt(o2.id()));
        };
        //сортируем элементы списка, передаем в sort() функцию-компаратор
        newContacts.sort(compareById);
        expectedList.sort(compareById);
        Assertions.assertEquals(expectedList, newContacts);
    }

    @Test
    void canModifyContactWithHbm() {
        if (app.hbm().getContactsCountHbm() == 0) {
            app.hbm().createContactHbm(new ContactData().withFirstname(randomString(10)).withLastname(randomString(15)));
        }
        var oldContacts = app.hbm().getContactListHbm();
        var rnd = new Random();
        var index = rnd.nextInt(oldContacts.size());

        var testData = new ContactData()
                .withFirstname("New_firstname"+index)
                .withLastname("New_lastname"+index)
                .withBirthdate("12", "December", "2012");
        app.contacts().modifyContact(oldContacts.get(index), testData);

        var newContacts = app.hbm().getContactListHbm();
        var expectedList = new ArrayList<>(oldContacts);
        expectedList.set(index, testData.withId(oldContacts.get(index).id()));

        //compareById — компаратор, который упорядочивает группы по возрастанию id (от меньшего id  к бОльшему)
        Comparator<ContactData> compareById = (o1, o2) -> {
            return Integer.compare(Integer.parseInt(o1.id()), Integer.parseInt(o2.id()));
        };
        newContacts.sort(compareById);
        expectedList.sort(compareById);
        Assertions.assertEquals(expectedList, newContacts);
    }

    @Test
    void canAddContactToGroupWithHbm() {
        if (app.hbm().getContactsCountHbm() == 0) {
            app.hbm().createContactHbm(new ContactData()
                    .withFirstname(randomString(10))
                    .withLastname(randomString(15))
                    .withBirthdate(randomDay(), randomMonth(), randomYear()));
        }
        if (app.hbm().getGroupsCountHbm() == 0) {
            app.hbm().createGroupHbm(new GroupData().withName(randomString(10)));
        }
        var contact = app.hbm().getContactListHbm().get(0);
        var group = app.hbm().getGroupListHbm().get(0);
        var contactsInGroup = app.hbm().getContactsInGroup(group);
        if (contactsInGroup.contains(contact)) {
            app.contacts().removeContactFromGroup(contact, group);
        }

        var oldRelated = app.hbm().getContactsInGroup(group);
        app.contacts().addContactToGroup(contact, group);
        var newRelated = app.hbm().getContactsInGroup(group);
        Assertions.assertEquals(oldRelated.size() + 1, newRelated.size());

        Comparator<ContactData> compareById = (o1, o2) -> Integer.compare(
                Integer.parseInt(o1.id()), Integer.parseInt(o2.id()));
        newRelated.sort(compareById);

        var expectedRelated = new ArrayList<>(oldRelated);
        expectedRelated.add(contact);
        expectedRelated.sort(compareById);
        Assertions.assertEquals(expectedRelated, newRelated);
    }

    @Test
    void canRemoveContactFromGroupWithHbm() {
        if (app.hbm().getContactsCountHbm() == 0) {
            app.hbm().createContactHbm(new ContactData().withFirstname(randomString(10)).withLastname(randomString(15)));
        }
        if (app.hbm().getGroupsCountHbm() == 0) {
            app.hbm().createGroupHbm(new GroupData("", "test group", "test group", "test group"));
        }
        var contact = app.hbm().getContactListHbm().get(0);
        var group = app.hbm().getGroupListHbm().get(0);

        // Проверка на наличие контакта в группе. Если нет - то добавляем
        var contactsInGroup = app.hbm().getContactsInGroup(group);
        boolean isContactInGroup = contactsInGroup.stream()
                .anyMatch(c -> c.id().equals(contact.id()));
        if (!isContactInGroup) {
            app.hbm().addContactToGroupHbm(contact, group);
        }

        var oldRelated = app.hbm().getContactsInGroup(group);
        app.contacts().removeContactFromGroup(contact, group);
        var newRelated = app.hbm().getContactsInGroup(group);
        Assertions.assertEquals(oldRelated.size() - 1, newRelated.size());

        Comparator<ContactData> compareById = (o1, o2) -> Integer.compare(
                Integer.parseInt(o1.id()), Integer.parseInt(o2.id()));
        newRelated.sort(compareById);

        var expectedRelated = new ArrayList<>(oldRelated);
        expectedRelated.remove(contact);
        //expectedRelated.removeIf(c -> c.id().equals(contact.id()));
        expectedRelated.sort(compareById);
        Assertions.assertEquals(expectedRelated, newRelated);
    }

}
