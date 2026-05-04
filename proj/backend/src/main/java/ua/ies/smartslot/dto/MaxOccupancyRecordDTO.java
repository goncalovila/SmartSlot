package ua.ies.smartslot.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public class MaxOccupancyRecordDTO {
    private LocalDate date;
    
    private LocalTime hour;

    public MaxOccupancyRecordDTO(LocalDate date, LocalTime hour) {
        this.date = date;
        this.hour = hour;
    }

    public LocalDate getDate() {
        return date;
    }

    public LocalTime getHour() {
        return hour;
    }
}
