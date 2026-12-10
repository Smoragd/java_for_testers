package ru.smoragd.manager;

import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.edge.EdgeDriver;
import java.time.Duration;
import java.util.Properties;

public class ApplicationManager {

    protected WebDriver driver;
    private LoginHelper session;
    private GroupHelper groups;
    private ContactHelper contacts;
    private JdbcHelper jdbc;
    private HibernateHelper hbm;
    private Properties properties;

    public void init(String browser, Properties properties) {
        this.properties = properties;
        if (driver == null) {
            if ("firefox".equals(browser)){
                driver = new FirefoxDriver();
            } else if ("chrome".equals(browser)){
                driver = new ChromeDriver();
            } else if ("edge".equals(browser)) {
                driver = new EdgeDriver();
            } else {
                throw new IllegalArgumentException(String.format("Unknown browser %s", browser));
            }
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(2));//ожидание загрузки страницы
            Runtime.getRuntime().addShutdownHook(new Thread(driver::quit));//остановка браузера в конце - метод quit в переменной driver
            driver.get(properties.getProperty("web.baseUrl"));
            driver.manage().window().setSize(new Dimension(989, 692));
            session().login(properties.getProperty("web.usename"), properties.getProperty("web.password"));

            // чистим базу от грязи сразу после подключения к ней
            jdbc().cleanCorruptedData();
        }
    }

    public LoginHelper session(){
        if (session == null){
            session = new LoginHelper(this);
        }
        return session;
    }

    public GroupHelper groups(){
        if (groups == null){
            groups = new GroupHelper(this);
        }
        return groups;
    }

    public ContactHelper contacts(){
        if (contacts == null){
            contacts = new ContactHelper(this);
        }
        return contacts;
    }

    public JdbcHelper jdbc(){
        if (jdbc == null){
            jdbc = new JdbcHelper(this);
        }
        return jdbc;
    }

    public HibernateHelper hbm(){
        if (hbm == null){
            hbm = new HibernateHelper(this);
        }
        return hbm;
    }

    protected boolean isElementPresent(By locator) {
        try {
            driver.findElement(locator);
            return true;
        } catch (NoSuchElementException exception) {
            return false;
        }
    }

}
