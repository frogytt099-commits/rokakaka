package fun.rockstarity.api.helpers.math;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;

import lombok.experimental.UtilityClass;

/**
 * @author Malenkiy
 * @since 24 июл. 2024 г.
 */

/**
 * Мы слишком разные во всём
 * Не могу понять твои коды
 * Вижу код RussianNumberParser
 * Но с тобой код не такой тусклый
 * Пройдет много лет
 * Я хлопну тебя по плечу
 * Я хочу забыть твой код
 * Хочу..
 * 
 * Я хочу твой код забыть
 * Но я помню этот код
 * Мягкий хохот в дискорде
 * Под звук капель сентября
 * Мониторю югейм (yougame.biz), где ты снова пастишь (Пастишь)
 * Говорю всем, что мне похуй, но на самом деле (У-у)
 * Храню твои коды (Коды), на своей мобиле (Realme)
 * Так хочу, но не могу - не знаю что мне делать
 * 
 * А я хотел быть с норм сурсом (Только с селфкодом)
 * Просто дай спастить, большего не нужно (Большего не нужно)
 * Думал о твоем щиткоде перед сном
 * Знаю, что щиткод, но не делай хуже
 * 
 * Тону с кодом термадоле
 * Руки на мои ладони
 * Не хотел брать тебя кодить
 * Но зачем тогда позволил?
 * Ты - щиткодер, меня ломит
 * Лучший пастер, который пастил
 * Спросишь, почему мы пастим
 * Честно говоря, не помню
 * 
 * Я хочу твой код забыть
 * Но я помню этот код
 * Мягкий хохот в дискорде
 * Под звук капель сентября
 * Мониторю югейм (yougame.biz), где ты снова пастишь (Пастишь)
 * Говорю всем, что мне похуй, но на самом деле (У-у)
 * Храню твои коды (Коды), на своей мобиле (Realme)
 * Так хочу, но не могу - не знаю что мне делать
 * 
 * Я хочу твой код забыть
 * Но я помню этот код
 * Мягкий хохот в дискорде
 * Под звук капель сентября...
 */

@UtilityClass
public class RussianNumberParser {
    private final Map<String, Integer> numberMap;
    private final Map<String, Integer> tensMap;
    private final Map<String, Integer> hundredsMap;
    private final Map<String, Integer> thousandsMap;
    private final Map<String, BiFunction<Integer, Integer, Integer>> operations;
    
    static {
        numberMap = new HashMap<>();
        numberMap.put("ноль", 0);
        numberMap.put("один", 1);
        numberMap.put("одна", 1);
        numberMap.put("одни", 1);
        numberMap.put("два", 2);
        numberMap.put("две", 2);
        numberMap.put("три", 3);
        numberMap.put("четыре", 4);
        numberMap.put("пять", 5);
        numberMap.put("шесть", 6);
        numberMap.put("семь", 7);
        numberMap.put("восемь", 8);
        numberMap.put("девять", 9);
        numberMap.put("десять", 10);
        numberMap.put("одиннадцать", 11);
        numberMap.put("двенадцать", 12);
        numberMap.put("тринадцать", 13);
        numberMap.put("четырнадцать", 14);
        numberMap.put("пятнадцать", 15);
        numberMap.put("шестнадцать", 16);
        numberMap.put("семнадцать", 17);
        numberMap.put("восемнадцать", 18);
        numberMap.put("девятнадцать", 19);
    
        tensMap = new HashMap<>();
        tensMap.put("двадцать", 20);
        tensMap.put("тридцать", 30);
        tensMap.put("сорок", 40);
        tensMap.put("писят", 50);
        tensMap.put("пятьдесят", 50);
        tensMap.put("шестьдесят", 60);
        tensMap.put("семьдесят", 70);
        tensMap.put("восемьдесят", 80);
        tensMap.put("девяносто", 90);
    
        hundredsMap = new HashMap<>();
        hundredsMap.put("сто", 100);
        hundredsMap.put("двести", 200);
        hundredsMap.put("триста", 300);
        hundredsMap.put("четыреста", 400);
        hundredsMap.put("пятьсот", 500);
        hundredsMap.put("шестьсот", 600);
        hundredsMap.put("семьсот", 700);
        hundredsMap.put("восемьсот", 800);
        hundredsMap.put("девятьсот", 900);
        
        thousandsMap = new HashMap<>();
        thousandsMap.put("тысяча", 1000);
        thousandsMap.put("две тысячи", 2000);
        thousandsMap.put("три тысячи", 3000);
        thousandsMap.put("четыре тысячи", 4000);
        thousandsMap.put("пять тысяч", 5000);
        thousandsMap.put("шесть тысяч", 6000);
        thousandsMap.put("семь тысяч", 7000);
        thousandsMap.put("восемь тысяч", 8000);
        thousandsMap.put("девять тысяч", 9000);
        
        operations = new HashMap<>();
        operations.put("плюс", (a, b) -> a + b);
        operations.put("минус", (a, b) -> a - b);
        operations.put("умножить", (a, b) -> a * b);
        operations.put("на", (a, b) -> a * b);
        operations.put("разделить", (a, b) -> a / b);
        operations.put("делить", (a, b) -> a / b);
        operations.put("по", (a, b) -> a / b);
    }
    
