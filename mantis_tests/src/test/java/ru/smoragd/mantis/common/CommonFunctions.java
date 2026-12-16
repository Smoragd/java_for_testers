package ru.smoragd.mantis.common;

import java.util.Random;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class CommonFunctions {

    public static String randomString(int n){
        var rnd = new Random();
        Supplier<Integer> randomNumbers = () -> rnd.nextInt(26);
        var result = Stream.generate(randomNumbers)
                .limit(n)
                .map(i -> ('a'+i)) //функция-трансформатор из числа создает код буквы (символа)
                .map(i -> Character.toString(i)) //функция-трансформатор из кода символа строит сам символ
                .collect(Collectors.joining()); //функция собирает отдельные символы в единую строку
        return result;
    }

}
