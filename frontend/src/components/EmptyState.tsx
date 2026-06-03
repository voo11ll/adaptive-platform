import type { ReactNode } from 'react'

type EmptyStateProps = {
  icon: ReactNode
  title: string
  text: string
  action?: string
  onAction?: () => void
}

export function EmptyState({ icon, title, text, action, onAction }: EmptyStateProps) {
  return (
    <div className="empty-state">
      {icon}
      <h2>{title}</h2>
      <p>{text}</p>
      {action && onAction && (
        <button className="primary-action" onClick={onAction}>
          {action}
        </button>
      )}
    </div>
  )
}
