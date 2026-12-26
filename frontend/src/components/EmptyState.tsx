import type { ReactNode } from "react";

export default function EmptyState({
  title,
  description,
  children,
}: {
  title: string;
  description: string;
  children?: ReactNode;
}) {
  return (
    <div className="empty-state">
      <div className="empty-icon">{children}</div>
      <strong>{title}</strong>
      <p>{description}</p>
    </div>
  );
}
