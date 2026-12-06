package ru.smoragd.geometry;

import ru.smoragd.geometry.figures.Rectangle;
import ru.smoragd.geometry.figures.Square;
import ru.smoragd.geometry.figures.Triangle;

import java.util.List;
import java.util.function.Consumer;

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
        Triangle.printTrianglePerimeter(new Triangle(5.0,4.0,3.0));*/

        //7 занятие: Функциональное программирование

        var squares = List.of(new Square(6.0), new Square(5.0));
        //этот цикл можно заменить на функцию ниже:
/*        for (Square square : squares ) {
            Square.printSquareArea(square);
        }*/
        //записываем функцию-консьюмер в переменную print и передаем ее в метод forEach,
        // который примет функцию ко всем элементам списка squares
        Consumer<Square> print = (square) -> {
            Square.printSquareArea(square);
        };
        squares.forEach(print);
        //можно то же самое записать так: в метод forEach передается метод printSquareArea типа Square (описанный в классе Square)
        squares.forEach(Square::printSquareArea);
    }

}
