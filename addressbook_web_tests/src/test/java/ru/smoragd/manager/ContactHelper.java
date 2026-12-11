package ru.smoragd.manager;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import ru.smoragd.model.ContactData;
import ru.smoragd.model.GroupData;

import java.nio.file.Paths;
import java.time.Duration;
import java.time.Year;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static ru.smoragd.tests.TestBase.randomFileInResources;

public class ContactHelper extends HelperBase {

    public ContactHelper(ApplicationManager manager) {
        super(manager);
    }

    public static String photoLink() {
        return randomFileInResources("images");
    }
    public static final String GROUP_FOR_CONTACT_CREATION = "group_for_contactCreation";
    public static final List<String> MONTHS = List.of(
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
    );

    public void createContact(ContactData contact) {
        openMainPage();
        initContactCreation();
        fillContactForm(contact);
        submitContactCreation();
        returnToMainPage();
    }

    public void createContactWithGroup(ContactData contact, GroupData group) {
        openMainPage();
        initContactCreation();
        fillContactFormWithoutGroup(contact);
        selectGroup(group);
        submitContactCreation();
        returnToMainPage();
    }

    private void selectGroup(GroupData group) {
        new Select(manager.driver.findElement(By.name("new_group"))).selectByValue(group.id());
    }

    private void initContactCreation() {
        click(By.linkText("add new"));
    }

    public void openMainPage() {
        if (!manager.driver.getCurrentUrl().contains("index.php")) {
            click(By.linkText("home"));
        }
    }

    public void returnToMainPage() {
        click(By.linkText("home page"));
    }

    private void submitContactCreation() {
        click(By.name("submit"));
    }

    private void fillContactForm(ContactData contact) {
        type(By.name("firstname"), contact.firstname());
        type(By.name("middlename"), contact.middlename());
        type(By.name("lastname"), contact.lastname());
        type(By.name("nickname"), contact.nickname());
        attach(By.name("photo"), contact.photo());
        type(By.name("title"), contact.title());
        type(By.name("company"), contact.company());
        type(By.name("address"), contact.address());
        type(By.name("home"), contact.homePhone());
        type(By.name("mobile"), contact.mobilePhone());
        type(By.name("work"), contact.workPhone());
        type(By.name("email"), contact.email());
        type(By.name("email2"), contact.email2());
        type(By.name("email3"), contact.email3());
        type(By.name("homepage"), contact.homepage());
        selectDateAndMonth(By.name("bday"), contact.bday());
        selectDateAndMonth(By.name("bmonth"), contact.bmonth());
        type(By.name("byear"), contact.byear());
        selectDateAndMonth(By.name("aday"), contact.aday());
        selectDateAndMonth(By.name("amonth"), contact.amonth());
        type(By.name("ayear"), contact.ayear());
        if (contact.group() != null && !contact.group().isEmpty()) {
            selectContactGroup(By.name("new_group"), contact.group());
        }
    }

    private void fillContactFormWithoutGroup(ContactData contact) {
        type(By.name("firstname"), contact.firstname());
        type(By.name("middlename"), contact.middlename());
        type(By.name("lastname"), contact.lastname());
        type(By.name("nickname"), contact.nickname());
        attach(By.name("photo"), contact.photo());
        type(By.name("title"), contact.title());
        type(By.name("company"), contact.company());
        type(By.name("address"), contact.address());
        type(By.name("home"), contact.homePhone());
        type(By.name("mobile"), contact.mobilePhone());
        type(By.name("work"), contact.workPhone());
        type(By.name("email"), contact.email());
        type(By.name("email2"), contact.email2());
        type(By.name("email3"), contact.email3());
        type(By.name("homepage"), contact.homepage());
        selectDateAndMonth(By.name("bday"), contact.bday());
        selectDateAndMonth(By.name("bmonth"), contact.bmonth());
        type(By.name("byear"), contact.byear());
        selectDateAndMonth(By.name("aday"), contact.aday());
        selectDateAndMonth(By.name("amonth"), contact.amonth());
        type(By.name("ayear"), contact.ayear());
    }

    //Paths.get(file) - превращает строку пути из константы в объект Path;
    //toAbsolutePath() - относительный путь превращает в абсолютный;
    //toString() - путь превращает обратно в строку
    private void attach(By locator, String file) {
        if (file != null && !file.isEmpty()) {
            manager.driver.findElement(locator).sendKeys(Paths.get(file).toAbsolutePath().toString());
        }
    }