    public int parseRussianNumber(String input) {
        int result = 0;
        int current = 0;
    
        String[] parts = input.toLowerCase().split("\\s+");
    
        boolean isNegative = false;
        int index = 0;
        if (parts.length > 0 && (parts[0].equals("минус") || parts[0].equals("-"))) {
            isNegative = true;
            index = 1;
        }
    
        BiFunction<Integer, Integer, Integer> operation = null;
        int operand = 0;
    
        for (int i = index; i < parts.length; i++) {
            String part = parts[i];
    
            if (operations.containsKey(part)) {
                operation = operations.get(part);
            } else if (thousandsMap.containsKey(part)) {
                current += thousandsMap.get(part);
            } else if (hundredsMap.containsKey(part)) {
                current += hundredsMap.get(part);
            } else if (tensMap.containsKey(part)) {
                current += tensMap.get(part);
            } else if (numberMap.containsKey(part)) {
                current += numberMap.get(part);
            } else {
                continue;
            }
    
            if (operation != null && current != 0) {
                operand = current;
                current = 0;
            }
        }
    
        if (operation != null) {
            result = operation.apply(result, operand);
        } else {
            result = current;
        }
    
        if (isNegative) result = -result;
    
        return result;
    }

    public String convert(String expression) {
        StringBuilder mathExpression = new StringBuilder();
        String[] parts = expression.toLowerCase().split("\\s+");

        boolean hasPendingMultiply = false;

        for (String part : parts) {
            if (numberMap.containsKey(part)) {
                mathExpression.append(numberMap.get(part));
            } else if (tensMap.containsKey(part)) {
                mathExpression.append(tensMap.get(part));
            } else if (hundredsMap.containsKey(part)) {
                mathExpression.append(hundredsMap.get(part));
            } else if (thousandsMap.containsKey(part)) {
                mathExpression.append(thousandsMap.get(part));
            } else if (operations.containsKey(part)) {
                switch (part) {
                    case "плюс":
                        mathExpression.append("+");
                        break;
                    case "минус":
                        mathExpression.append("-");
                        break;
                    case "умножить":
                        hasPendingMultiply = true;
                        break;
                    case "на":
                        if (hasPendingMultiply) {
                            mathExpression.append("*");
                            hasPendingMultiply = false;
                        } else {
                            mathExpression.append("/");
                        }
                        break;
                    case "разделить":
                        hasPendingMultiply = false;
                        break;
                    case "делить":
                        hasPendingMultiply = false;
                        break;
                    case "по":
                        mathExpression.append("/");
                        break;
                }
            } else {
                continue;
            }
        }
        
        return mathExpression.toString();
    }
}
