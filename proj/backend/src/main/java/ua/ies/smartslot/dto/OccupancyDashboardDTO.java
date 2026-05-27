package ua.ies.smartslot.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OccupancyDashboardDTO {
    private Long id;
    private String name;
    private String address;
    private SpotTypeStats standard;
    private SpotTypeStats electric;
    private SpotTypeStats reducedMobility;
    private SpotTypeStats moto;
    private SpotTypeStats booked;

    @Getter
    @Setter
    public static class SpotTypeStats {
        // esta classe encapsula o numero de lugares ocupados/lugares totais de cada tipo de lugar (Spot_Type)
        private long activeCount;
        private long occupied;
        private long inactiveCount;

        // Client-facing constructor: inactiveCount not relevant
        public SpotTypeStats(long activeCount, long occupied) {
            this.activeCount = activeCount;
            this.occupied = occupied;
            this.inactiveCount = 0;
        }

        // Manager-facing constructor: includes inactive spot count per type
        public SpotTypeStats(long activeCount, long occupied, long inactiveCount) {
            this.activeCount = activeCount;
            this.occupied = occupied;
            this.inactiveCount = inactiveCount;
        }

        // this method is serialized as the attribute 'available: true/false'
        // this way, the frontend doesn't need to calculate it to know whether to display 'Disponível' or 'Cheio'
        public boolean isAvailable() {
            return occupied < activeCount;
        }

        public long getAvailableCount() { return activeCount - occupied; }
    }
}
