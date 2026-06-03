import { Save } from 'lucide-react'
import type { Dispatch, FormEvent, SetStateAction } from 'react'
import { directions, levelLabels, preferenceLabels, routeTemplates } from '../config'
import type { Direction, LearningPreference, ProfileRequest, SkillLevel } from '../types'

type ProfileViewProps = {
  draft: ProfileRequest
  setDraft: Dispatch<SetStateAction<ProfileRequest>>
  onSave: (event?: FormEvent<HTMLFormElement>) => void
  onDirectionChange: (direction: Direction) => void
}

export function ProfileView({ draft, setDraft, onSave, onDirectionChange }: ProfileViewProps) {
  const technologiesValid = draft.desiredTechnologies.length > 0 && draft.desiredTechnologies.length <= 12
  const goalValid = draft.professionalGoals.trim().length >= 10 && draft.professionalGoals.trim().length <= 3000
  const formValid = technologiesValid && goalValid

  return (
    <form className="form-grid" onSubmit={onSave}>
      <section className="template-panel wide" aria-label="Готовые траектории">
        <div>
          <span className="eyebrow">Готовые траектории</span>
          <h2>Выберите основу маршрута</h2>
        </div>
        <div className="template-grid">
          {routeTemplates.map((template) => (
            <button
              key={template.label}
              type="button"
              className={draft.direction === template.draft.direction && draft.desiredTechnologies.join() === template.draft.desiredTechnologies.join() ? 'template-card active' : 'template-card'}
              onClick={() => {
                setDraft(template.draft)
                onDirectionChange(template.draft.direction)
              }}
            >
              <strong>{template.label}</strong>
              <span>{template.hint}</span>
            </button>
          ))}
        </div>
      </section>

      <label>
        Направление
        <select
          value={draft.direction}
          onChange={(event) => {
            const nextDirection = event.target.value as Direction
            setDraft((current) => ({ ...current, direction: nextDirection }))
            onDirectionChange(nextDirection)
          }}
        >
          {directions.map((item) => (
            <option key={item.value} value={item.value}>
              {item.label}
            </option>
          ))}
        </select>
      </label>

      <label>
        Технологии
        <input
          required
          aria-invalid={!technologiesValid}
          value={draft.desiredTechnologies.join(', ')}
          onChange={(event) =>
            setDraft((current) => ({
              ...current,
              desiredTechnologies: event.target.value
                .split(',')
                .map((item) => item.trim())
                .filter(Boolean),
            }))
          }
        />
        <span className={technologiesValid ? 'field-hint valid' : 'field-hint invalid'}>
          {technologiesValid ? `Выбрано технологий: ${draft.desiredTechnologies.length}` : 'Укажите от 1 до 12 технологий через запятую'}
        </span>
      </label>

      <label>
        Уровень
        <select
          value={draft.currentLevel}
          onChange={(event) => setDraft((current) => ({ ...current, currentLevel: event.target.value as SkillLevel }))}
        >
          {Object.entries(levelLabels).map(([value, label]) => (
            <option key={value} value={value}>
              {label}
            </option>
          ))}
        </select>
      </label>

      <label>
        Формат
        <select
          value={draft.preferredFormat}
          onChange={(event) =>
            setDraft((current) => ({ ...current, preferredFormat: event.target.value as LearningPreference }))
          }
        >
          {Object.entries(preferenceLabels).map(([value, label]) => (
            <option key={value} value={value}>
              {label}
            </option>
          ))}
        </select>
      </label>

      <label className="wide">
        Профессиональная цель
        <textarea
          required
          minLength={10}
          maxLength={3000}
          aria-invalid={!goalValid}
          value={draft.professionalGoals}
          onChange={(event) => setDraft((current) => ({ ...current, professionalGoals: event.target.value }))}
        />
        <span className={goalValid ? 'field-hint valid' : 'field-hint invalid'}>
          {goalValid ? `Цель описана: ${draft.professionalGoals.trim().length} символов` : 'Опишите цель минимум в 10 символов'}
        </span>
      </label>

      <div className={formValid ? 'validation-card valid wide' : 'validation-card invalid wide'}>
        <strong>{formValid ? 'Профиль готов к сохранению' : 'Проверьте обязательные поля'}</strong>
        <span>
          {formValid
            ? 'После сохранения можно проходить диагностику и формировать маршрут.'
            : 'Маршрут строится по направлению, технологиям, уровню, цели и формату обучения.'}
        </span>
      </div>

      <button className="primary-action" type="submit" disabled={!formValid}>
        <Save size={18} />
        Сохранить профиль
      </button>
    </form>
  )
}
