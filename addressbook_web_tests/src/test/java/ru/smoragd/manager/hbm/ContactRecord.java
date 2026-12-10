package ru.smoragd.manager.hbm;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name="addressbook")
public class ContactRecord {
    @Id
    public int id;
    public String firstname;
    public String lastname;
    public String address;
    @Column(name="home")
    public String homePhone = " ";
    @Column(name="mobile")
    public String mobilePhone = " ";
    @Column(name="work")
    public String workPhone = " ";
    public String bday;
    public String bmonth;
    public String byear;
    public String middlename = " ";
    public String nickname = " ";
    public String company = " ";
    public String title = " ";
    public String fax = " ";
    public String email = " ";
    public String email2 = " ";
    public String email3 = " ";
    public String homepage = " ";
// выше - присваиваем полям значение " ", тк у них в БД нет значения по умолчанию и они не могут быть NULL

    public ContactRecord() {}

    public ContactRecord(int id, String firstname, String lastname, String address) {
        this.id = id;
        this.firstname = firstname;
        this.lastname = lastname;
        this.address = address;
        this.email = email;
        this.email2 = email2;
        this.email3 = email3;
    }

}
