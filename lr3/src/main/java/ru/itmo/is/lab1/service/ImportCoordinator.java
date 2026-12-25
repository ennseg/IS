package ru.itmo.is.lab1.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import ru.itmo.is.lab1.s3.FileStorage;
import ru.itmo.is.lab1.exception.AppException;
import ru.itmo.is.lab1.dto.ImportResult;
import software.amazon.awssdk.core.exception.SdkException;

import java.util.List;
import java.util.logging.Logger;
import java.util.logging.Level;
import ru.itmo.is.lab1.entity.ImportOperation;
import software.amazon.awssdk.services.s3.model.S3Exception;

@ApplicationScoped
public class ImportCoordinator {

    @Inject
    ImportData importData;

    @Inject
    ImportHistory history;

    @Inject
    FileStorage fileStorage;

    @Inject
    ImportFailureSettings failureSettings;

    private static final int MAX_FILE_SIZE = 4 * 1024 * 1024;
    private static final Logger logger = Logger.getLogger(ImportCoordinator.class.getName());

    public ImportResult execute(String login, String kind, InputStream file) {
        long operationId = history.save(login, kind);

        String key = getFileKey(kind, operationId);

        boolean uploadStarted = false;

        try {

            byte[] data = readFile(file);

            uploadStarted = true;

            fileStorage.upload(key, data);

            if (failureSettings.consumeFailure()) {

                throw new RuntimeException(
                        "Имитация ошибки после загрузки файла в S3"
                );
            }

            int addedObjects = importObjects(operationId, kind, data);

            return new ImportResult(operationId, addedObjects);

        } catch (RuntimeException e) {

            compensate(operationId, key, uploadStarted);

            if (e instanceof SdkException) {
                throw new AppException(
                        503,
                        "Файловое хранилище недоступно или вернуло ошибку"
                );
            }

            throw e;
        }
    }

    public void recover() {
        List<ImportOperation> operations = history.findUnfinished();

        for (ImportOperation operation : operations) {

            long operationId = operation.getId();

            String key = getFileKey(
                    operation.getKind(),
                    operationId
            );

            logger.info(
                    "Проверка операции импорта " + operationId
            );

            compensate(operationId, key, true);
        }
    }

    private byte[] readFile(InputStream file) {

        try {

            byte[] data = file.readNBytes(MAX_FILE_SIZE + 1);

            if (data.length > MAX_FILE_SIZE) {
                throw new AppException(413, "Файл больше 4 МиБ");
            }

            if (data.length == 0) {
                throw new AppException(400, "Пустой файл");
            }

            return data;

        } catch (IOException e) {
            throw new AppException(400, "Ошибка чтения файла");
        }
    }

    private int importObjects(long operationId, String kind, byte[] data) {
        ByteArrayInputStream input = new ByteArrayInputStream(data);

        switch (kind) {

            case "routes":
                return importData.importRoutes(operationId, input);

            case "locations":
                return importData.importLocations(operationId, input);

            case "coordinates":
                return importData.importCoordinates(operationId, input);

            default:
                throw new AppException(400, "Неизвестный тип импорта");
        }
    }

    private void compensate(long operationId, String key, boolean uploadStarted) {
        boolean canDelete;

        try {
            canDelete = history.failure(operationId);

        } catch (RuntimeException e) {
            logger.log(Level.SEVERE, "Не удалось определить состояние импорта " + operationId, e);

            return;
        }

        if (canDelete && uploadStarted) {
            try {
                fileStorage.delete(key);

            } catch (RuntimeException e) {
                logger.log(Level.SEVERE, "Не удалось удалить файл " + key, e);
            }
        }
    }

    public byte[] download(long operationId, String login) {

        ImportOperation operation = history.getForDownload(operationId, login);

        String key = getFileKey(operation.getKind(), operationId);

        try {

            return fileStorage.download(key);

        } catch (S3Exception e) {

            if (e.statusCode() == 404) {
                throw new AppException(
                        404,
                        "Исходный файл не найден"
                );
            }

            throw new AppException(
                    503,
                    "Ошибка файлового хранилища"
            );

        } catch (SdkException e) {

            throw new AppException(
                    503,
                    "Файловое хранилище недоступно"
            );
        }
    }

    public String getFileKey(String kind, long operationId) {
        return kind + "/" + operationId + ".json";
    }
}