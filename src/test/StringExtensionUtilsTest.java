package test;

import extension.StringExtensionUtils;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.DynamicTest.dynamicTest;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

@DisplayName("StringExtensionUtils")
class StringExtensionUtilsTest {

    @Nested
    @DisplayName("maskEmail")
    class MaskEmailTests {

        @Test
        @DisplayName("Точки в имени пользователя")
        void usernameWithDots_masksCorrectly() {
            assertEquals("a***c@mail.ru", StringExtensionUtils.maskEmail("a.b.c@mail.ru"));
        }

        @Test
        @DisplayName("Поддомен в домене")
        void subdomainEmail_onlyUsernameIsMasked() {
            assertEquals("a*****n@sub.mail.ru", StringExtensionUtils.maskEmail("abrahan@sub.mail.ru"));
        }

        @Test
        @DisplayName("Несколько символов @ - скрытие по первому вхождению")
        void multipleAtSigns_masksAtFirstAt() {
            IllegalArgumentException exception1 = assertThrows(IllegalArgumentException.class, () -> StringExtensionUtils.maskEmail("ab@invalid@example.com"));
            assertEquals("в email не больше 1 '@'", exception1.getMessage());
        }

        @Test
        @DisplayName("Пустое имя пользователя (@domain)")
        void emptyUsername_returnsUnchanged() {
            assertEquals("@mail.ru", StringExtensionUtils.maskEmail("@mail.ru"));
        }

        @Test
        @DisplayName("Пустая строка")
        void emptyString_returnsUnchanged() {
            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> StringExtensionUtils.maskEmail(""));

            assertEquals("в email должен быть домен после '@'", exception.getMessage());
        }

        @Test
        @DisplayName("Строка без @ - без изменений")
        void noAtSign_returnsUnchanged() {
            assertEquals("alexandermail.ru", StringExtensionUtils.maskEmail("alexandermail.ru"));
        }

        @Test
        @DisplayName("Строка содержит только @")
        void onlyAtSign_returnsUnchanged() {
            IllegalArgumentException exception1 = assertThrows(IllegalArgumentException.class, () -> StringExtensionUtils.maskEmail("@"));
            assertEquals("в email должен быть домен после '@'", exception1.getMessage());
        }


        @Test
        @SuppressWarnings("DataFlowIssue")
        @DisplayName("null -> возвращает null")
        void nullInput_returnsNull() {
            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> StringExtensionUtils.maskEmail(null));

