package ru.smoragd.mantis.tests;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class LoginTests extends TestBase {

    @Test
    public void canLoginWeb(){
        app.session().login("administrator", "root");
        Assertions.assertTrue(app.session().isLoggedIn());
    }

    @Test
    public void canLoginHttp(){
        app.http().login("administrator", "root");
        Assertions.assertTrue(app.http().isLoggedIn());
    }

}
