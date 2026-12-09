package ru.smoragd.geometry;

import ru.smoragd.geometry.figures.Rectangle;
import ru.smoragd.geometry.figures.Square;
import ru.smoragd.geometry.figures.Triangle;

import java.util.List;
import java.util.Random;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Stream;

public class Geometry {
    public static void main(String[] args) {
/*        Square.printSquareArea(new Square(6.0));
        Square.printSquareArea(new Square (5.0));

        Square.printSquarePerimeter(new Square(2.5));
        Square.printSquarePerimeter(new Square (25.0));

        Rectangle.printRectangleArea(new Rectangle(3.0, 5.0));
        Rectangle.printRectangleArea(new Rectangle(7.2, 9.1));

        Triangle.printTriangleArea(new Triangle(6.0,6.0,6.0));
        Triangle.printTriangleArea(new Triangle(5.0,4.0,3.0));

        Triangle.printTrianglePerimeter(new Triangle(6.0,6.0,6.0));
        Triangle.printTrianglePerimeter(new Triangle(5.0,4.0,3.0));

        var squares = List.of(new Square(6.0), new Square(5.0));
        for (Square square : squares ) {
            Square.printSquareArea(square);
        }
        */

        //7 занятие: Функциональное программирование

        //создаем функцию-сапплаер (поставщик данных)
        //и заменили List.of на Stream.generate - ему в качестве параметра передается сапплаер
        //limit(5) - количество элементов, которые нужно сгенерировать сапплаеру (иначе - бесконечно)
        Supplier<Square> randomSquare = () -> new Square(new Random().nextDouble(100.0));
        var squares = Stream.generate(randomSquare).limit(5);
        //записываем функцию-консьюмер в переменную print и передаем ее в метод forEach,
        // который примет функцию ко всем элементам списка squares.
        // peek() не прерывает поток, объект идет дальше, а forEach() завершает движение, применяется в конце цепочки
/*        Consumer<Square> print = (square) -> {
            Square.printSquareArea(square);
            Square.printSquarePerimeter(square);
        };*/
        squares.peek(Square::printSquareArea).forEach(Square::printSquarePerimeter);

        //цикл+печать можно записать короче:
        //в метод forEach передается метод printSquareArea типа Square (т.е. описанный в классе Square):
        //squares.forEach(Square::printSquareArea);
        //squares.forEach(Square::printSquarePerimeter);
    }

}
