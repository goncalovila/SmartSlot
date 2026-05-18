export type SpotType = "STANDARD" | "ELECTRIC" | "REDUCED_MOBILITY" | "MOTO";

export type Visibility = "PUBLIC" | "PRIVATE";

export type SubscriptionSpotDTO = {
  id: number;
  name: string;
  type: SpotType;
};

export type SubscriptionResponseDTO = {
  id: number;
  startDate: string;
  spot: SubscriptionSpotDTO;
  parkName?: string;
};

export type SectionFullInfoDTO = {
  id: number;
  name: string;
  numSpots: number;
  spotsPerTypeAndBookable: Record<string, number>;
};

export type FloorFullInfoDTO = {
  id: number;
  name: string;
  numSpots: number;
  sections: SectionFullInfoDTO[];
};

export type ParkFullInfoDTO = {
  id: number;
  name: string;
  address: string;
  openTime: string;
  closureTime: string;
  subscriptionValue: number | null;
  visibility: Visibility;
  floors: FloorFullInfoDTO[];
};

export type UpdateParkSubscriptionPriceDTO = {
  name: string;
  address: string;
  openTime: string;
  closureTime: string;
  subscriptionValue: number;
};
