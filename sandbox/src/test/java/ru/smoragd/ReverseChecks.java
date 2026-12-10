package ru.smoragd;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

public class ReverseChecks {

    @Test
    void testSqrt() {
        var input = 5.0;
        var result = Math.sqrt(input);
        var reverse = result * result;
        Assertions.assertEquals(input, reverse, 0.000001);
    }
    @Test
    void testSort() {
        var input = new ArrayList<>(List.of(3, 7, 4, 9, 0));
        input.sort(Integer::compareTo); //сортируем список по возрастанию функцией-компаратором
        //1. Assertions.assertEquals(List.of(0, 3, 4, 7, 9), input);
        //2. или:
        for (int i = 0; i < input.size()-1; i++) {
            Assertions.assertTrue(input.get(i) <= input.get(i+1)); //проверяет, что список input сортированный
        }
    }
}
