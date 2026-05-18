type SummaryCardProps = {
  title: string;
  value: string;
};

export function ManagerSummaryCard({ title, value }: SummaryCardProps) {
  return (
    <div className="card">
      <p className="text-sm font-semibold text-gray-400 uppercase">{title}</p>
      <p className="mt-3 text-4xl font-semibold text-primary">{value}</p>
    </div>
  );
}
