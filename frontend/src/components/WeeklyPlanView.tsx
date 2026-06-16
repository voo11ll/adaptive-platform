import { CalendarDays, RefreshCw } from 'lucide-react'
import { modeLabels, statusLabels } from '../config'
import type { WeeklyPlan } from '../types'
import { EmptyState } from './EmptyState'

type WeeklyPlanViewProps = {
  plan: WeeklyPlan | null
  weeklyHours: number
  setWeeklyHours: (hours: number) => void
  onReload: () => void
}

export function WeeklyPlanView({ plan, weeklyHours, setWeeklyHours, onReload }: WeeklyPlanViewProps) {
  if (!plan) {
    return (
      <EmptyState
        icon={<CalendarDays size={28} />}
        title="План ещё не рассчитан"
        text="Сформируйте маршрут и загрузите недельный план."
        action="Рассчитать план"
        onAction={onReload}
      />
    )
  }

  return (
    <div className="stack">
      <div className="section-toolbar">
        <div>
          <span className="eyebrow">Непрерывность обучения</span>
          <h2>{plan.estimatedWeeks} недель по {plan.weeklyHours} ч/нед</h2>
        </div>
        <div className="inline-control">
          <input
            aria-label="Часов в неделю"
            type="number"
            min={2}
            max={30}
            value={weeklyHours}
            onChange={(event) => setWeeklyHours(Number(event.target.value))}
          />
          <button className="secondary-action" onClick={onReload}>
            <RefreshCw size={17} />
            Пересчитать
          </button>
        </div>
      </div>

      <div className="week-grid">
        {plan.weeks.map((week) => (
          <article className="week-card" key={week.weekNumber}>
            <div className="metric-row">
              <strong>Неделя {week.weekNumber}</strong>
              <span>{week.plannedHours} ч</span>
            </div>
            <div className="preview-list">
              {week.items.map((item) => (
                <span key={item.id}>
                  {item.title} · {modeLabels[item.mode]} · {statusLabels[item.status]}
                </span>
              ))}
            </div>
          </article>
        ))}
      </div>
    </div>
  )
}
