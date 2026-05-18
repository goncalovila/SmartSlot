import { useEffect, useState } from "react";
import FloorConfig from "./FloorConfig";
import { type ParkingFloor } from "./ParkingInfoForm";

type FloorsConfigProps = {
  numberOfFloors: number;
  subscriptionValue: number;
  onChange: (floors: ParkingFloor[]) => void;
};

export default function FloorsConfig({
  numberOfFloors,
  subscriptionValue,
  onChange,
}: FloorsConfigProps) {
  const [floors, setFloors] = useState<ParkingFloor[]>([]);

  useEffect(() => {
    setFloors((previousFloors) =>
      Array.from({ length: numberOfFloors }, (_, index) => {
        const floorNumber = index + 1;

        const existingFloor = previousFloors.find(
          (floor) => floor.floorNumber === floorNumber
        );

        return (
          existingFloor ?? {
            floorNumber,
            sections: [],
          }
        );
      })
    );
  }, [numberOfFloors]);

  useEffect(() => {
    onChange(floors);
  }, [floors, onChange]);

  const updateFloor = (updatedFloor: ParkingFloor) => {
    setFloors((currentFloors) =>
      currentFloors.map((floor) =>
        floor.floorNumber === updatedFloor.floorNumber
          ? updatedFloor
          : floor
      )
    );
  };

  if (numberOfFloors <= 0) {
    return null;
  }

  return (
    <section className="w-full rounded-2xl bg-gray-50 p-8">
      <h2 className="mb-8 text-2xl font-semibold text-emerald-700">
        Configurar Secções por Piso
      </h2>

      <div className="space-y-6">
        {floors.map((floor) => (
          <FloorConfig
            key={floor.floorNumber}
            floor={floor}
            subscriptionValue={subscriptionValue}
            onChange={updateFloor}
          />
        ))}
      </div>
    </section>
  );
}