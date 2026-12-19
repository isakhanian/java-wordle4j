package ru.yandex.practicum;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WordleTest {
    private PrintWriter testLog() {
        return new PrintWriter(new StringWriter());
    }

    @Test
    void dictionaryNormalizesAndFiltersWords() {
        WordleDictionary dictionary = new WordleDictionary(
                Arrays.asList("ЁЖИКИ", "ежики", "КОШКА", "кот", "hello", ""), testLog());
        assertEquals(2, dictionary.getWords().size());
        assertTrue(dictionary.contains("ёжики"));
        assertTrue(dictionary.contains("КОШКА"));
        assertFalse(dictionary.contains("кот"));
    }

    @Test
    void loaderReadsWordsFromUtf8File() throws IOException {
        Path file = Files.createTempFile("wordle-test", ".txt");
        try {
            Files.writeString(file, "ЁЖИКИ\nкошка\nкот\n", StandardCharsets.UTF_8);
            WordleDictionary dictionary = new WordleDictionaryLoader(testLog())
                    .load(file.toString());
            assertEquals(2, dictionary.getWords().size());
            assertTrue(dictionary.contains("ежики"));
        } finally {
            Files.deleteIfExists(file);
        }
    }

    @Test
    void feedbackMarksCorrectAndMisplacedLetters() {
        assertEquals("+^-^-", WordleGame.compareWords("гонец", "герой"));
        assertEquals("+++++", WordleGame.compareWords("герой", "герой"));
    }

    @Test
    void feedbackDoesNotOvercountRepeatedLetters() {
        assertEquals("+---+", WordleGame.compareWords("ааааа", "абвга"));
    }

    @Test
    void correctGuessWinsAndEndsGame() throws Exception {
        WordleDictionary dictionary = new WordleDictionary(List.of("кошка"), testLog());
        WordleGame game = new WordleGame(dictionary, testLog());
        assertEquals("+++++", game.guess("КОШКА"));
        assertTrue(game.isWon());
        assertTrue(game.isOver());
        assertEquals(5, game.getRemainingSteps());
    }

    @Test
    void invalidWordsUseAttempts() {
        WordleDictionary dictionary = new WordleDictionary(
                List.of("кошка"), testLog());

        WordleGame game = new WordleGame(dictionary, testLog());

        assertThrows(InvalidWordException.class,
                () -> game.guess("abc"));
        assertEquals(5, game.getRemainingSteps());

        assertThrows(WordNotFoundInDictionary.class,
                () -> game.guess("пицца"));
        assertEquals(4, game.getRemainingSteps());
}

    @Test
    void hintsAreNotRepeated() throws Exception {
        WordleDictionary dictionary = new WordleDictionary(List.of("кошка"), testLog());
        WordleGame game = new WordleGame(dictionary, testLog());
        assertEquals("кошка", game.suggestWord());
        assertThrows(NoHintAvailableException.class, game::suggestWord);
        assertEquals(6, game.getRemainingSteps());
    }

    @Test
    void emptyDictionaryCannotStart() {
        assertThrows(EmptyDictionaryException.class,
            () -> new WordleDictionary(
                    List.of("кот", "собака"), testLog()));
}

    @Test
    void invalidWordsCanEndGame() {
        WordleDictionary dictionary = new WordleDictionary(
                List.of("кошка"), testLog());

        WordleGame game = new WordleGame(dictionary, testLog());

        for (int i = 0; i < 6; i++) {
            assertThrows(InvalidWordException.class,
                    () -> game.guess("кот"));
        }

        assertEquals(0, game.getRemainingSteps());
        assertTrue(game.isOver());
        assertFalse(game.isWon());
}

}
