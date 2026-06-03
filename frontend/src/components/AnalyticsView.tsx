import { RefreshCw } from 'lucide-react'
import type { Analytics, RouteDto } from '../types'
import { calculateCompletion } from '../utils'

type AnalyticsViewProps = {
  analytics: Analytics | null
  route: RouteDto | null
  onReload: () => void
}

export function AnalyticsView({ analytics, route, onReload }: AnalyticsViewProps) {
  return (
    <div className="stack">
      <div className="section-toolbar">
        <div>
          <span className="eyebrow">Прогресс</span>
          <h2>{analytics?.completionPercent ?? calculateCompletion(route)}% завершено</h2>
        </div>
        <button className="secondary-action" onClick={onReload}>
          <RefreshCw size={17} />
          Обновить
        </button>
      </div>

      <div className="analytics-grid">
        <div className="stat-box">
          <span>Средний балл</span>
          <strong>{analytics?.averageAssessmentScore ?? 0}</strong>
        </div>
        <div className="stat-box">
          <span>Активный блок</span>
          <strong>{analytics?.currentItem?.title ?? route?.currentItem?.title ?? 'Нет'}</strong>
        </div>
        <div className="stat-box">
          <span>Блоков в маршруте</span>
          <strong>{route?.items.length ?? 0}</strong>
        </div>
      </div>

      <div className="history-list">
        {(analytics?.routeHistory ?? []).map((event) => (
          <span key={event}>{event}</span>
        ))}
        {analytics?.routeHistory.length === 0 && <p className="muted">История изменений пока пустая.</p>}
      </div>
    </div>
  )
}
