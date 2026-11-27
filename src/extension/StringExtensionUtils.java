package extension;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Класс для обработки String.
 * Скрытие части email-адресов, транслитерация кириллицы в латиницу,
 * усечение строки до заданной длины и извлечение хештегов.
 */
public class StringExtensionUtils {
    private static final String DEFAULT_TRANSLITERATION_PLACEHOLDER = " ";
    private static final String DEFAULT_EMAIL_PLACEHOLDER = "*";
    private static final int DEFAULT_TRUNCATE_LENGTH = 16;
    private static final String TRUNCATE_PLACEHOLDER = "...";
    private static final Pattern HASHTAG_PATTERN = Pattern.compile("#[a-zA-Z0-9_]+");

    private static final Map<Character, String> CYRILLIC_SYMBOLS_MAP = Map.ofEntries(
            Map.entry('а', "a"),  Map.entry('А', "A"),
            Map.entry('б', "b"),  Map.entry('Б', "B"),
            Map.entry('в', "v"),  Map.entry('В', "V"),
            Map.entry('г', "g"),  Map.entry('Г', "G"),
            Map.entry('д', "d"),  Map.entry('Д', "D"),
            Map.entry('е', "e"),  Map.entry('Е', "E"),
            Map.entry('ё', "e"),  Map.entry('Ё', "E"),
            Map.entry('ж', "zh"), Map.entry('Ж', "Zh"),
            Map.entry('з', "z"),  Map.entry('З', "Z"),
            Map.entry('и', "i"),  Map.entry('И', "I"),
            Map.entry('й', "i"),  Map.entry('Й', "I"),
            Map.entry('к', "k"),  Map.entry('К', "K"),
            Map.entry('л', "l"),  Map.entry('Л', "L"),
            Map.entry('м', "m"),  Map.entry('М', "M"),
            Map.entry('н', "n"),  Map.entry('Н', "N"),
            Map.entry('о', "o"),  Map.entry('О', "O"),
            Map.entry('п', "p"),  Map.entry('П', "P"),
            Map.entry('р', "r"),  Map.entry('Р', "R"),
            Map.entry('с', "s"),  Map.entry('С', "S"),
            Map.entry('т', "t"),  Map.entry('Т', "T"),
            Map.entry('у', "u"),  Map.entry('У', "U"),
            Map.entry('ф', "f"),  Map.entry('Ф', "F"),
            Map.entry('х', "h"),  Map.entry('Х', "H"),
            Map.entry('ц', "c"),  Map.entry('Ц', "C"),
            Map.entry('ч', "ch"), Map.entry('Ч', "Ch"),
            Map.entry('ш', "sh"), Map.entry('Ш', "Sh"),
            Map.entry('щ', "sh'"), Map.entry('Щ', "Sh'"),
            Map.entry('ъ', ""),   Map.entry('Ъ', ""),
            Map.entry('ы', "i"),  Map.entry('Ы', "I"),
            Map.entry('ь', ""),   Map.entry('Ь', ""),
            Map.entry('э', "e"),  Map.entry('Э', "E"),
            Map.entry('ю', "yu"), Map.entry('Ю', "Yu"),
            Map.entry('я', "ya"), Map.entry('Я', "Ya")
    );

    private StringExtensionUtils() {
    }

    /**
     * Скрывает логин в email, оставляя домен без изменений.
     *
     * @param email исходный email
     * @param placeholder заполнитель
     * @return скрытый email
     * @throws IllegalArgumentException при email = null
     * @throws IllegalArgumentException при placeholder = null
     */
    public static String maskEmail(String email, String placeholder) {
        if (email == null) {
            throw new IllegalArgumentException("email не может быть null");
        }

        if (placeholder == null) {
            throw new IllegalArgumentException("placeholder не может быть null");
        }

        int atIndex = email.indexOf('@');

        if (email.lastIndexOf('@') != atIndex) {
            throw new IllegalArgumentException("в email не больше 1 '@'");
        }
        if (atIndex == email.length() - 1) {
            throw new IllegalArgumentException("в email должен быть домен после '@'");
        }

        if (atIndex <= 1) {
            return email;
        }

        if (atIndex == 2) {
            return email.charAt(0) + placeholder + email.substring(atIndex);
        }

        return email.charAt(0)
                + placeholder.repeat(atIndex - 2)
                + email.substring(atIndex - 1);
    }