    protected void selectContactGroup(By locator, String groupName) {
        WebElement select = manager.driver.findElement(locator);
        select.click();
        select.findElement(By.xpath(".//option[. = '" + groupName + "']")).click();
    }

    protected void selectDateAndMonth(By selectLocator, String value) {
        if (value == null || value.isEmpty()) {
            return;   // пустое значение — ничего не выбираем
        }
        WebElement select = manager.driver.findElement(selectLocator);
        select.click();
        select.findElement(By.xpath(".//option[. = '" + value + "']")).click();
    }

    public void removeContact(ContactData contact) {
        openMainPage();
        selectContact(contact);
        removeSelectedContacts();
        //manager.driver.switchTo().alert().accept(); - диалоговое окно (alert) при удалении контакта не появляется
        returnToMainPage();
    }

    public void modifyContact(ContactData contact, ContactData modifiedContact) {
        openMainPage();
        initContactModification(contact);
        fillContactForm(modifiedContact);
        submitContactModification();
        returnToMainPage();
    }

    public void addContactToGroup(ContactData contact, GroupData group) {
        openMainPage();
        var groupFilter = manager.driver.findElement(By.name("group"));
        new Select(groupFilter).selectByVisibleText("[all]");//скидываем фильтр групп
        //new Select(groupFilter).selectByIndex(0);

        click(By.cssSelector(String.format("input[name='selected[]'][value='%s']", contact.id())));

        var select = manager.driver.findElement(By.name("to_group"));
        new Select(select).selectByValue(group.id());

        click(By.name("add"));
    }

    public void removeContactFromGroup(ContactData contact, GroupData group) {
        openMainPage();
        var groupFilter = manager.driver.findElement(By.name("group"));
        new Select(groupFilter).selectByValue(group.id());//фильтруем по конкретной группе

        click(By.cssSelector(String.format("input[name='selected[]'][value='%s']", contact.id())));

        click(By.name("remove"));
    }

    private void initContactModification(ContactData contact) {
        openMainPage();
        manager.driver.navigate().refresh();
        //сбрасываем фильтры
        var groupFilter = manager.driver.findElement(By.name("group"));
        new Select(groupFilter).selectByVisibleText("[all]");
        // Ждем до 5 секунд, пока ссылка для редактирования появится на странице
        var wait = new WebDriverWait(manager.driver, Duration.ofSeconds(5));
        // Ищем ссылку, в адресе (href) которой есть edit.php?id=<ID контакта>
        click(By.cssSelector(String.format("a[href='edit.php?id=%s']", contact.id())));
    }

    private void submitContactModification() {
        click(By.name("update"));
    }

    public boolean isContactPresent() {
        openMainPage();
        return manager.isElementPresent(By.name("selected[]"));
    }

    private void selectContact(ContactData contact) {
        click(By.cssSelector(String.format("input[value='%s']", contact.id())));
    }

    private void selectAllContacts() {
        var checkboxes = manager.driver.findElements(By.name("selected[]"));
        for (var checkbox : checkboxes) {
            checkbox.click();
        }
    }

    private void removeSelectedContacts() {
        click(By.name("delete"));
    }

    public int getContactsCount() {
        openMainPage();
        return manager.driver.findElements(By.name("selected[]")).size();
    }

    public void removeAllContacts() {
        openMainPage();
        selectAllContacts();
        removeSelectedContacts();
    }

    public List<ContactData> getList() {
        openMainPage();
        var contacts = new ArrayList<ContactData>();
        //ищем целые строки контактов - и потом элементы ищем внутри каждой строки, а не по всему дереву
        var rows = manager.driver.findElements(By.cssSelector("tr[name=entry]"));
        for (var row : rows) {
            var lastname  = row.findElement(By.cssSelector("td:nth-child(2)")).getText();
            var firstname = row.findElement(By.cssSelector("td:nth-child(3)")).getText();
            var checkbox = row.findElement(By.name("selected[]"));
            var id = checkbox.getAttribute("value");
            contacts.add(new ContactData().withId(id).withFirstname(firstname).withLastname(lastname));
        }
        return contacts;
    }

    public static String randomDay() {
        var rnd = new Random();
        int day = 1 + rnd.nextInt(28);
        return String.valueOf(day);
    }

    public static String randomMonth() {
        var rnd = new Random();
        return MONTHS.get(rnd.nextInt(MONTHS.size()));
    }

    public static String randomYear() {
        var rnd = new Random();
        int currentYear = Year.now().getValue();
        int year = 1901 + rnd.nextInt(currentYear - 1901);  // 1901 … currentYear-1
        return String.valueOf(year);
    }

