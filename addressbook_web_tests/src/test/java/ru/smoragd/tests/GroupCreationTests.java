package ru.smoragd.tests;

import com.fasterxml.jackson.databind.ObjectMapper;
import ru.smoragd.model.GroupData;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import com.fasterxml.jackson.core.type.TypeReference;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class GroupCreationTests extends TestBase {

    public static List<GroupData> groupProvider() throws IOException {
        var result = new ArrayList<GroupData>();
        for (var name : List.of("","group name")){
            for (var header : List.of("","group header")){
                for (var footer : List.of("","group footer")){
                    result.add(new GroupData().withName(name).withHeader(header).withFooter(footer));
                }
            }
        }
 /* Старый провайдер (без чтения из файла): for (int i = 0; i < 5; i++) {
            result.add(new GroupData()
                    .withName(randomString(i+10))
                    .withHeader(randomString(i+10))
                    .withFooter(randomString(i+10)));}*/

//3 метода прочитать содержимое файла groups.json (в строку или поток) и передать в mapper.readValue(...),
// чтобы получить List<GroupData>:

        // 1.) Метод прочитать файл построчно. Файл должен лежать в корне проекта.
        // Тогда ниже в mapper.readValue() передаем json, а не inputStream
//        var json = "";
//        try (var reader = new FileReader("groups.json");
//             var breader = new BufferedReader(reader);){
//                var line = breader.readLine();
//                while (line != null) {
//                    json = json + line;
//                    line = breader.readLine();
//                }  }

        // 2.) Еще метод прочитать файл целиком, не построчно. Файл должен лежать в корне проекта.
        // Тогда ниже в mapper.readValue() передаем json, а не inputStream
//        var json = Files.readString(Paths.get("groups.json"));

        //3.) Еще метод читать данные из файла. Файл должен лежать в src/test/resources (Gradle копирует оттуда в classpath).
        //.getResourceAsStream("groups.json") ищет файл в classpath, а не в рабочей директории, как File("groups.json").
        // Тогда ниже в mapper.readValue() передаем inputStream, а не json
        var inputStream = GroupCreationTests.class.getClassLoader()
                .getResourceAsStream("groups.json");
        var mapper = new ObjectMapper();

        //код для YAML
//        var inputStream = GroupCreationTests.class.getClassLoader()
//                .getResourceAsStream("groups.yaml");
//        var mapper = new YAMLMapper();

        //код для XML
//        var inputStream = GroupCreationTests.class.getClassLoader()
//                .getResourceAsStream("groups.xml");
//        var mapper = new XmlMapper();

        var value = mapper.readValue(inputStream, new TypeReference<List<GroupData>>(){});
        result.addAll(value);
        return result;
    }

//переписали генератор в функциональном стиле
    public static Stream<GroupData> randomGroupProvider() {
        Supplier<GroupData> randomGroup = () -> new GroupData()
                                                .withName(randomString(10))
                                                .withHeader(randomString(20))
                                                .withFooter(randomString(30));
        return Stream.generate(randomGroup).limit(3); //создается 3 рандомных группы
    }

    public static List<GroupData> negativeGroupProvider() {
        var result = new ArrayList<GroupData>(List.of(
                new GroupData("", "group name'","","")
        ));
        return result;
    }

    @ParameterizedTest
    @MethodSource("groupProvider")
    public void canCreateMultipleGroups(GroupData group) {
        var oldGroups = app.groups().getList();

        app.groups().createGroup(group);

        var newGroups = app.groups().getList();
        //compareById — компаратор, который упорядочивает группы по возрастанию id (от меньшего id  к бОльшему)
        Comparator<GroupData> compareById = (o1, o2) -> {
            return Integer.compare(Integer.parseInt(o1.id()), Integer.parseInt(o2.id()));
        };
        //сортируем элементы списка, передаем в sort() функцию-компаратор
        newGroups.sort(compareById);

        var expectedList = new ArrayList<>(oldGroups);
        //созданная группа в expectedList будет иметь id - как у последнего элемента newGroups
        //при этом хэдер и футер делаем "", чтобы они не участвовали в сравнении (не указать мы их не можем)
        expectedList.add(group.withId(newGroups.get(newGroups.size()-1).id()).withHeader("").withFooter(""));
        expectedList.sort(compareById);
        Assertions.assertEquals(expectedList, newGroups);
    }

    @ParameterizedTest
    @MethodSource("randomGroupProvider")
    public void canCreateGroupWithJdbcOrHbmOld(GroupData group) {
        //var oldGroups = app.jdbc().getGroupListJdbc();
        var oldGroups = app.hbm().getGroupListHbm();

        app.groups().createGroup(group);

//Проверка совпадения нового списка групп в БД с ожидаемым списком групп в БД:
        //var newGroups = app.jdbc().getGroupListJdbc();
        var newGroups = app.hbm().getGroupListHbm();

      //1.) compareById — компаратор, который упорядочивает группы по возрастанию id (от меньшего id  к бОльшему)
        Comparator<GroupData> compareById = (o1, o2) -> {
            return Integer.compare(Integer.parseInt(o1.id()), Integer.parseInt(o2.id()));
        };
        //сортируем элементы списка, передаем в sort() функцию-компаратор
        newGroups.sort(compareById);

        var maxId = newGroups.get(newGroups.size()-1).id(); //maxId - id последнего элемента newGroups
        var expectedList = new ArrayList<>(oldGroups);
        //созданная группа в expectedList будет иметь id==maxId
        //при этом хэдер и футер можно уже не очищать, тк мы можем их читать из БД (но не могли при работе с интерфейсом)
        expectedList.add(group.withId(maxId));
        expectedList.sort(compareById);
        Assertions.assertEquals(expectedList, newGroups);

//Проверка совпадения списка групп в интерфейсе с ожидаемым списком групп в БД:
        var newUiGroups = app.groups().getList();
        // 1. Сортируем UI-список по id (как БД-список ранее)
        newUiGroups.sort(compareById);
        // 2. Приводим БД-список к виду UI: очищаем header и footer
        var dbGroupsForUiComparison = new ArrayList<GroupData>();
        for (var g : newGroups) {
            dbGroupsForUiComparison.add(g.withHeader("").withFooter(""));
        }
        // 3. Сортируем приведённый БД-список по id (порядок должен совпадать с UI)
        dbGroupsForUiComparison.sort(compareById);
        // 4. Сравниваем
        Assertions.assertEquals(dbGroupsForUiComparison, newUiGroups);
    }

    @ParameterizedTest
    @MethodSource("randomGroupProvider")
    public void canCreateGroupWithHbmFunctional(GroupData group) {
        var oldGroups = app.hbm().getGroupListHbm();
        app.groups().createGroup(group);

//Проверка совпадения нового списка групп в БД с ожидаемым списком групп в БД:
        var newGroups = app.hbm().getGroupListHbm();
        //newGroups преобразуем в поток и находим в нем новую группу (которая не содержится в oldGroups)
        var extraGroups = newGroups.stream()
                .filter(g -> !oldGroups.contains(g))
                .collect(Collectors.toList());
        var newId = extraGroups.get(0).id(); //получили id новой группы, которой не было в старом списке

        var expectedList = new ArrayList<>(oldGroups);
        //созданная группа в expectedList будет иметь id==newId
        //при этом хэдер и футер можно уже не очищать, тк мы можем их читать из БД (но не могли при работе с интерфейсом)
        expectedList.add(group.withId(newId));
        Assertions.assertEquals(Set.copyOf(expectedList), Set.copyOf(newGroups));

//Проверка совпадения списка групп в интерфейсе с ожидаемым списком групп в БД:
        var newUiGroups = app.groups().getList();
        // Приводим БД-список к виду UI: очищаем header и footer
        var dbGroupsForUiComparison = new ArrayList<GroupData>();
        for (var g : newGroups) {
            dbGroupsForUiComparison.add(g.withHeader("").withFooter(""));
        }
        // Сравниваем
        Assertions.assertEquals(Set.copyOf(dbGroupsForUiComparison), Set.copyOf(newUiGroups));
    }

    @ParameterizedTest
    @MethodSource("negativeGroupProvider")
    public void canNotCreateGroup(GroupData group) {
        var oldGroups = app.groups().getList();

        app.groups().createGroup(group);

        var newGroups = app.groups().getList();
        Assertions.assertEquals(oldGroups, newGroups);
    }

/*    @ParameterizedTest
    @ValueSource(strings = {"group name","group name'"}) // второй вариант задания параметров теста
    public void canCreateGroup(String name) {
        int groupCount = app.groups().getCount();
        app.groups().createGroup(new GroupData(name, "group header", "group footer"));
        int newGroupCount = app.groups().getCount();
        Assertions.assertEquals(groupCount+1, newGroupCount);
    }*/

}
