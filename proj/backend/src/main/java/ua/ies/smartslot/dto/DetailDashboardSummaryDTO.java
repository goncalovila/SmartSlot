package ua.ies.smartslot.dto;

import java.time.Duration;

public record DetailDashboardSummaryDTO(long totalVisits, long avgOccupancyTax, Duration avgStayDuration) {

}
