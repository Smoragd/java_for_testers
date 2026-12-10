package ru.smoragd.collections;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.*;

public class CollectionTests {

    @Test
    void arrayTests(){
        //var array = new String[]{"a","b","c"};

        var array = new String[3];
        Assertions.assertEquals(3, array.length);
        array[0]="a";
        Assertions.assertEquals("a",array[0]);

        array[0]="d";
        Assertions.assertEquals("d",array[0]);
    }

    @Test
    void listTests(){ //тесты для списков
        //пустой список - требует указания типа данных и ручного заполнения элементов:
        //var list = new ArrayList<String>();
        //Assertions.assertEquals(0, list.size());
        //list.add("a");
        //list.add("b");
        //list.add("c");

        //список при помощи List.of - предзаполненный, но не модифицируемый:
        //var list = List.of("a","b","c");

        //поэтому предзаполненный значениями список можно передать прямо в конструктор + не указывать тип данных:
        var list = new ArrayList<>(List.of("a","b","c"));
        Assertions.assertEquals(3, list.size());
        Assertions.assertEquals("a",list.get(0));

        list.set(0,"d"); // изменение значения
        Assertions.assertEquals("d",list.get(0));

        list.add(2, "e"); // добавление значения
        Assertions.assertEquals("e",list.get(2));
        Assertions.assertEquals("c",list.get(3));

        Assertions.assertEquals("e", list.remove(2)); // удаление по индексу
        Assertions.assertEquals("c", list.get(2));

        list.add(2, "d");
        list.remove("d"); // удаление по значению
        Assertions.assertEquals("c", list.get(2));
    }

    //множества set
    @Test
    void setTests(){ //тесты для множества
        //var set = Set.of("a","b","c","a");
        //создаем список и копируем в множество - элемент "а" скопировался один раз, в списке будет 3 уникальных элемента
        //Set.of и Set.copyOf возвращают немодифицируемый список. Чтобы редактировать - нужно вызвать конструктор HashSet<>
        //var set = Set.copyOf(List.of("a","b","c","a"));
        var set = new HashSet<>(List.of("a","b","c","a"));
        Assertions.assertEquals(3, set.size());


        //способы получения элементов множества:
        //Object[] array = set.toArray(); //1. преобразовать множество в массив и взять элемент с определенным индексом
        //Object element = array[1];
        //set.iterator().next(); //2. вернется какой-то произвольный элемент множества
        var element = set.stream().findAny().get(); //3. преобразовать в поток и взять any элемент или findFirst() - первый
        System.out.println("element =  " + element);

        //добавление элементов в множество:
        set.add("d");
        Assertions.assertEquals(4, set.size());

        set.add("b");//добавляем дублирующий элемент - размер множества не меняется
        Assertions.assertEquals(4, set.size());
    }

    //словари или ассоциативные массивы Map
    @Test
    void testMap(){
        var digits = new HashMap<Character,String>();
        digits.put('1',"one");
        digits.put('2',"two");
        digits.put('3',"three");
        Assertions.assertEquals("one", digits.get('1'));

        digits.put('1',"один"); //ключ в словаре не может повторяться, повторное назначение сотрет предыдущее
        Assertions.assertEquals("один", digits.get('1'));
    }
}