    /**
     * Скрывает логин в email, оставляя домен без изменений.
     *
     * @param email исходный email
     * @return скрытый email
     * @throws IllegalArgumentException при email = null
     */
    public static String maskEmail(String email) {
        return maskEmail(email, DEFAULT_EMAIL_PLACEHOLDER);
    }

    /**
     * Транслитерирует кириллический текст в латиницу с заданным разделителем.
     *
     * @param text      исходный текст
     * @param separator разделитель, заменяющий пробелы
     * @return транслитерированная строка
     * @throws IllegalArgumentException при text = null
     * @throws IllegalArgumentException при separator = null
     */
    public static String transliteration(String text, String separator) {
        if (text == null) {
            throw new IllegalArgumentException("текст не может быть null");
        }

        if (separator == null) {
            throw new IllegalArgumentException("separator не может быть null");
        }

        StringBuilder result = new StringBuilder(text.length() * 2);

        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);

            if (ch == ' ') {
                result.append(separator);
            } else {
                String replacement = CYRILLIC_SYMBOLS_MAP.get(ch);
                if (replacement != null) {
                    result.append(replacement);
                } else {
                    result.append(ch);
                }
            }
        }

        return result.toString();
    }

    /**
     * Транслитерирует кириллический текст в латиницу.
     *
     * @param text      исходный текст
     * @return транслитерированная строка
     * @throws IllegalArgumentException при text = null
     */
    public static String transliteration(String text) {
        return transliteration(text, DEFAULT_TRANSLITERATION_PLACEHOLDER);
    }


    /**
     * Усекает строку до заданной длины и добавляет "...".
     * Удаляет пробелы с начала и конца.
     *
     * @param text исходный текст
     * @param maxLength максимальная длина до добавления "..."
     * @return усечённая строка с заполнителем, или исходная строка (без конечных пробелов), если усечение не потребовалось
     * @throws IllegalArgumentException если text равен null
     * @throws IllegalArgumentException если maxLength < 0
     */
    public static String truncate(String text, int maxLength) {
        if (text == null) {
            throw new IllegalArgumentException("Строка не может быть null");
        }

        if (maxLength < 0) {
            throw new IllegalArgumentException("Максимальная длина не может быть отрицательной");
        }

        String strippedText = text.stripTrailing();
        if (strippedText.length() <= maxLength) {
            return strippedText;
        }

        String truncated = strippedText.substring(0, maxLength).stripTrailing();
        return truncated + TRUNCATE_PLACEHOLDER;
    }

    /**
     * Усекает строку до 16 символов
     *
     * @param text исходный текст
     * @return усечённая строка с заполнителем, или исходная строка (без конечных пробелов), если усечение не потребовалось
     * @throws IllegalArgumentException если text равен null
     */
    public static String truncate(String text) {
        return truncate(text, DEFAULT_TRUNCATE_LENGTH);
    }

    /**
     * Находит и возвращает массив всех уникальных хештегов, встречающихся в строке.
     * @param text исходная строка
     * @return массив уникальных хештегов в порядке
     * @throws IllegalArgumentException если строка равна null
     */
    public static String[] extractHashtags(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Строка не может быть null");
        }

        LinkedHashSet<String> uniqueHashtags = new LinkedHashSet<>();
        Matcher matcher = HASHTAG_PATTERN.matcher(text);

        while (matcher.find()) {
            uniqueHashtags.add(matcher.group());
        }

        return uniqueHashtags.toArray(new String[0]);
    }
}
