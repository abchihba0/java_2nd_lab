package fenwick;

import java.io.*;

public class FileStorage {

    public static void saveToFile(File file, int[] arr) throws IOException { //сохранить дерево в файл (числа разделены пробелом)
        if (file == null) {
            throw new IllegalArgumentException("Файл пустой!");
        }
        if (arr == null) {
            throw new IllegalArgumentException("Массив пуст!");
        }
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            for (int i = 0; i < arr.length; ++i) {
                bw.write(Integer.toString(arr[i]));
                if (i < arr.length - 1) {
                    bw.write(' ');
                }
            }
        }
    }

    public static int[] loadFromFile(File file) throws IOException { //загрузить дерево из файла
        if (file == null) {
            throw new IllegalArgumentException("Файл пустой!");
        }
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append(' ');
            }
        }
        String all = sb.toString().trim();
        if (all.isEmpty()) {
            throw new IllegalArgumentException("Файл пустой или не содержит числа.");
        }
        String[] numbers = all.split("\\s+"); //разбиваем строку по одному или нескольким пробелам
        int[] result = new int[numbers.length];
        int count = 0;
        for (int i = 0; i < numbers.length; i++) {
            if (numbers[i].isEmpty()) {
                continue;
            }
            try {
                result[count++] = Integer.parseInt(numbers[i]);
            }
            catch (NumberFormatException ex) {
                throw new IllegalArgumentException("Неправильный формат числа в файле: " + numbers[i]);
            }
        }
        if (count == result.length) { return result; }
        int[] trimmed = new int[count];
        for (int i = 0; i < count; i++) {
            trimmed[i] = result[i];
        }
        return trimmed;
    }
}
