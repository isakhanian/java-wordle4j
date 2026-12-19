package ru.yandex.practicum;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class Wordle {
    public static void main(String[] args) {
    try (PrintWriter log = new PrintWriter(
            new FileWriter("wordle.log", StandardCharsets.UTF_8))) {
        try {
            WordleDictionaryLoader loader = new WordleDictionaryLoader(log);
            WordleDictionary dictionary = loader.load("words_ru.txt");
            WordleGame game = new WordleGame(dictionary, log);
            play(game);
        } catch (IOException | EmptyDictionaryException exception) {
            System.err.println(exception.getMessage());
            exception.printStackTrace(log);
        }
    } catch (IOException exception) {
        System.err.println("Не удалось создать лог-файл: "
                + exception.getMessage());
    }
}

    private static void play(WordleGame game) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Угадайте слово из пяти букв за шесть попыток.");
        System.out.println("Нажмите Enter, чтобы получить подсказку.");

        while (!game.isOver()) {
            System.out.println("Осталось попыток: " + game.getRemainingSteps());
            System.out.print("Введите слово: ");
            String input = scanner.nextLine();

            if (input.isBlank()) {
                try {
                    String suggestion = game.suggestWord();
                    System.out.println("Подсказка: " + suggestion);
                    System.out.println(game.guess(suggestion));
                } catch (NoHintAvailableException exception) {
                    System.out.println(exception.getMessage());
                } catch (InvalidWordException | WordNotFoundInDictionary exception) {
                    throw new IllegalStateException("Подсказка не прошла проверку", exception);
                }
                continue;
            }
            try {
                System.out.println(game.guess(input));
            } catch (InvalidWordException | WordNotFoundInDictionary exception) {
                System.out.println(exception.getMessage());
            }
        }

        System.out.println(game.isWon() ? "Вы выиграли!" : "Попытки закончились.");
        System.out.println("Загаданное слово: " + game.getAnswer());
    }
}
