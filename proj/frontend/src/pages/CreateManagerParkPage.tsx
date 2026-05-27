import { useState } from "react";
import { useOutletContext } from "react-router-dom";
import { useNavigate } from "react-router-dom";

import CreateManagerParkForm from "../components/CreateManagerParkForm";
import { acceptInvite } from "../services/invitationService";
import type {
  AcceptInviteDTO,
  CreateParkingSpotDTO,
} from "../services/invitationService";
import { type SpotType } from "../services/analyticsService.ts";
import { type ParkingSection } from "../components/SectionConfig.tsx";
import { type ParkingData } from "../components/ParkingInfoForm.tsx";
import { loginUser } from "../services/authService.ts";

type CreateManagerParkingFormData = {
  manager: {
    name: string;
    email: string;
    password: string;
  };
  parking: ParkingData;
};

type InviteTokenContext = {
  token: string | null;
};

function isSpotBookable(
  spotNumber: number,
  section: ParkingSection
): boolean {
  return section.reservableRanges.some(
    (range) => spotNumber >= range.start && spotNumber <= range.end
  );
}

function getSpotType(
  spotNumber: number,
  section: ParkingSection
): SpotType {
  const range = section.spotRanges.find(
    (range) => spotNumber >= range.start && spotNumber <= range.end
  );

  return range?.type ?? "STANDARD";
}

function buildSpots(section: ParkingSection): CreateParkingSpotDTO[] {
  const spots: CreateParkingSpotDTO[] = [];

  for (let spotNumber = section.startSpot; spotNumber <= section.endSpot; spotNumber++) {
    spots.push({
      name: `${section.name}-${String(spotNumber).padStart(2, "0")}`,
      type: getSpotType(spotNumber, section),
      bookable: isSpotBookable(spotNumber, section),
    });
  }

  return spots;
}

export default function CreateManagerParkingPage() {
  const navigate = useNavigate();
  const { token } = useOutletContext<InviteTokenContext>();
  const [submitError, setSubmitError] = useState<string | null>(null);

  const handleSubmit = async (data: CreateManagerParkingFormData) => {
    if (!token) return;

    setSubmitError(null);

    const acceptInviteData: AcceptInviteDTO = {
      manager: {
        name: data.manager.name,
        email: data.manager.email,
        password: data.manager.password,
      },

      park: {
        name: data.parking.name,
        address: data.parking.address,
        openTime: data.parking.openTime,
        closureTime: data.parking.closureTime,
        subscriptionValue: data.parking.subscriptionValue,
        visibility: data.parking.visibility,

        floors: data.parking.floors.map((floor) => ({
          name: `Piso ${floor.name}`,

          sections: floor.sections.map((section) => ({
            name: section.name,
            spots: buildSpots(section),
          })),
        })),
      },
    };

    try {
      await acceptInvite(token, acceptInviteData);

      await loginUser({
        email: data.manager.email,
        password: data.manager.password,
      });

      navigate("/manager");
    } catch (error) {
      setSubmitError(
        error instanceof Error
          ? error.message
          : "Ocorreu um erro."
      );
    }
  };

  return (
    <main className="min-h-screen bg-[#f5f5f5] px-6 py-10">
      <div className="mx-auto flex w-full max-w-7xl justify-center">
        <CreateManagerParkForm onSubmit={handleSubmit} error={submitError} />
      </div>
    </main>
  );
}