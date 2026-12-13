package storage;

import exceptions.InvalidFigureDataException;
import geometry2d.Figure;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.StreamCorruptedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class BinaryFigureStorage implements FigureStorage {

    @Override
    public List<Figure> read(Path path) throws IOException, InvalidFigureDataException {
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(path))) {
            Object obj = in.readObject();

            if (!(obj instanceof List<?> rawList)) {
                throw new InvalidFigureDataException("В файле лежит не список, а " +
                        (obj == null ? "null" : obj.getClass().getName()));
            }

            List<Figure> result = new ArrayList<>();
            for (Object item : rawList) {
                if (!(item instanceof Figure figure)) {
                    throw new InvalidFigureDataException("В списке найден объект, не являющийся фигурой: " +
                            (item == null ? "null" : item.getClass().getName()));
                }
                result.add(figure);
            }
            return result;

        } catch (ClassNotFoundException e) {
            throw new InvalidFigureDataException("Не найден класс при десериализации", e);
        } catch (StreamCorruptedException | EOFException e) {
            throw new InvalidFigureDataException("Бинарный файл повреждён или имеет неверный формат", e);
        }
    }

    @Override
    public void write(Path path, List<Figure> figures) throws IOException {
        // Копируем в ArrayList, чтобы точно сериализовался любой переданный List
        ArrayList<Figure> serializableList = new ArrayList<>(figures);

        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(path))) {
            out.writeObject(serializableList);
        }
    }
}