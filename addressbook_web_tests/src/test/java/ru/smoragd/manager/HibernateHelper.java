package ru.smoragd.manager;

import io.qameta.allure.Step;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceConfiguration;
import org.hibernate.SessionFactory;
import ru.smoragd.manager.hbm.ContactRecord;
import ru.smoragd.manager.hbm.GroupRecord;
import ru.smoragd.model.ContactData;
import ru.smoragd.model.GroupData;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class HibernateHelper extends HelperBase {

    private SessionFactory sessionFactory;
    private EntityManagerFactory entityManagerFactory;

    public HibernateHelper(ApplicationManager manager){
        super(manager);

//БОЛЕЕ СТАРАЯ ВЕРСИЯ, ДЛЯ HIBERNATE 6.3:
/*    sessionFactory = new Configuration()
                //.addAnnotatedClass(ContactRecord.class)
                .addAnnotatedClass(GroupRecord.class)
                // PostgreSQL
                .setProperty(AvailableSettings.JAKARTA_JDBC_URL, "jdbc:mysql://localhost/addressbook")
                // Credentials
                .setProperty(AvailableSettings.JAKARTA_JDBC_USER, "root")
                .setProperty(AvailableSettings.JAKARTA_JDBC_PASSWORD, "")
                // Create a new SessionFactory
                .buildSessionFactory();*/

//НОВАЯ ВЕРСИЯ, ДЛЯ HIBERNATE 7.4:
    entityManagerFactory = new PersistenceConfiguration("Addressbook")
                .managedClass(ContactRecord.class)
                .managedClass(GroupRecord.class)
                // PostgreSQL
                .property(PersistenceConfiguration.JDBC_URL, "jdbc:mysql://localhost/addressbook?zeroDateTimeBehavior=CONVERT_TO_NULL")
                // Credentials
                .property(PersistenceConfiguration.JDBC_USER, "root")
                .property(PersistenceConfiguration.JDBC_PASSWORD, "")
                // Create a new EntityManagerFactory
                .createEntityManagerFactory();
        sessionFactory = entityManagerFactory.unwrap(SessionFactory.class);
    }

//метод для построения объектов типа GroupData из объектов типа GroupRecord
    static List<GroupData> convertGrouptList(List<GroupRecord> records) {
        //из списка строим поток stream()
        //функция-трансформатор map(): к каждой группе g применяем convert() и собираем в список через collect()
        return records.stream().map(g -> convert(g)).collect(Collectors.toList());
        //можно записать короче: return records.stream().map(HibernateHelper::convert).collect(Collectors.toList());
/*        List<GroupData> result = new ArrayList<>();
        for (var record : records) {
            result.add(convert(record));
        }
        return result;*/
    }

    //из объекта GroupRecord делает объект GroupData
    private static GroupData convert(GroupRecord record) {
        return new GroupData(("" + record.id), record.name, record.header, record.footer);
    }

    //из объекта GroupData делает объект GroupRecord
    private static GroupRecord convert(GroupData data) {
        var id = data.id();
        if ("".equals(id)) {
            id="0";
        }
        return new GroupRecord(Integer.parseInt(id), data.name(), data.header(), data.footer());
    }

//метод для построения объектов типа ContactData из объектов типа ContactRecord
    static List<ContactData> convertContactList(List<ContactRecord> records) {
        return records.stream().map(c -> convert(c)).collect(Collectors.toList());
        //можно записать короче: return records.stream().map(HibernateHelper::convert).collect(Collectors.toList());
/*        List<ContactData> result = new ArrayList<>();
        for (var record : records){
            result.add(convert(record));
        }
        return result;*/
    }

    //из объекта ContactRecord делает объект ContactData
    private static ContactData convert(ContactRecord record) {
        return new ContactData()
                .withId(""+record.id)
                .withFirstname(record.firstname)
                .withLastname(record.lastname)
                .withAddress(record.address)
                .withEmail(record.email)
                .withEmail2(record.email2)
                .withEmail3(record.email3)
                .withHomePhone(record.homePhone)
                .withMobilePhone(record.mobilePhone)
                .withWorkPhone(record.workPhone)
                //если в БД null, подставляем значения по умолчанию для интерфейса
                .withBirthdate(
                        record.bday == null ? "0" : record.bday,
                        record.bmonth == null ? "-" : record.bmonth,
                        record.byear == null ? "" : record.byear);
    }

    //из объекта ContactData делает объект ContactRecord
    private static ContactRecord convert(ContactData data) {
        var record = new ContactRecord();

        var id = data.id();
        if ("".equals(id)) {
            id="0";
        }
        record.id = Integer.parseInt(id);
        record.firstname = data.firstname();
        record.lastname = data.lastname();
        record.address = data.address();
        record.homePhone = data.homePhone();
        record.mobilePhone = data.mobilePhone();
        record.workPhone = data.workPhone();
        record.email = data.email();
        record.email2 = data.email2();
        record.email3 = data.email3();
        //если пусто, передаем null
        record.bday = (data.bday() == null || data.bday().isEmpty()) ? null : data.bday();
        record.bmonth = (data.bmonth() == null || data.bmonth().isEmpty()) ? null : data.bmonth();
        record.byear = (data.byear() == null || data.byear().isEmpty()) ? null : data.byear();

        return record;
    }

    //вместо языка SQL в запросе используется OQL (object query language):
    //"from GroupRecord" - указываем не таблицу, из которой нужно извлечь данные, а название класса,
    //объекты которого мы хотим получить из БД
    @Step
    public List<GroupData> getGroupListHbm() {
        return convertGrouptList(sessionFactory.fromSession(session -> {
            return session.createQuery("from GroupRecord", GroupRecord.class).list();
        }));
    }

    public long getGroupsCountHbm() {
        return sessionFactory.fromSession(session -> {
            return session.createQuery("select count (*) from GroupRecord", Long.class).getSingleResult();
        });
    }

    @Step
    public void createGroupHbm(GroupData groupData) {
        sessionFactory.inSession(session -> {
            //начало транзакции в БД
            session.getTransaction().begin();
            //persist() сохраняет объект из сессии
            session.persist(convert(groupData));
            //закрытие+сохранение транзакции в БД
            session.getTransaction().commit();
        });
    }

    public List<ContactData> getContactListHbm() {
        return convertContactList(sessionFactory.fromSession(session -> {
            return session.createQuery("from ContactRecord", ContactRecord.class).list();
        }));
    }

    public long getContactsCountHbm() {
        return sessionFactory.fromSession(session -> {
            return session.createQuery("select count (*) from ContactRecord", Long.class).getSingleResult();
        });
    }

    public void createContactHbm(ContactData contactData) {
        sessionFactory.inSession(session -> {
            //начало транзакции в БД
            session.getTransaction().begin();
            //persist() сохраняет объект из сессии
            session.persist(convert(contactData));
            //закрытие+сохранение транзакции в БД
            session.getTransaction().commit();
        });
    }

    public List<ContactData> getContactsInGroup(GroupData group) {
        return sessionFactory.fromSession(session ->  {
            return convertContactList(session.find(GroupRecord.class, group.id()).contacts);
        });
    }
/* ИЛИ ТОТ ЖЕ МЕТОД С ПРИНУДИТЕЛЬНОЙ ИНИЦИАЛИЗАЦИЕЙ:
    public List<ContactData> getContactsInGroup(GroupData group) {
        return sessionFactory.fromSession(session -> {
            var groupRecord = session.find(GroupRecord.class, group.id());
            // Принудительно загружаем коллекцию, пока сессия открыта
            org.hibernate.Hibernate.initialize(groupRecord.contacts);
            return convertContactList(groupRecord.contacts);
        });
    }*/

    public void addContactToGroupHbm(ContactData contact, GroupData group) {
        sessionFactory.inSession(session -> {
            session.getTransaction().begin();
            // Находим группу и контакт в БД
            var groupRecord = session.find(GroupRecord.class, Integer.parseInt(group.id()));
            var contactRecord = session.find(ContactRecord.class, Integer.parseInt(contact.id()));
            // Инициализируем коллекцию, чтобы Hibernate понял, что мы хотим её изменить
            org.hibernate.Hibernate.initialize(groupRecord.contacts);
            // Добавляем контакт в группу через БД
            groupRecord.contacts.add(contactRecord);
            // Сохраняем изменения
            session.persist(groupRecord);
            session.getTransaction().commit();
        });
    }
}
