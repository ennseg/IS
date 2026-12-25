package ru.itmo.is.lab1.dto.filedto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import ru.itmo.is.lab1.dto.LocationDto;

public class LocationFile {
    @NotEmpty
    public List<@NotNull @Valid LocationDto> locations;
}
