package ru.yandex.practicum;

import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

public class WordleDictionary {
    private final List<String> words = new ArrayList<>();
    private final Set<String> wordSet = new HashSet<>();
    private final PrintWriter log;
    private final Random random = new Random();

    public WordleDictionary(List<String> sourceWords, PrintWriter log) {
        this.log = log;
        for (String word : sourceWords) {
            String normalized = normalize(word);
            if (isFiveLetterWord(normalized) && wordSet.add(normalized)) {
                words.add(normalized);
            }
        }
        if (words.isEmpty()) {
            throw new IllegalStateException("В словаре нет подходящих пятибуквенных слов");
        }
        log.println("Словарь подготовлен: " + words.size() + " слов");
    }

    public static String normalize(String word) {
        return word.trim().toLowerCase(Locale.ROOT).replace('ё', 'е');
    }

    public static boolean isFiveLetterWord(String word) {
        if (word.length() != 5) {
            return false;
        }
        for (int i = 0; i < word.length(); i++) {
            char ch = word.charAt(i);
            if (ch < 'а' || ch > 'я') {
                return false;
            }
        }
        return true;
    }

    public boolean contains(String word) {
        return wordSet.contains(normalize(word));
    }

    public List<String> getWords() {
        return Collections.unmodifiableList(words);
    }

    public String randomWord() {
        return words.get(random.nextInt(words.size()));
    }
}
