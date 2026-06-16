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
          <strong>{Math.round(analytics?.averageAssessmentScore ?? 0)}%</strong>
        </div>
        <div className="stat-box">
          <span>Активный блок</span>
          <strong>{analytics?.currentItem?.title ?? route?.currentItem?.title ?? 'Нет'}</strong>
        </div>
        <div className="stat-box">
          <span>Пройдено блоков</span>
          <strong>{analytics ? `${analytics.completedBlocks}/${analytics.totalBlocks}` : `0/${route?.items.length ?? 0}`}</strong>
        </div>
        <div className="stat-box">
          <span>Осталось недель</span>
          <strong>{analytics?.estimatedWeeksLeft ?? 0}</strong>
        </div>
      </div>

      <div className="analytics-grid">
        <div className="stat-box">
          <span>Сильные темы</span>
          {(analytics?.strongTopics ?? []).slice(0, 5).map((topic) => (
            <em className="mini-line" key={topic}>{topic}</em>
          ))}
          {analytics?.strongTopics.length === 0 && <p className="muted">Появятся после проверочных работ 80+.</p>}
        </div>
        <div className="stat-box">
          <span>Зоны повторения</span>
          {(analytics?.weakTopics ?? []).slice(0, 5).map((topic) => (
            <em className="mini-line warning" key={topic}>{topic}</em>
          ))}
          {analytics?.weakTopics.length === 0 && <p className="muted">Пока нет тем с баллом ниже 80.</p>}
        </div>
      </div>

      <div className="validation-card valid">
        <strong>Следующие действия</strong>
        {(analytics?.nextActions ?? []).map((action) => (
          <span key={action}>{action}</span>
        ))}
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
