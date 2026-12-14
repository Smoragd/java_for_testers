package ru.smoragd.mantis.tests;

import org.junit.jupiter.api.BeforeAll;
import ru.smoragd.mantis.manager.ApplicationManager;

import java.io.FileReader;
import java.io.IOException;
import java.util.Properties;

public class TestBase {

    protected static ApplicationManager app;

    @BeforeAll
    public static void setUp() throws IOException {
        if (app == null){
            var properties = new Properties();
            properties.load(new FileReader(System.getProperty("target","local.properties")));
            app = new ApplicationManager();
            app.init(System.getProperty("browser","firefox"), properties);
            // browser options: firefox, chrome, edge
        }
    }
}
