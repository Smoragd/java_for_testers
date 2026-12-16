package ru.smoragd.mantis.tests;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import static ru.smoragd.mantis.common.CommonFunctions.randomString;

public class JamesTests extends TestBase {

    @Test
    void canCreateUser(){
        var email = String.format("%s@localhost", randomString(8));
        app.jamesCli().addUser(email, "password");

        var users = app.jamesCli().listUsers();
        Assertions.assertTrue(users.contains(email));
    }
}
