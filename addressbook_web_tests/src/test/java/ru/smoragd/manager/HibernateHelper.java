package ru.smoragd.manager;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceConfiguration;
import org.hibernate.SessionFactory;
import ru.smoragd.manager.hbm.GroupRecord;
import ru.smoragd.model.GroupData;

import java.util.ArrayList;
import java.util.List;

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
                //.managedClass(ContactRecord.class)
                .managedClass(GroupRecord.class)
                // PostgreSQL
                .property(PersistenceConfiguration.JDBC_URL, "jdbc:mysql://localhost/addressbook")
                // Credentials
                .property(PersistenceConfiguration.JDBC_USER, "root")
                .property(PersistenceConfiguration.JDBC_PASSWORD, "")
                // Create a new EntityManagerFactory
                .createEntityManagerFactory();
        sessionFactory = entityManagerFactory.unwrap(SessionFactory.class);
    }

//метод для построения объектов типа GroupData из объектов типа GroupRecord
    static List<GroupData> convertList(List<GroupRecord> records) {
        List<GroupData> result = new ArrayList<>();
        for (var record : records) {
            result.add(convert(record));
        }
        return result;
    }

    private static GroupData convert(GroupRecord record) {
        return new GroupData(("" + record.id), record.name, record.header, record.footer);
    }

    //вместо языка SQL в запросе используется OQL (object query language):
    //"from GroupRecord" - указываем не таблицу, из которой нужно извлечь данные, а название класса,
    //объекты которого мы хотим получить из БД
    public List<GroupData> getGroupListHbm() {
        return convertList(sessionFactory.fromSession(session -> {
            return session.createQuery("from GroupRecord", GroupRecord.class).list();
        }));
    }



}
