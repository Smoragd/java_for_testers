package ru.smoragd.manager;

import ru.smoragd.model.GroupData;

import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class JdbcHelper extends HelperBase {

    public JdbcHelper(ApplicationManager manager){
        super(manager);
    }


    public List<GroupData> getGroupListJdbc() {
        var groups = new ArrayList<GroupData>();
        //создаем соедиение с БД через DriverManager: передаем адрес БД, логин и пароль
        //конструкция try() с переменными автоматически вызовет close() соединения в конце:
        //сначала для executeQuery(), потом createStatement(), потом для DriverManager
        //executeQuery() возвращает набор результатов типа ResultSet
        try (var conn = DriverManager.getConnection("jdbc:mysql://localhost/addressbook", "root", "");
             var statement = conn.createStatement();
             var result = statement.executeQuery("select group_id, group_name, group_header, group_footer from group_list"))
        {
            //цикл повторяется, пока результаты не кончились - добавляем результаты ResultSet в список GroupData:
            while (result.next()) {
                groups.add(new GroupData()
                        .withId(result.getString("group_id"))
                        .withName(result.getString("group_name"))
                        .withHeader(result.getString("group_header"))
                        .withFooter(result.getString("group_footer")));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return groups;
    }

    public void checkConsistency() {
        try (var conn = DriverManager.getConnection("jdbc:mysql://localhost/addressbook", "root", "");
             var statement = conn.createStatement();
             var result = statement.executeQuery(
                     "select * from address_in_groups ag left join addressbook ab on ab.id=ag.id where ab.id is null"))
        {
            if (result.next()) {
                throw new IllegalStateException("DB is corrupted");
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void cleanCorruptedData() {
        try (var conn = DriverManager.getConnection("jdbc:mysql://localhost/addressbook", "root", "");
             var statement = conn.createStatement())
        {   // Удаляем из address_in_groups те связи, для которых нет контакта в addressbook
            statement.executeUpdate(
                    "DELETE FROM address_in_groups WHERE id NOT IN (SELECT id FROM addressbook)"
            );
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
