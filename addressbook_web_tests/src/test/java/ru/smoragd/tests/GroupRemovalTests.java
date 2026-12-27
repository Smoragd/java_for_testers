package ru.smoragd.tests;

import io.qameta.allure.Allure;
import ru.smoragd.model.GroupData;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.Random;

public class GroupRemovalTests extends TestBase {

    @Test
    public void canRemoveGroup() {
        if (app.groups().getGroupsCount() == 0) {
            app.groups().createGroup(new GroupData("", "test group", "test group", "test group"));
        }
        //int groupCount = app.groups().getGroupsCount();
        var oldGroups = app.groups().getList();
        var rnd = new Random();
        var index = rnd.nextInt(oldGroups.size());
        app.groups().removeGroup(oldGroups.get(index));
        var newGroups = app.groups().getList();
        var expectedList = new ArrayList<>(oldGroups);
        expectedList.remove(index);
        //int newGroupCount = app.groups().getGroupsCount();
        Assertions.assertEquals(expectedList, newGroups);
    }

    @Test
    public void canRemoveGroupWithHbm() {
        Allure.step("Checking precondition", step -> {
            if (app.hbm().getGroupsCountHbm() == 0) {
                app.hbm().createGroupHbm(new GroupData().withName(randomString(10)));
            }
        });

        var oldGroups = app.hbm().getGroupListHbm();

        var rnd = new Random();
        var index = rnd.nextInt(oldGroups.size());
        app.groups().removeGroup(oldGroups.get(index));

        var newGroups = app.hbm().getGroupListHbm();
        var expectedList = new ArrayList<>(oldGroups);
        expectedList.remove(index);
        Allure.step("Validating results", step -> {
            Assertions.assertEquals(expectedList, newGroups);
        });
    }

    @Test
    public void canRemoveAllGroupsAtOnce() {
        if (app.groups().getGroupsCount() == 0) {
            app.groups().createGroup(new GroupData("", "test group", "test group", "test group"));
        }
        app.groups().removeAllGroups();
        Assertions.assertEquals(0, app.groups().getGroupsCount());
    }

    @Test
    public void canRemoveAllGroupsAtOnceWithHbm() {
        if (app.hbm().getGroupsCountHbm() == 0) {
            app.hbm().createGroupHbm(new GroupData().withName(randomString(10)));
        }
        app.groups().removeAllGroups();
        Assertions.assertEquals(0, app.hbm().getGroupsCountHbm());
    }

}
