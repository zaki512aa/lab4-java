package app;

import exceptions.InvalidFigureDataException;
import exceptions.InvalidFigureParameterException;
import geometry2d.Figure;
import geometry3d.Cylinder;
import storage.BinaryFigureStorage;
import storage.FigureStorage;
import storage.TextFigureStorage;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        Path inputPath;
        Path outputPath;

        if (args.length >= 2) {
            inputPath = Path.of(args[0]);
            outputPath = Path.of(args[1]);
        } else {
            System.out.print("Путь к входному текстовому файлу (например, data/figures.txt): ");
            inputPath = Path.of(scanner.nextLine().strip());
            System.out.print("Путь к выходному бинарному файлу (например, data/figures.bin): ");
            outputPath = Path.of(scanner.nextLine().strip());
        }

        FigureStorage textStorage = new TextFigureStorage();
        FigureStorage binaryStorage = new BinaryFigureStorage();

        List<Figure> figures = null;

        // Чтение текстового файла + демонстрация блока finally
        try {
            figures = textStorage.read(inputPath);
            System.out.println("Успешно прочитано фигур: " + figures.size());
        } catch (IOException e) {
            System.out.println("Ошибка ввода-вывода при чтении файла: " + e.getMessage());
            return;
        } catch (InvalidFigureDataException e) {
            System.out.println("Ошибка формата данных: " + e.getMessage());
            if (e.getCause() != null) {
                System.out.println("Причина: " + e.getCause().getMessage());
            }
            return;
        } finally {
            System.out.println("Этап чтения входного файла завершён.");
        }

        // Вывод фигур и расчётов через интерфейс Figure
        for (Figure f : figures) {
            System.out.printf("%s | площадь = %.2f | периметр = %.2f%n",
                    f, f.area(), f.perimeter());
        }

        // Создание цилиндра со случайным основанием
        if (figures.isEmpty()) {
            System.out.println("Список фигур пуст, создание цилиндра пропущено.");
        } else {
            Random random = new Random();
            Figure randomBase = figures.get(random.nextInt(figures.size()));

            System.out.print("Введите высоту цилиндра: ");
            try {
                double height = Double.parseDouble(scanner.nextLine().strip());
                Cylinder cylinder = new Cylinder(randomBase, height);
                System.out.printf("Создан цилиндр: %s | объём = %.2f%n",
                        cylinder, cylinder.volume());
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: высота должна быть числом.");
            } catch (InvalidFigureParameterException e) {
                System.out.println("Ошибка создания цилиндра: " + e.getMessage());
            }
        }

        // Сохранение списка в бинарный файл
        try {
            binaryStorage.write(outputPath, figures);
            System.out.println("Список фигур успешно сохранён в бинарный файл: " + outputPath);
        } catch (IOException e) {
            System.out.println("Ошибка записи бинарного файла: " + e.getMessage());
        }
    }
}