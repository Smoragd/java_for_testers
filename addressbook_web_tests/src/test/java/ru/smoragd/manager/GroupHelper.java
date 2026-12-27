package ru.smoragd.manager;

import io.qameta.allure.Step;
import org.openqa.selenium.WebElement;
import ru.smoragd.model.GroupData;
import org.openqa.selenium.By;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class GroupHelper extends HelperBase {

    public GroupHelper(ApplicationManager manager){
        super(manager);
    }

    public void openGroupsPage() {
        if (!manager.isElementPresent(By.name("new"))) {
            click(By.linkText("groups"));
        }
        //обновляем страницу, чтобы подтянуть свежие данные из БД
        manager.driver.navigate().refresh();
    }

    private void returnToGroupsPage() {
        click(By.linkText("group page"));
    }

/*    public boolean isGroupPresent() {
        openGroupsPage();
        return manager.isElementPresent(By.name("selected[]"));
    }*/

    public void createGroup(GroupData group) {
        openGroupsPage();
        initGroupCreation();
        fillGroupForm(group);
        submitGroupCreation();
        returnToGroupsPage();
    }

    @Step
    public void removeGroup(GroupData group) {
        openGroupsPage();
        selectGroup(group);
        removeSelectedGroups();
        returnToGroupsPage();
    }

    public void removeAllGroups() {
        openGroupsPage();
        selectAllGroups();
        removeSelectedGroups();
    }

    public void modifyGroup(GroupData group, GroupData modifiedGroup) {
        openGroupsPage();
        selectGroup(group);
        initGroupModification();
        fillGroupForm(modifiedGroup);
        submitGroupModification();
        returnToGroupsPage();
    }

    private void initGroupCreation() {
        click(By.name("new"));
    }

    private void initGroupModification() {
        click(By.name("edit"));
    }

    private void submitGroupCreation() {
        click(By.name("submit"));
    }

    private void submitGroupModification() {
        click(By.name("update"));
    }

    private void fillGroupForm(GroupData group) {
        type(By.name("group_name"), group.name());
        type(By.name("group_header"), group.header());
        type(By.name("group_footer"), group.footer());
    }

    private void selectGroup(GroupData group) {
        click(By.cssSelector(String.format("input[value='%s']", group.id())));
    }

/*    private void selectAllGroups() {
        var checkboxes = manager.driver.findElements(By.name("selected[]"));
        for (var checkbox : checkboxes) {
            checkbox.click();
        }
    }*/
//метод selectAllGroups() с циклом можно заменить на код в функциональном стиле:
    private void selectAllGroups() {
        //для каждого элемента списка checkboxes будет вызван метод click(), описанный в классе WebElement
/*        var checkboxes = manager.driver.findElements(By.name("selected[]"));
        checkboxes.forEach(checkbox -> {checkbox.click();});*/
        //две строки можно коротко записать так, убрав переменную и заменив лямбда-выражение ссылкой на метод:
        manager.driver
                .findElements(By.name("selected[]"))
                .forEach(WebElement::click);
    }

    private void removeSelectedGroups() {
        click(By.name("delete"));
    }

    public int getGroupsCount() {
        openGroupsPage();
        return manager.driver.findElements(By.name("selected[]")).size();
    }

    public List<GroupData> getList() {
        openGroupsPage();
//        var groups = new ArrayList<GroupData>();
        var spans = manager.driver.findElements(By.cssSelector("span.group"));//ищем по элементам span с классом group
        return spans.stream()
                .map(span -> {
                    var name = span.getText();
                    var checkbox = span.findElement(By.name("selected[]"));
                    var id = checkbox.getAttribute("value");
                    return new GroupData().withId(id).withName(name);
                 })
                .collect(Collectors.toList());
/*        for (var span : spans) {
            var name = span.getText();
            var checkbox = span.findElement(By.name("selected[]"));
            var id = checkbox.getAttribute("value");
            groups.add(new GroupData().withId(id).withName(name));
        }
        return groups;*/
    }
}