            assertEquals("email не может быть null", exception.getMessage());
        }

        @TestFactory
        @DisplayName("Имя из 1-5 символов")
        Stream<DynamicTest> parametrized() {
            Map<String, String> cases = new LinkedHashMap<>();
            cases.put("a@mail.ru", "a@mail.ru");
            cases.put("ab@mail.ru", "a*@mail.ru");
            cases.put("abc@mail.ru", "a*c@mail.ru");
            cases.put("abcd@mail.ru", "a**d@mail.ru");
            cases.put("abcde@mail.ru", "a***e@mail.ru");
            cases.put("alexander@mail.ru", "a*******r@mail.ru");

            cases.put("1@mail.ru", "1@mail.ru");
            cases.put("12@mail.ru", "1*@mail.ru");
            cases.put("123@mail.ru", "1*3@mail.ru");
            cases.put("1234@mail.ru", "1**4@mail.ru");
            cases.put("12345@mail.ru", "1***5@mail.ru");
            cases.put("123456789@mail.ru", "1*******9@mail.ru");



            return cases.entrySet().stream().map(e -> dynamicTest(
                    "\"" + e.getKey() + "\" -> \"" + e.getValue() + "\"",
                    () -> assertEquals(e.getValue(), StringExtensionUtils.maskEmail(e.getKey()))
            ));
        }
    }


    @Nested
    @DisplayName("transliteration")
    class TransliterationTests {


        @Test
        @DisplayName("Два слова")
        void twoWords_defaultSeparator() {
            assertEquals("Ivan Ivanov", StringExtensionUtils.transliteration("Иван Иванов"));
        }

        @Test
        @DisplayName("Два слова с разделителем '?'")
        void twoWords_customQuestionMarkSeparator() {
            assertEquals("Ivan?Ivanov", StringExtensionUtils.transliteration("Иван Иванов", "?"));
        }

        @Test
        @DisplayName("Одно слово")
        void singleWord_noSeparatorNeeded() {
            assertEquals("Ivan", StringExtensionUtils.transliteration("Иван"));
        }

        @Test
        @DisplayName("Одно слово с пробелом")
        void singleWordSpace_noSeparatorNeeded() {
            assertEquals("Ivan ", StringExtensionUtils.transliteration("Иван "));
        }

        @Test
        @DisplayName("Строка кириллица + латиница")
        void mixedRussianEnglish_defaultSeparator() {
            assertEquals("Ivanov John", StringExtensionUtils.transliteration("Иванов John"));
            assertEquals("Ivanov123аьd789John", StringExtensionUtils.transliteration("Иванов John", "123аьd789"));
        }


        @Test
        @DisplayName("Строка только из латиницы - возвращается без изменений")
        void latinOnlyString_returnsUnchanged() {
            assertEquals("Ivanov John", StringExtensionUtils.transliteration("Ivanov John"));
        }

        @Test
        @DisplayName("Строка только из цифр")
        void digitsOnlyString_returnsUnchanged() {
            assertEquals("12345", StringExtensionUtils.transliteration("12345"));
        }

        @Test
        @DisplayName("Пустая строка")
        void emptyString_returnsEmpty() {
            assertEquals("", StringExtensionUtils.transliteration(""));
        }

        @Test
        @DisplayName("null-текст выбрасывает исключение")
        @SuppressWarnings("DataFlowIssue")
        void nullText_returnsNull() {
            IllegalArgumentException exception1 = assertThrows(IllegalArgumentException.class, () -> StringExtensionUtils.transliteration(null));
            assertEquals("текст не может быть null", exception1.getMessage());

            IllegalArgumentException exception2 = assertThrows(IllegalArgumentException.class, () -> StringExtensionUtils.transliteration(null, "_"));
            assertEquals("текст не может быть null", exception2.getMessage());

            IllegalArgumentException exception3 = assertThrows(IllegalArgumentException.class, () -> StringExtensionUtils.transliteration(null, null));
            assertEquals("текст не может быть null", exception3.getMessage());
        }

        @Test
        @DisplayName("null-разделитель выбрасывает исключение")
        @SuppressWarnings("DataFlowIssue")
        void nullSeparator_throwsException() {
            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> StringExtensionUtils.transliteration("Иван Иванов", null));

            assertEquals("separator не может быть null", exception.getMessage());
        }

        @Test
        @DisplayName("Строка только из пробелов")
        void onlySpaces_replacedWithSeparators() {
            assertEquals("__", StringExtensionUtils.transliteration("  ", "_"));
        }

        @Test
        @DisplayName("Строка со спецсимволами")
        void specialChars_keptAsIs() {
            assertEquals("Ivanov!12(.?)$3 John", StringExtensionUtils.transliteration("Ivanov!12(.?)$3 John"));
        }

        @TestFactory
        @DisplayName("Нижний регистр букв алфавита")
        Stream<DynamicTest> parametrized_alphabet() {
            Map<String, String> cases = new LinkedHashMap<>();
            cases.put("а", "a");
            cases.put("б", "b");
            cases.put("в", "v");
            cases.put("г", "g");
            cases.put("д", "d");
            cases.put("е", "e");
            cases.put("ё", "e");
            cases.put("ж", "zh");
            cases.put("з", "z");
            cases.put("и", "i");
            cases.put("й", "i");
            cases.put("к", "k");
            cases.put("л", "l");
            cases.put("м", "m");
            cases.put("н", "n");
            cases.put("о", "o");
            cases.put("п", "p");
            cases.put("р", "r");
            cases.put("с", "s");
            cases.put("т", "t");
            cases.put("у", "u");
            cases.put("ф", "f");
            cases.put("х", "h");
            cases.put("ц", "c");
            cases.put("ч", "ch");
            cases.put("ш", "sh");
            cases.put("щ", "sh'");
            cases.put("ъ", "");
            cases.put("ы", "i");
            cases.put("ь", "");
            cases.put("э", "e");
            cases.put("ю", "yu");
            cases.put("я", "ya");

            cases.put("А", "A");
            cases.put("Б", "B");
            cases.put("В", "V");
            cases.put("Г", "G");
            cases.put("Д", "D");
            cases.put("Е", "E");
            cases.put("Ё", "E");
            cases.put("Ж", "Zh");
            cases.put("З", "Z");
            cases.put("И", "I");
            cases.put("Й", "I");
            cases.put("К", "K");
            cases.put("Л", "L");
            cases.put("М", "M");
            cases.put("Н", "N");
            cases.put("О", "O");
            cases.put("П", "P");
            cases.put("Р", "R");
            cases.put("С", "S");
            cases.put("Т", "T");
            cases.put("У", "U");
            cases.put("Ф", "F");
            cases.put("Х", "H");
            cases.put("Ц", "C");
            cases.put("Ч", "Ch");
            cases.put("Ш", "Sh");
            cases.put("Щ", "Sh'");
            cases.put("Ъ", "");
            cases.put("Ы", "I");
            cases.put("Ь", "");
            cases.put("Э", "E");
            cases.put("Ю", "Yu");
            cases.put("Я", "Ya");


            return cases.entrySet().stream().map(e -> dynamicTest(
                    "\"" + e.getKey() + "\" -> \"" + e.getValue() + "\"",
                    () -> assertEquals(e.getValue(), StringExtensionUtils.transliteration(e.getKey()))
            ));
        }


        @ParameterizedTest(name = "\"{0}\" -> \"{1}\"")
        @MethodSource("provideAdditionCases")
        void testAddition(String a, String expected) {
            assertEquals(expected, StringExtensionUtils.transliteration(a));
        }

        private static Stream<Arguments> provideAdditionCases() {
            return Stream.of(
                    Arguments.of("А", "A"), Arguments.of("Б", "B"), Arguments.of("В", "V"),
                    Arguments.of("Г", "G"), Arguments.of("Д", "D"), Arguments.of("Е", "E"),
                    Arguments.of("Ё", "E"), Arguments.of("Ж", "Zh"), Arguments.of("З", "Z"),
                    Arguments.of("И", "I"), Arguments.of("Й", "I"), Arguments.of("К", "K"),
                    Arguments.of("Л", "L"), Arguments.of("М", "M"), Arguments.of("Н", "N"),
                    Arguments.of("О", "O"), Arguments.of("П", "P"), Arguments.of("Р", "R"),
                    Arguments.of("С", "S"), Arguments.of("Т", "T"), Arguments.of("У", "U"),
                    Arguments.of("Ф", "F"), Arguments.of("Х", "H"), Arguments.of("Ц", "C"),
                    Arguments.of("Ч", "Ch"), Arguments.of("Ш", "Sh"), Arguments.of("Щ", "Sh'"),
                    Arguments.of("Ъ", ""), Arguments.of("Ы", "I"), Arguments.of("Ь", ""),
                    Arguments.of("Э", "E"), Arguments.of("Ю", "Yu"), Arguments.of("Я", "Ya")
            );
        }


        @ParameterizedTest(name = "\"{0}\" -> \"{1}\"")
        @CsvSource({
                "А, A", "Б, B", "В, V",
                "Г, G", "Д, D", "Е, E",
                "Ё, E", "Ж, Zh", "З, Z",
                "И, I", "Й, I", "К, K",
                "Л, L", "М, M", "Н, N",
                "О, O", "П, P", "Р, R",
                "С, S", "Т, T", "У, U",
                "Ф, F", "Х, H", "Ц, C",
                "Ч, Ch", "Ш, Sh", "Щ, Sh'",
                "Ъ, ''", "Ы, I", "Ь, ''",
                "Э, E", "Ю, Yu", "Я, Ya"
        })
        void transliteratedTest(String input, String expected) {
            String actual = StringExtensionUtils.transliteration(input);

            assertEquals(expected, actual);
        }

        @ParameterizedTest(name = "\"{0}\" -> \"{1}\"")
        @CsvFileSource(
                resources = "/test-data/transliteration.csv"
        )
        void transliteration_fromCsvFile(String input, String expected) {
            String actual = StringExtensionUtils.transliteration(input);

            assertEquals(expected, actual);
        }
    }


    @Nested
    @DisplayName("truncate")
    class TruncateTests {


        @Test
        @DisplayName("Длинная строка, лимит по умолчанию (16) - усекается с '...'")
        void longString_defaultLimit_truncatedWithPlaceholder() {
            String input = "39 новых фич, доступных в Java 21";
            String expected = "39 новых фич, до...";
            assertEquals(expected, StringExtensionUtils.truncate(input));
        }

        @Test
        @DisplayName("Пробел на границе удаляется")
        void longString_limit9_trailingSpaceRemovedBeforePlaceholder() {
            assertEquals("39 новых...", StringExtensionUtils.truncate("39 новых фич, доступных в Java 21", 9));
        }

        @Test
        @DisplayName("Строка короче лимита")
        void shortString_noTruncation() {
            assertEquals("фич", StringExtensionUtils.truncate("фич", 20));
        }

        @Test
        @DisplayName("Длина строки ровно равна лимиту")
        void stringSameLengthAsLimit_noTruncation() {
            assertEquals("12345", StringExtensionUtils.truncate("12345", 5));
        }

        @Test
        @DisplayName("Строка заканчивается пробелами")
        void originalHasTrailingSpaces_partNeedsTruncation_allSpacesRemoved() {
            assertEquals("A", StringExtensionUtils.truncate("A                ", 3));
        }

        @Test
        @DisplayName("Несколько пробелов на границе усечения")
        void multipleSpacesAtCutoff_allRemovedBeforePlaceholder() {
            assertEquals("abc...", StringExtensionUtils.truncate("abc   def", 6));
        }

        @Test
        @DisplayName("Строка состоит из слова и множества пробелов в конце")
        void wordFollowedByManySpaces_spacesNeverInResult() {
            assertEquals("Hello", StringExtensionUtils.truncate("Hello      ", 10));
        }

        @Test
        @DisplayName("Пустая строка")
        void emptyString_returnsEmpty() {
            assertEquals("", StringExtensionUtils.truncate("", 5));
        }

        @Test
        @DisplayName("Строка только из пробелов")
        void onlySpaces_returnsEmpty() {
            assertEquals("", StringExtensionUtils.truncate("     ", 3));
        }

        @Test
        @DisplayName("Лимит 0, строка непустая")
        void zeroLimit_nonEmptyString_returnsPlaceholder() {
            assertEquals("...", StringExtensionUtils.truncate("Привет", 0));
        }

        @Test
        @DisplayName("Лимит 0, пустая строка -> пустая строка")
        void zeroLimit_emptyString_returnsEmpty() {
            assertEquals("", StringExtensionUtils.truncate("", 0));
        }

        @Test
        @DisplayName("Лимит 1 - сохраняется первый символ")
        void limitOne_firstCharKept() {
            assertEquals("П...", StringExtensionUtils.truncate("Привет", 1));
        }

        @Test
        @DisplayName("Строка из одного символа, лимит 1")
        void singleCharStringLimitOne_noTruncation() {
            assertEquals("A", StringExtensionUtils.truncate("A", 1));
        }

        @Test
        @DisplayName("Строка из спецсимволов")
        void specialCharsString_truncatedCorrectly() {
            assertEquals("!@#$%...", StringExtensionUtils.truncate("!@#$%^&*()", 5));
        }

        @Test
        @DisplayName("null-строка")
        void nullText_throwsIllegalArgumentException() {
            IllegalArgumentException exception1 = assertThrows(IllegalArgumentException.class,
                    () -> StringExtensionUtils.truncate(null));
            assertEquals("Строка не может быть null", exception1.getMessage());

            IllegalArgumentException exception2 = assertThrows(IllegalArgumentException.class,
                    () -> StringExtensionUtils.truncate(null, 5));
            assertEquals("Строка не может быть null", exception2.getMessage());
        }

        @Test
        @DisplayName("Отрицательный лимит")
        void negativeLimitThrowsIllegalArgumentException() {
            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                    () -> StringExtensionUtils.truncate("Привет", -1));
            assertEquals("Максимальная длина не может быть отрицательной", exception.getMessage());
        }

    }


    @Nested
    @DisplayName("extractHashtags")
    class ExtractHashtagsTests {
        @Test
        @DisplayName("Несколько хештегов с повтором")
        void multipleHashtagsWithDuplicate_uniqueReturned() {
            String[] result = StringExtensionUtils.extractHashtags(
                    "Изучаю #javascript и #WebDev! А вы? #javascript");
            assertArrayEquals(new String[]{"#javascript", "#WebDev"}, result);
        }

        @Test
        @DisplayName("Один хештег")
        void singleHashtag_returnsSingleElement() {
            assertArrayEquals(new String[]{"#javascript"},
                    StringExtensionUtils.extractHashtags("Изучаю #javascript!"));
        }

        @Test
        @DisplayName("Хештег содержит подчёркивание")
        void hashtagWithUnderscore_recognized() {
            assertArrayEquals(new String[]{"#java_script"},
                    StringExtensionUtils.extractHashtags("Изучаю #java_script"));
        }

        @Test
        @DisplayName("Хештег содержит цифры")
        void hashtagWithDigits_recognized() {
            assertArrayEquals(new String[]{"#java21"},
                    StringExtensionUtils.extractHashtags("Изучаю #java21"));
        }

        @Test
        @DisplayName("Порядок элементов соответствует первому вхождению в тексте")
        void orderPreservedByFirstOccurrence() {
            String[] result = StringExtensionUtils.extractHashtags("#c #b #a #c #b");
            assertArrayEquals(new String[]{"#c", "#b", "#a"}, result);
        }

        @Test
        @DisplayName("Строка без хештегов")
        void noHashtags_returnsEmptyArray() {
            assertArrayEquals(new String[]{},
                    StringExtensionUtils.extractHashtags("Изучаю javascript и WebDev! А вы? javascript"));
        }

        @Test
        @DisplayName("# без символов после него")
        void isolatedHash_notRecognized() {
            assertArrayEquals(new String[]{},
                    StringExtensionUtils.extractHashtags("Изучаю javascript# и WebDev! А вы? javascript"));
        }

        @Test
        @DisplayName("# с кириллицей - не является хештегом ")
        void hashWithCyrillic_notRecognized() {
            assertArrayEquals(new String[]{},
                    StringExtensionUtils.extractHashtags("Изучаю #жаба"));
        }

        @Test
        @DisplayName("Одинаковые хештеги повторяются много раз")
        void sameHashtagRepeated_returnedOnlyOnce() {
            assertArrayEquals(new String[]{"#java"}, StringExtensionUtils.extractHashtags(
                    "#java #java #java #java"));
        }


        @Test
        @DisplayName("Пустая строка")
        void emptyString_returnsEmptyArray() {
            assertArrayEquals(new String[]{},
                    StringExtensionUtils.extractHashtags(""));
        }

        @Test
        @DisplayName("Строка содержит только символ #")
        void onlyHashSymbol_returnsEmptyArray() {
            assertArrayEquals(new String[]{},
                    StringExtensionUtils.extractHashtags("#"));
        }

        @Test
        @DisplayName("Строка состоит только из хештегов")
        void onlyHashtags_allReturned() {
            assertArrayEquals(new String[]{"#a", "#b", "#c"},
                    StringExtensionUtils.extractHashtags("#a #b #c"));
        }

        @Test
        @DisplayName("Строка состоит только из хештегов слитно")
        void continuousHashtags_allReturned() {
            assertArrayEquals(new String[]{"#a", "#b", "#c"},
                    StringExtensionUtils.extractHashtags("#a#b#c"));
        }

        @Test
        @DisplayName("Хештег начинается с подчёркивания")
        void hashtagStartingWithUnderscore_recognized() {
            assertArrayEquals(new String[]{"#_abcde"},
                    StringExtensionUtils.extractHashtags("zzzzz #_abcde aaaaaa"));
        }

        @Test
        @DisplayName("Хештеги в разных регистрах считаются разными (#Tag ≠ #tag)")
        void mixedCaseHashtagsCaseSensitive() {
            assertArrayEquals(new String[]{"#Tag", "#tag", "#TAG"},
                    StringExtensionUtils.extractHashtags("#Tag и #tag и #TAG"));
        }

        @Test
        @DisplayName("Строка из одних спецсимволов без хештегов")
        void onlySpecialChars_returnsEmptyArray() {
            assertArrayEquals(new String[]{},
                    StringExtensionUtils.extractHashtags("!@$%^&*()"));
        }


        @Test
        @DisplayName("null строка")
        void nullText_throwsIllegalArgumentException() {
            IllegalArgumentException exception1 = assertThrows(IllegalArgumentException.class, () -> StringExtensionUtils.extractHashtags(null));
            assertEquals("Строка не может быть null", exception1.getMessage());
        }
    }
}
