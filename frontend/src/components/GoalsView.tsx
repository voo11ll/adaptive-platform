import { Eye, Save } from 'lucide-react'
import { levelLabels } from '../config'
import type { CareerGoal, Direction, ProfileRequest, RoutePreview } from '../types'
import type { Dispatch, SetStateAction } from 'react'

type GoalsViewProps = {
  goals: CareerGoal[]
  direction: Direction
  draft: ProfileRequest
  setDraft: Dispatch<SetStateAction<ProfileRequest>>
  preview: RoutePreview | null
  onPreview: () => void
  onSaveProfile: () => void
}

export function GoalsView({ goals, direction, draft, setDraft, preview, onPreview, onSaveProfile }: GoalsViewProps) {
  const visibleGoals = goals.filter((goal) => goal.direction === direction)

  return (
    <div className="stack">
      <div className="section-toolbar">
        <div>
          <span className="eyebrow">Каталог целей</span>
          <h2>Выберите профессиональную траекторию</h2>
        </div>
        <button className="secondary-action" onClick={onPreview}>
          <Eye size={17} />
          Предпросмотр
        </button>
      </div>

      <div className="goal-grid">
        {visibleGoals.map((goal) => {
          const active = draft.careerGoalId === goal.id
          return (
            <button
              key={goal.id}
              type="button"
              className={active ? 'goal-card active' : 'goal-card'}
              onClick={() =>
                setDraft((current) => ({
                  ...current,
                  careerGoalId: goal.id,
                  direction: goal.direction,
                  desiredTechnologies: goal.technologies,
                  currentLevel: goal.recommendedLevel,
                  professionalGoals: goal.description,
                }))
              }
            >
              <strong>{goal.title}</strong>
              <span>{levelLabels[goal.recommendedLevel]} · {goal.weeklyHoursHint} ч/нед</span>
              <p>{goal.description}</p>
              <div className="chip-row">
                {goal.technologies.slice(0, 7).map((technology) => (
                  <em key={technology}>{technology}</em>
                ))}
              </div>
            </button>
          )
        })}
      </div>

      <div className={draft.careerGoalId ? 'validation-card valid' : 'validation-card invalid'}>
        <strong>{draft.careerGoalId ? 'Цель выбрана' : 'Цель не выбрана'}</strong>
        <span>
          {draft.careerGoalId
            ? 'Сохраните профиль, чтобы цель учитывалась при генерации маршрута.'
            : 'Можно продолжить и без цели, но маршрут будет строиться только по технологиям и тексту цели.'}
        </span>
      </div>

      {preview && (
        <div className="preview-panel">
          <div>
            <span className="eyebrow">Предпросмотр маршрута</span>
            <h3>{preview.totalBlocks} блоков · {preview.estimatedHours} часов · {preview.estimatedWeeks} недель</h3>
          </div>
          <div className="preview-list">
            {preview.items.slice(0, 10).map((item) => (
              <span key={item.id}>{item.position}. {item.title} · {item.mode}</span>
            ))}
          </div>
          <div className="explain-list">
            {preview.explanations.map((text) => (
              <p key={text}>{text}</p>
            ))}
          </div>
        </div>
      )}

      <button className="primary-action" onClick={onSaveProfile} disabled={!draft.desiredTechnologies.length}>
        <Save size={18} />
        Сохранить цель в профиль
      </button>
    </div>
  )
}
