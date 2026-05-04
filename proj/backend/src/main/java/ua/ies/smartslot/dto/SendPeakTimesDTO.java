package ua.ies.smartslot.dto;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Map;

public class SendPeakTimesDTO {
    private Map<DayOfWeek, LocalTime> peakTimes;

    public SendPeakTimesDTO(Map<DayOfWeek, LocalTime> peakTimes) {
        this.peakTimes = peakTimes;
    }

    public Map<DayOfWeek, LocalTime> getPeakTimes() {
        return peakTimes;
    }
}
