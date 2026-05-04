package ua.ies.smartslot.dto;

import java.util.List;

public class SendMaxOccupancyRecordsDTO {
    private final List<MaxOccupancyRecordDTO> records;

    public SendMaxOccupancyRecordsDTO(List<MaxOccupancyRecordDTO> records) {
        this.records = records;
    }

    public List<MaxOccupancyRecordDTO> getRecords() {
        return records;
    } 
}
