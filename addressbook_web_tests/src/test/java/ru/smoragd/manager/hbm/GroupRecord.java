package ru.smoragd.manager.hbm;

import jakarta.persistence.*;

import java.util.Date;
import java.util.List;

@Entity
@Table (name="group_list")
public class GroupRecord {
    //если название столбца БД совпадает с переменной, то аннотация  @Column не нужна
    //@Id - свойство для идентификации объекта (уникальный ключ в БД)
    @Id
    @Column(name="group_id")
    public int id;

    @Column(name="group_name")
    public String name;
    @Column(name="group_header")
    public String header;
    @Column(name="group_footer")
    public String footer;
    @Column(name="deprecated")
    public Date deprecated = new Date();//присваиваем полю текущее значение даты, тк у поля в БД нет значения по умолчанию

    //указываем, в какой таблице лежат связи групп и контактов
    @ManyToMany //можно указать (fetch=FetchType.EAGER) для загрузки сразу всех данных БД в сессии, но лучше оставить LAZY по умолчанию
    @JoinTable(name = "address_in_groups",
            joinColumns = @JoinColumn(name="group_id"),
            inverseJoinColumns = @JoinColumn(name="id"))
    public List<ContactRecord> contacts;

    public GroupRecord() {}

    public GroupRecord(int id, String name, String header, String footer) {
        this.id = id;
        this.name = name;
        this.header = header;
        this.footer = footer;
    }


}
