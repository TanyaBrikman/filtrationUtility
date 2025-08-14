package org.example;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class FiltrationUtility {
    private static String integersPath;
    private static String floatsPath;
    private static String stringsPath;

    private static Long minInteger = null;
    private static Long maxInteger = null;
    private static Long sumIntegers = 0L;
    private static Long countIntegers = 0L;
    private static Float avgInteger = 0F;

    private static Float minFloat = null;
    private static Float maxFloat = null;
    private static Float sumFloats = 0F;
    private static Long countFloats = 0L;
    private static Float avgFloat = 0F;

    private static Long minStringLength = null;
    private static Long maxStringLength = null;
    private static Long countStrings = 0L;

    private static final List<String> files = new ArrayList<>();

    private static boolean append = false;

    private static Long tryParseInteger(String input) {
        try {
            return Long.parseLong(input);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static Float tryParseFloat(String input) {
        try {
            return Float.parseFloat(input);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static void getValues() throws IOException {

        try (BufferedReader bufferedReader1 = new BufferedReader(new FileReader(integersPath));
             BufferedReader bufferedReader2 = new BufferedReader(new FileReader(floatsPath));
             BufferedReader bufferedReader3 = new BufferedReader(new FileReader(stringsPath))) {

            String line;

            while ((line = bufferedReader1.readLine()) != null) {
                var longValue = tryParseInteger(line);
                if (longValue != null) {
                    minInteger = Math.min(longValue, minInteger != null ? minInteger : longValue);
                    maxInteger = Math.max(longValue, maxInteger != null ? maxInteger : longValue);
                    sumIntegers += longValue;
                    countIntegers += longValue;
                }
            }

            while ((line = bufferedReader2.readLine()) != null) {
                var floatValue = tryParseFloat(line);
                if (floatValue != null) {
                    minFloat = Math.min(floatValue, minFloat != null ? minFloat : floatValue);
                    maxFloat = Math.max(floatValue, maxFloat != null ? maxFloat : floatValue);
                    sumFloats += floatValue;
                    countFloats++;
                }
            }

            while ((line = bufferedReader3.readLine()) != null) {
                int length = line.length();
                minStringLength = Math.min(length, minStringLength != null ? minStringLength : length);
                maxStringLength = Math.max(length, maxStringLength != null ? maxStringLength : length);
                countStrings++;
            }
        }

        avgInteger = (float) (sumIntegers / countIntegers);
        avgFloat = sumFloats / countFloats;

    }

    public static void filterFiles(List<String> filename) throws IOException {
        try (BufferedWriter integersWriter = new BufferedWriter(new FileWriter(integersPath, append));
             BufferedWriter floatsWriter = new BufferedWriter(new FileWriter(floatsPath, append));
             BufferedWriter stringsWriter = new BufferedWriter(new FileWriter(stringsPath, append))) {

            for (String file : filename) {
                try (BufferedReader bufferedReader = new BufferedReader(new FileReader(file))) {
                    if (Files.exists(Path.of(file))) {
                        String line;
                        while ((line = bufferedReader.readLine()) != null) {
                            var longValue = tryParseInteger(line);
                            var floatValue = tryParseFloat(line);

                            if (longValue != null) {
                                integersWriter.write(line + "\n");
                            } else if (floatValue != null) {
                                floatsWriter.write(line + "\n");
                            } else {
                                if (!line.isBlank()) {
                                    stringsWriter.write(line + "\n");
                                }
                            }
                        }
                    } else {
                        throw new IOException(file + " not found");
                    }
                }
            }
        }
    }

    private static String getIntegerValues() {
        return "Целые числа: " + "\n"
                + "Минимальное значение: " + minInteger + "\n"
                + "Максимальное значение: " + maxInteger + "\n"
                + "Сумма всех значений: " + sumIntegers + "\n"
                + "Среднее арифметическое значение: " + avgInteger;
    }

    private static String getFloatValues() {
        return "Вещественные числа: " + "\n"
                + "Минимальное значение: " + minFloat + "\n"
                + "Максимальное значение: " + maxFloat + "\n"
                + "Сумма всех значений: " + sumFloats + "\n"
                + "Среднее арифметическое значение: " + avgFloat;
    }

    private static String getStringValues() {
        return "Строки: " + "\n"
                + "Количество строк: " + countStrings + "\n"
                + "Размер короткой строки: " + minStringLength + "\n"
                + "Размер длинной строки: " + maxStringLength;
    }

    private static Long getShortStatistics() {
        return countIntegers + countFloats + countStrings;
    }

    private static String getFullStatistics() throws IOException {

        getValues();

        return getIntegerValues() + "\n" + getFloatValues() + getStringValues();
    }

    public static void main(String[] args) throws IOException {

        String outputPath = null;
        String outputPrefix;

        List<String> arguments = new ArrayList<>(Arrays.asList(args));

        for (int i = 0; i < arguments.size(); i++) {

            String argument = arguments.get(i);

            if (argument.equals("-o")) {
                if (i + 1 < args.length) {
                    outputPath = args[i + 1];
                    Path path = Paths.get(outputPath);
                    if (!Files.exists(path) && !Files.isDirectory(path)) {
                        throw new IOException("Error: path " + path + " is not a directory");
                    }
                } else {
                    throw new IOException("Error: argument is empty");
                }
            } else if (argument.equals("-p")) {
                if (i + 1 < args.length) {
                    outputPrefix = args[i + 1];

                    if (outputPath != null) {
                        integersPath = outputPath + outputPrefix + "integers.txt";
                        floatsPath = outputPath + outputPrefix + "floats.txt";
                        stringsPath = outputPath + outputPrefix + "strings.txt";
                    } else {
                        integersPath = outputPrefix + "integers.txt";
                        floatsPath = outputPrefix + "floats.txt";
                        stringsPath = outputPrefix + "strings.txt";
                    }
                } else {
                    throw new IOException("Ошибка: Отсутствует аргумент префикса");
                }
            } else if (argument.equals("-a")) {
                append = true;
            } else if (argument.endsWith(".txt")) {
                files.add(argument);
            }
        }

        filterFiles(files);

        for (String argument : arguments) {
            if (argument.equals("-s")) {
                System.out.println("Краткая статистика типов данных: " + "\n"
                        + "Общее количество элементов исходных данных: " + getShortStatistics());
            }
            if (argument.equals("-f")) {
                System.out.println("Полная статистика типов данных: " + "\n" + getFullStatistics());
            }
        }
    }
}