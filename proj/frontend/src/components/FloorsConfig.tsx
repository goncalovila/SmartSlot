import { useEffect, useState } from "react";
import FloorConfig from "./FloorConfig";
import { type ParkingFloor } from "./ParkingInfoForm";

type FloorsConfigProps = {
  numberOfFloors: number;
  subscriptionValue: number;
  onChange: (floors: ParkingFloor[]) => void;
};

function createEmptyFloor(): ParkingFloor {
  return {
    name: "",
    sections: [],
  };
}

export default function FloorsConfig({
  numberOfFloors,
  subscriptionValue,
  onChange,
}: FloorsConfigProps) {
  const [floors, setFloors] = useState<ParkingFloor[]>([]);

  useEffect(() => {
    setFloors((previousFloors) =>
      Array.from({ length: numberOfFloors }, (_, index) =>
        previousFloors[index] ?? createEmptyFloor()
      )
    );
  }, [numberOfFloors]);

  useEffect(() => {
    onChange(floors);
  }, [floors, onChange]);

  const updateFloor = (
    floorIndex: number,
    updatedFloor: ParkingFloor
  ) => {
    setFloors((currentFloors) =>
      currentFloors.map((floor, index) =>
        index === floorIndex ? updatedFloor : floor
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
        {floors.map((floor, index) => (
          <FloorConfig
            key={index}
            floor={floor}
            subscriptionValue={subscriptionValue}
            onChange={(updatedFloor) => updateFloor(index, updatedFloor)}
          />
        ))}
      </div>
    </section>
  );
}