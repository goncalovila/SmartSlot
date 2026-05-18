export type AlertDTO = {
  id: number;
  alertTime: string;
  abusiveLicensePlate: string;
  resolved: boolean;
  spotId: number;
  spotName?: string;
  sectionName?: string;
  floorName?: string;
};
