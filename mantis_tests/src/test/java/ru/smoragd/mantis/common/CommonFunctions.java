package ru.smoragd.mantis.common;

import org.jspecify.annotations.Nullable;
import ru.smoragd.mantis.model.MailMessage;

import java.util.List;
import java.util.Random;
import java.util.function.Supplier;
import java.util.regex.Pattern;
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

    //извлекаем ссылку из письма
    public static String extractUrl(String text) {
        var pattern = Pattern.compile("http://\\S*");
        var matcher = pattern.matcher(text);
        if (matcher.find()) {
            return text.substring(matcher.start(), matcher.end());
        }
        throw new IllegalArgumentException("В тексте не найдена ссылка");
    }


}
