package ru.itmo.is.lab1.service;

import org.junit.jupiter.api.Test;
import ru.itmo.is.lab1.dto.*;
import ru.itmo.is.lab1.dto.filedto.RouteFile;
import ru.itmo.is.lab1.exception.AppException;
import ru.itmo.is.lab1.fileparser.ImportParser;
import java.io.InputStream;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ImportDataTest {
    @Test
    void secondDuplicateEscapesTransactionAndSuccessIsNeverWritten() {
        ImportData batch = new ImportData();
        batch.parser = mock(ImportParser.class);
        batch.routes = mock(RouteService.class);
        batch.history = mock(ImportHistory.class);
        RouteForm row = new RouteForm();
        row.coordinates = new CoordinatesDto();
        row.from = new LocationDto();
        row.to = new LocationDto();
        RouteFile file = new RouteFile();
        file.routes = List.of(row, row);
        InputStream input = InputStream.nullInputStream();
        when(batch.parser.read(input, RouteFile.class)).thenReturn(file);
        when(batch.routes.create(row)).thenReturn(new RouteDto()).thenThrow(new AppException(409, "Дубликат"));
        AppException error = assertThrows(AppException.class, () -> batch.importRoutes(1, input));
        assertEquals(409, error.getStatus());
        assertTrue(error.getMessage().contains("2"));
        verifyNoInteractions(batch.history);
    }
}
