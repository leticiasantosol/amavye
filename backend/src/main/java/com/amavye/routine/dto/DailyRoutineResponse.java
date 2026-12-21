package com.amavye.routine.dto;

import java.time.LocalDate;
import java.util.List;

public class DailyRoutineResponse {

    private LocalDate date;
    private List<RoutineItemResponse> items;

    public DailyRoutineResponse(
            LocalDate date,
            List<RoutineItemResponse> items
    ) {
        this.date = date;
        this.items = items;
    }

    public LocalDate getDate() {
        return date;
    }

    public List<RoutineItemResponse> getItems() {
        return items;
    }
}