    public static String randomPhone() {
        var rnd = new Random();
        String number = String.valueOf(1000000000L + rnd.nextInt(900000000));
        return "+7" + number;
    }

    //для конкретного контакта на главной странице
    public String getPhonesMain(ContactData contact) {
        openMainPage();
        manager.driver.navigate().refresh();
        return manager.driver.findElement(By.xpath(
                //ищем инпут по id, поднимаемся на 2 уровня вверх (дважды по /../) в строку -> в строке ищем ячейку №6
                //из ячейки №6 берем текст (телефоны) и обрезаем возможные пробелы по краям
                String.format("//input[@id='%s']/../../td[6]", contact.id())))
                .getText().trim();
    }

    //для конкретного контакта на странице редактирования контакта
    public String getPhonesModification(ContactData contact) {
        initContactModification(contact);
        //находим инпуты по name и берем введенные в них значения, обрезая возможные проблеы по краям
        String home = manager.driver.findElement(By.name("home")).getDomProperty("value").trim();
        String mobile = manager.driver.findElement(By.name("mobile")).getDomProperty("value").trim();
        String work = manager.driver.findElement(By.name("work")).getDomProperty("value").trim();
        //собираем поток, фильтруем пустые, склеиваем через разделитель перенос строки
        var result = Stream.of(home, mobile, work)
                .filter(s -> s != null && !s.isEmpty())
                .collect(Collectors.joining("\n"));
        openMainPage();
        return result;
    }

    //для ВСЕХ контактов на главной странице
    public Map<String, String> getPhonesMain() {
        openMainPage();
        manager.driver.navigate().refresh();
        var result = new HashMap<String, String>();
        List<WebElement> rows = manager.driver.findElements(By.name("entry"));//ищем все строки контактов в интерфейсе
        for (WebElement row : rows) {
            //в каждой строке ищем чекбокс по "input" и берем у чекбокса значение "value"="id"
            var id = row.findElement(By.tagName("input")).getAttribute("value");
            //в каждой строке ищем ячейку №6 (то есть index=5) и берем у нее текст
            var phones = row.findElements(By.tagName("td")).get(5).getText();
            //помещаем в словарь соответствие между id и указанными телефонами
            result.put(id, phones);
        }
        return result;
    }

    //для конкретного контакта на главной странице
    public String getAddressMain(ContactData contact) {
        openMainPage();
        manager.driver.navigate().refresh();
        return manager.driver.findElement(By.xpath(
                //ищем инпут по id, поднимаемся на 2 уровня вверх (дважды по /../) в строку -> в строке ищем ячейку №4
                //из ячейки №4 берем текст (адрес)
                String.format("//input[@id='%s']/../../td[4]", contact.id())))
                .getText().trim();
    }

    //для конкретного контакта на странице редактирования контакта
    public String getAddressModification(ContactData contact) {
        initContactModification(contact);
        //находим инпуты по name и берем введенные в них значения
        String address = manager.driver.findElement(By.name("address")).getDomProperty("value").trim();
        //собираем поток, фильтруем пустые, склеиваем через разделитель перенос строки
        var result = Stream.of(address)
                .filter(s -> s != null && !s.isEmpty())
                .collect(Collectors.joining("\n"));
        openMainPage();
        return result;
    }

    //для конкретного контакта на главной странице
    public String getEmailsMain(ContactData contact) {
        openMainPage();
        manager.driver.navigate().refresh();
        return manager.driver.findElement(By.xpath(
                //ищем инпут по id, поднимаемся на 2 уровня вверх (дважды по /../) в строку -> в строке ищем ячейку №5
                //из ячейки №5 берем текст (имейлы)
                String.format("//input[@id='%s']/../../td[5]", contact.id())))
                .getText().trim();
    }

    //для конкретного контакта на странице редактирования контакта
    public String getEmailsModification(ContactData contact) {
        initContactModification(contact);
        //находим инпуты по name и берем введенные в них значения
        String email = manager.driver.findElement(By.name("email")).getDomProperty("value").trim();
        String email2 = manager.driver.findElement(By.name("email2")).getDomProperty("value").trim();
        String email3 = manager.driver.findElement(By.name("email3")).getDomProperty("value").trim();
        //собираем поток, фильтруем пустые, склеиваем через разделитель перенос строки
        var result = Stream.of(email, email2, email3)
                .filter(s -> s != null && !s.isEmpty())
                .collect(Collectors.joining("\n"));
        openMainPage();
        return result;
    }
}
