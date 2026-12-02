package semester1.practice11;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Task1WrapperAndAutoboxingMemory {
    public static void main(String[] args) {
        System.out.println("================ ДОСЛІДЖЕННЯ WRAPPER CLASSES ТА INTEGER CACHE ================");

        int[] testValues = {-128, 127, 128, 500};
        String[] rawPackets = {"  145 ", "-30", "ERR_404", "980", "", null, "2147483647", "-85"};

        System.out.println("[1. ЕКСПЕРИМЕНТ: INTEGER CACHE [-128..127] (== проти .equals())]:");
        inspectIntegerCache(testValues);
        System.out.println();

        System.out.println("[2. AUTOBOXING / UNBOXING ПІД КАПОТОМ ТА ЗАХИСТ ВІД NULL]:");
        demonstrateAutoboxingUnderTheHood();
        System.out.println();

        System.out.println("[3. ПАРСИНГ РЯДКІВ (Integer.parseInt) ТА ЕКСТРЕМУМИ (MAX_VALUE / MIN_VALUE)]:");
        System.out.println("  Початкові межі пошуку: min = " + Integer.MAX_VALUE + " (MAX_VALUE), max = "
                + Integer.MIN_VALUE + " (MIN_VALUE)");
        List<Integer> validData = parseTelemetryStream(rawPackets);
        printExtremesAndStats(validData);
        System.out.println("==============================================================================");
    }

    private static String padLeft(String text, int width) {
        String result = text;
        while (result.length() < width) {
            result = " " + result;
        }
        return result;
    }

    private static String padRight(String text, int width) {
        String result = text;
        while (result.length() < width) {
            result = result + " ";
        }
        return result;
    }

    public static void inspectIntegerCache(int[] testValues) {
        for (int i = 0; i < testValues.length; i++) {
            int val = testValues[i];
            Integer first = Integer.valueOf(val);
            Integer second = Integer.valueOf(val);
            boolean sameReference = (first == second);
            boolean sameValue = first.equals(second);
            String source = sameReference ? "IntegerCache" : "Новий об'єкт у Heap!";
            System.out.println("  Значення: " + padLeft("" + val, 5) + " | (a == b): " + padRight("" + sameReference, 5)
                    + " | a.equals(b): " + padRight("" + sameValue, 5) + " | Джерело: " + source);
        }
    }

    public static void demonstrateAutoboxingUnderTheHood() {
        Integer explicitInt = Integer.valueOf(42);
        int unboxedInt = explicitInt.intValue();

        System.out.println("  Явне пакування: Integer.valueOf(42) -> " + explicitInt
                + " | Розпакування: .intValue() -> " + unboxedInt);

        List<Integer> sensorData = Arrays.asList(45, null, -12, 88, null, 102);
        int sum = 0;
        String skippedIndexes = "";

        System.out.println("  Вхідний список із датчиків (з null): " + sensorData);

        for (int i = 0; i < sensorData.size(); i++) {
            Integer value = sensorData.get(i);

            if (value == null) {
                skippedIndexes += (skippedIndexes.isEmpty() ? "" : " та ") + i;
                continue;
            }

            sum += value.intValue();
        }

        System.out.println("  ⚠️ Пропущено null-елемент на індексі " + skippedIndexes
                + " (запобігання NullPointerException при intValue()!)");
        System.out.println("  Сума валідних розпакованих елементів: " + sum);
    }

    public static List<Integer> parseTelemetryStream(String[] rawPackets) {
        List<Integer> result = new ArrayList<>();
        for (int i = 0; i < rawPackets.length; i++) {
            String packet = rawPackets[i];
            if (packet == null || packet.trim().isEmpty()) {
                System.out.println("  ❌ Порожній або null-пакет відхилено");
                continue;
            }
            String cleaned = packet.trim();
            try {
                result.add(Integer.parseInt(cleaned));
            } catch (NumberFormatException e) {
                System.out.println("  ❌ Пакет '" + cleaned + "' відхилено (NumberFormatException)");
            }
        }
        return result;
    }

    public static void printExtremesAndStats(List<Integer> validData) {
        int min = Integer.MAX_VALUE;
        int max = Integer.MIN_VALUE;

        for (int i = 0; i < validData.size(); i++) {
            int value = validData.get(i);

            if (value < min) {
                min = value;
            }

            if (value > max) {
                max = value;
            }
        }

        System.out.println("  Успішно розпізнаний список Integer: " + validData);
        System.out.println("  Знайдений мінімум: " + min
                + " | Знайдений максимум: " + max);

        List<Integer> byObject = new ArrayList<>(validData);
        boolean removed = byObject.remove(Integer.valueOf(-30));

        System.out.println("  Після remove(Integer.valueOf(-30)) (за значенням, знайдено: "
                + removed + "): " + byObject);
    }
}