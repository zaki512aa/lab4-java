package storage;

import exceptions.InvalidFigureDataException;
import exceptions.InvalidFigureParameterException;
import geometry2d.Circle;
import geometry2d.Figure;
import geometry2d.Rectangle;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class TextFigureStorage implements FigureStorage {

    @Override
    public List<Figure> read(Path path) throws IOException, InvalidFigureDataException {
        List<Figure> figures = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String trimmed = line.strip();
                if (trimmed.isEmpty()) {
                    continue;
                }

                figures.add(parseLine(trimmed, lineNumber));
            }
        }

        return figures;
    }

    private Figure parseLine(String line, int lineNumber) throws InvalidFigureDataException {
        String[] parts = line.split(";");
        String type = parts[0].strip().toUpperCase();

        try {
            switch (type) {
                case "CIRCLE":
                    if (parts.length != 2) {
                        throw new InvalidFigureDataException(
                                "Строка " + lineNumber + ": для CIRCLE нужен 1 параметр (радиус)"
                        );
                    }
                    double radius = Double.parseDouble(parts[1].strip());
                    return new Circle(radius);

                case "RECTANGLE":
                    if (parts.length != 3) {
                        throw new InvalidFigureDataException(
                                "Строка " + lineNumber + ": для RECTANGLE нужно 2 параметра (ширина и высота)"
                        );
                    }
                    double width = Double.parseDouble(parts[1].strip());
                    double height = Double.parseDouble(parts[2].strip());
                    return new Rectangle(width, height);

                default:
                    throw new InvalidFigureDataException(
                            "Строка " + lineNumber + ": неизвестный тип фигуры '" + parts[0].strip() + "'"
                    );
            }
        } catch (NumberFormatException e) {
            throw new InvalidFigureDataException(
                    "Строка " + lineNumber + ": не удалось прочитать число", e
            );
        } catch (InvalidFigureParameterException e) {
            throw new InvalidFigureDataException(
                    "Строка " + lineNumber + ": некорректные параметры фигуры (" + e.getMessage() + ")", e
            );
        }
    }

    @Override
    public void write(Path path, List<Figure> figures) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            for (Figure figure : figures) {
                if (figure instanceof Circle circle) {
                    writer.write("CIRCLE;" + circle.getRadius());
                    writer.newLine();
                } else if (figure instanceof Rectangle rect) {
                    writer.write("RECTANGLE;" + rect.getWidth() + ";" + rect.getHeight());
                    writer.newLine();
                } else {
                    throw new IllegalArgumentException("Неподдерживаемый тип фигуры: " + figure);
                }
            }
        }
    }
}