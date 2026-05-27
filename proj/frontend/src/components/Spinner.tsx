type SpinnerProps = { size?: "sm" | "md" | "lg" };

const sizeClass = { sm: "w-4 h-4", md: "w-5 h-5", lg: "w-6 h-6" };

export default function Spinner({ size = "md" }: SpinnerProps) {
  return (
    <div
      role="status"
      aria-label="A carregar"
      className={`${sizeClass[size]} animate-spin rounded-full border-2 border-gray-200 border-t-primary shrink-0`}
    />
  );
}
