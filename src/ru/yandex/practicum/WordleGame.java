package ru.yandex.practicum;

import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import static ru.yandex.practicum.WordleDictionary.WORD_LENGTH;

public class WordleGame {

    private static final int MAX_STEPS = 6;
    private static final char CORRECT = '+';
    private static final char MISPLACED = '^';
    private static final char ABSENT = '-';

    private final String answer;
    private int steps = MAX_STEPS;
    private final WordleDictionary dictionary;
    private final PrintWriter log;
    private final List<String> enteredWords = new ArrayList<>();
    private final List<String> results = new ArrayList<>();
    private final Set<String> suggestedWords = new HashSet<>();
    private final Random random = new Random();
    private boolean won;

    public WordleGame(WordleDictionary dictionary, PrintWriter log) {
        this.dictionary = dictionary;
        this.log = log;
        this.answer = dictionary.randomWord();
        log.println("Игра создана. Ответ: " + answer);
    }

    public String guess(String input)
            throws InvalidWordException, WordNotFoundInDictionary {
        if (isOver()) {
            throw new IllegalStateException("Игра уже закончилась");
        }

        steps--;

        if (input == null) {
            throw new InvalidWordException("Введите слово из пяти русских букв");
        }

        String word = WordleDictionary.normalize(input);
        if (!WordleDictionary.isFiveLetterWord(word)) {
            throw new InvalidWordException("Слово должно состоять из пяти русских букв");
        }
        if (!dictionary.contains(word)) {
            throw new WordNotFoundInDictionary("Слова нет в словаре: " + word);
        }

        String feedback = compareWords(word, answer);
        enteredWords.add(word);
        results.add(feedback);
        won = word.equals(answer);
        log.println(String.format(
        "Ход: %s, ответ: %s, осталось попыток: %d",
        word, feedback, steps));
        return feedback;
    }

    public String suggestWord() throws NoHintAvailableException {
        List<String> possible = new ArrayList<>();
        for (String candidate : dictionary.getWords()) {
            if (suggestedWords.contains(candidate) || enteredWords.contains(candidate)) {
                continue;
            }
            boolean matches = true;
            for (int i = 0; i < enteredWords.size(); i++) {
                if (!compareWords(enteredWords.get(i), candidate).equals(results.get(i))) {
                    matches = false;
                    break;
                }
            }
            if (matches) {
                possible.add(candidate);
            }
        }
        if (possible.isEmpty()) {
            throw new NoHintAvailableException("Подходящих новых подсказок нет");
        }
        String suggestion = possible.get(random.nextInt(possible.size()));
        suggestedWords.add(suggestion);
        log.println("Предложена подсказка: " + suggestion);
        return suggestion;
    }

    public static String compareWords(String guess, String answer) {
    StringBuilder feedback = new StringBuilder(
            String.valueOf(ABSENT).repeat(WORD_LENGTH));
    boolean[] used = new boolean[WORD_LENGTH];

    for (int i = 0; i < WORD_LENGTH; i++) {
        if (guess.charAt(i) == answer.charAt(i)) {
            feedback.setCharAt(i, CORRECT);
            used[i] = true;
        }
    }

    for (int i = 0; i < WORD_LENGTH; i++) {
        if (feedback.charAt(i) == CORRECT) {
            continue;
        }

        for (int j = 0; j < WORD_LENGTH; j++) {
            if (!used[j] && guess.charAt(i) == answer.charAt(j)) {
                feedback.setCharAt(i, MISPLACED);
                used[j] = true;
                break;
            }
        }
    }

    return feedback.toString();
}

    public int getRemainingSteps() {
        return steps;
    }

    public boolean isWon() {
        return won;
    }

    public boolean isOver() {
        return won || steps == 0;
    }

    public String getAnswer() {
        return answer;
    }
}
