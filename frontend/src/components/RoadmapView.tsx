import { BookOpen, CheckCircle2, Circle, Lock, RefreshCw, Route } from 'lucide-react'
import { modeLabels, statusLabels } from '../config'
import type { RouteDto, RouteItem, Topic } from '../types'
import { EmptyState } from './EmptyState'

type RoadmapViewProps = {
  route: RouteDto | null
  topics: Topic[]
  selectedTopicId: string
  onGenerate: () => void
  onOpenMaterials: (topicId: string) => void
  onSelect: (topicId: string) => void
}

export function RoadmapView({
  route,
  topics,
  selectedTopicId,
  onGenerate,
  onOpenMaterials,
  onSelect,
}: RoadmapViewProps) {
  if (!route) {
    return (
      <EmptyState
        icon={<Route size={28} />}
        title="Маршрут ещё не сформирован"
        text="Заполните профиль, пройдите диагностику или сформируйте маршрут вручную."
        action="Сформировать маршрут"
        onAction={onGenerate}
      />
    )
  }

  return (
    <div className="roadmap-layout">
      <div className="roadmap-header">
        <div>
          <span className="eyebrow">Учебный маршрут</span>
          <h2>
            {route.direction} · {route.items.length} блоков
          </h2>
        </div>
      </div>

      <div className="roadmap-graph" aria-label="Граф учебного маршрута">
        {route.items.map((item) => {
          const description = topics.find((topic) => topic.id === item.topicId)?.description
          return (
            <article
              className={
                selectedTopicId === item.topicId
                  ? `roadmap-node-card active ${item.status.toLowerCase()}`
                  : `roadmap-node-card ${item.status.toLowerCase()}`
              }
              key={item.id}
              role="button"
              tabIndex={0}
              onClick={() => onSelect(item.topicId)}
              onKeyDown={(event) => {
                if (event.key === 'Enter' || event.key === ' ') {
                  onSelect(item.topicId)
                }
              }}
            >
              <span className="graph-connector" aria-hidden="true" />
              <span className="graph-node">{statusIcon(item.status)}</span>
              <span className="graph-copy">
                <strong>{item.title}</strong>
                <small>{item.position}. {item.technology}</small>
                <em>{modeLabels[item.mode]} · {statusLabels[item.status]}</em>
                {description && <p>{description}</p>}
              </span>
              <span className="graph-actions">
                <button
                  type="button"
                  aria-label="Открыть материалы"
                  title={item.status === 'LOCKED' ? 'Блок откроется после прохождения предыдущих тем' : 'Открыть материалы'}
                  disabled={item.status === 'LOCKED'}
                  onClick={(event) => {
                    event.stopPropagation()
                    onOpenMaterials(item.topicId)
                  }}
                >
                  <BookOpen size={16} />
                </button>
              </span>
            </article>
          )
        })}
      </div>
    </div>
  )
}

function statusIcon(status: RouteItem['status']) {
  if (status === 'COMPLETED') return <CheckCircle2 size={18} />
  if (status === 'LOCKED') return <Lock size={18} />
  if (status === 'NEEDS_REVIEW') return <RefreshCw size={18} />
  return <Circle size={18} />
}
