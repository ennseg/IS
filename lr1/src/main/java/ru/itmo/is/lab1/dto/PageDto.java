package ru.itmo.is.lab1.dto;

import java.util.List;

public class PageDto {
    public List<RouteDto> items;
    public long total;

    public PageDto(List<RouteDto> items, long total) {
        this.items = items;
        this.total = total;
    }
}
