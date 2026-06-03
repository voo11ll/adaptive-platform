import { ArrowDown, ArrowUp, Plus, Trash2 } from 'lucide-react'
import type { RouteDto, Topic } from '../types'

type ConstructorViewProps = {
  route: RouteDto | null
  topics: Topic[]
  onAdd: (topicId: string) => void
  onRemove: (topicId: string) => void
  onMove: (topicId: string, direction: -1 | 1) => void
}

export function ConstructorView({ route, topics, onAdd, onRemove, onMove }: ConstructorViewProps) {
  const routeTopicIds = new Set(route?.items.map((item) => item.topicId) ?? [])

  return (
    <div className="constructor-grid">
      <section>
        <span className="eyebrow">База знаний</span>
        <div className="topic-list">
          {topics.map((topic) => (
            <div className="topic-row" key={topic.id}>
              <div>
                <strong>{topic.title}</strong>
                <span>{topic.technology}</span>
              </div>
              <button aria-label="Добавить блок" onClick={() => onAdd(topic.id)} disabled={routeTopicIds.has(topic.id)}>
                <Plus size={16} />
              </button>
            </div>
          ))}
        </div>
      </section>

      <section>
        <span className="eyebrow">Текущий маршрут</span>
        <div className="topic-list">
          {route?.items.map((item) => (
            <div className="topic-row" key={item.id}>
              <div>
                <strong>
                  {item.position}. {item.title}
                </strong>
                <span>{item.status}</span>
              </div>
              <div className="row-actions">
                <button aria-label="Поднять тему" onClick={() => onMove(item.topicId, -1)}>
                  <ArrowUp size={16} />
                </button>
                <button aria-label="Опустить тему" onClick={() => onMove(item.topicId, 1)}>
                  <ArrowDown size={16} />
                </button>
                <button aria-label="Удалить тему" onClick={() => onRemove(item.topicId)}>
                  <Trash2 size={16} />
                </button>
              </div>
            </div>
          )) ?? <p className="muted">Маршрут ещё не создан.</p>}
        </div>
      </section>
    </div>
  )
}
