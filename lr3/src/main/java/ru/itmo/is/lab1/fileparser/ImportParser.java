package ru.itmo.is.lab1.fileparser;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.json.bind.*;
import jakarta.validation.Validator;
import java.io.*;
import ru.itmo.is.lab1.exception.AppException;

@ApplicationScoped
public class ImportParser {
    @Inject Validator validator;
    public <T> T read(InputStream stream, Class<T> type) {
        T file;
        try (Jsonb json = JsonbBuilder.create()) {
            byte[] bytes = stream.readNBytes(4 * 1024 * 1024 + 1);
            if (bytes.length > 4 * 1024 * 1024) throw new AppException(413, "Файл больше 4 МиБ");
            file = json.fromJson(new ByteArrayInputStream(bytes), type);
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            throw new AppException(400, "Не удалось прочитать JSON. Проверьте структуру и типы полей");
        }
        if (file == null) throw new AppException(400, "Пустой файл");
        var errors = validator.validate(file);
        if (!errors.isEmpty()) {
            var error = errors.iterator().next();
            throw new AppException(400, error.getPropertyPath() + ": " + error.getMessage());
        }
        return file;
    }
}
