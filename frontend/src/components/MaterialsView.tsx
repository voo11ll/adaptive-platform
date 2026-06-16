import { ArrowLeft, ArrowRight, BookOpen, CheckCircle2, Star } from 'lucide-react'
import type { Material, MaterialNote, RouteDto, Topic } from '../types'
import { EmptyState } from './EmptyState'

type MaterialsViewProps = {
  topic?: Topic
  selectedTopicId: string
  route: RouteDto | null
  materials: Material[]
  score: number
  setScore: (score: number) => void
  onOpenMaterials: (topicId: string) => void
  onSubmitAssessment: () => void
  notes: Record<string, MaterialNote>
  onSaveNote: (materialId: string, topicId: string, note: string, favorite: boolean) => void
}

export function MaterialsView({
  topic,
  selectedTopicId,
  route,
  materials,
  score,
  setScore,
  onOpenMaterials,
  onSubmitAssessment,
  notes,
  onSaveNote,
}: MaterialsViewProps) {
  const visibleTopicId = selectedTopicId || route?.currentItem?.topicId
  const routeItems = route?.items ?? []
  const currentIndex = routeItems.findIndex((item) => item.topicId === visibleTopicId)
  const previousItem = currentIndex > 0 ? routeItems[currentIndex - 1] : null
  const nextItem = currentIndex >= 0 && currentIndex < routeItems.length - 1 ? routeItems[currentIndex + 1] : null
  const selectedItem = routeItems.find((item) => item.topicId === visibleTopicId)
  const selectedLocked = selectedItem?.status === 'LOCKED'

  return (
    <div className="stack">
      <div className="section-toolbar">
        <div>
          <span className="eyebrow">Материалы блока</span>
          <h2>{topic?.title ?? visibleTopicId ?? 'Выберите тему'}</h2>
        </div>
        {visibleTopicId && (
          <button className="secondary-action" onClick={() => onOpenMaterials(visibleTopicId)} disabled={selectedLocked}>
            <BookOpen size={17} />
            {materials.length > 0 ? 'Обновить материалы' : 'Открыть материалы'}
          </button>
        )}
      </div>

      {selectedItem && (
        <div className={selectedLocked ? 'validation-card invalid' : 'validation-card valid'}>
          <strong>
            {selectedItem.position}. {selectedItem.title}
          </strong>
          <span>
            {selectedLocked
              ? 'Этот блок пока закрыт. Завершите предыдущий доступный блок, чтобы открыть материалы.'
              : `${selectedItem.technology} · статус: ${selectedItem.status}`}
          </span>
        </div>
      )}

      <div className="block-switcher">
        <button className="secondary-action" onClick={() => previousItem && onOpenMaterials(previousItem.topicId)} disabled={!previousItem}>
          <ArrowLeft size={17} />
          Предыдущий блок
        </button>
        <button
          className="secondary-action"
          onClick={() => nextItem && onOpenMaterials(nextItem.topicId)}
          disabled={!nextItem || nextItem.status === 'LOCKED'}
          title={nextItem?.status === 'LOCKED' ? 'Следующий блок откроется после прохождения текущего' : undefined}
        >
          Следующий блок
          <ArrowRight size={17} />
        </button>
      </div>

      <div className="material-list">
        {materials.map((material) => (
          <article className="material-item" key={material.id}>
            <div>
              <span className={`material-type ${material.type.toLowerCase()}`}>{material.type}</span>
              {material.additional && <span className="material-type additional">Дополнительно</span>}
            </div>
            <h3>{material.title}</h3>
            <p>{material.content}</p>
            {material.url && (
              <a href={material.url} target="_blank" rel="noreferrer">
                Открыть ресурс
              </a>
            )}
            <div className="note-editor">
              <label>
                Заметка к материалу
                <textarea
                  value={notes[material.id]?.note ?? ''}
                  onChange={(event) =>
                    onSaveNote(material.id, material.topicId, event.target.value, notes[material.id]?.favorite ?? false)
                  }
                  placeholder="Коротко запишите, что стоит повторить"
                />
              </label>
              <button
                className={notes[material.id]?.favorite ? 'secondary-action favorite active' : 'secondary-action favorite'}
                onClick={() => onSaveNote(material.id, material.topicId, notes[material.id]?.note ?? '', !notes[material.id]?.favorite)}
              >
                <Star size={17} />
                {notes[material.id]?.favorite ? 'В избранном' : 'В избранное'}
              </button>
            </div>
          </article>
        ))}

        {materials.length === 0 && (
          <EmptyState
            icon={<BookOpen size={28} />}
            title="Материалы не открыты"
            text="Выберите блок в roadmap и откройте материалы."
          />
        )}
      </div>

      <div className="assessment-panel">
        <label>
          Балл проверочной работы
          <input type="number" min={0} max={100} value={score} onChange={(event) => setScore(Number(event.target.value))} />
        </label>
        <button className="primary-action" onClick={onSubmitAssessment} disabled={!visibleTopicId || selectedLocked}>
          <CheckCircle2 size={18} />
          Отметить прохождение
        </button>
      </div>
    </div>
  )
}
