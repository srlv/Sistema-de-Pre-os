export default function LoadingState({ label = "Carregando informações..." }: { label?: string }) {
  return (
    <div className="loading-state" role="status">
      <span className="loading-spinner" />
      <span>{label}</span>
    </div>
  );
}
