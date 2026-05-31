package ru.university.textbot.processor;

import java.util.*;

public class TextProcessor {

    public static String findDuplicateChars(String input) {
        if (input == null || input.isEmpty()) {
            return "Строка пуста. Нет символов для анализа.";
        }

        Map<Character, Integer> charCount = new LinkedHashMap<>();

        for (char c : input.toCharArray()) {
            charCount.put(c, charCount.getOrDefault(c, 0) + 1);
        }

        List<Character> duplicates = new ArrayList<>();
        for (Map.Entry<Character, Integer> entry : charCount.entrySet()) {
            if (entry.getValue() > 1) {
                duplicates.add(entry.getKey());
            }
        }

        if (duplicates.isEmpty()) {
            return "Повторяющихся символов не найдено";
        }

        StringBuilder result = new StringBuilder();
        for (int i = 0; i < duplicates.size(); i++) {
            result.append(duplicates.get(i));
            if (i < duplicates.size() - 1) {
                result.append(", ");
            }
        }

        return result.toString();
    }
}