import { ClipboardCheck, ListChecks, PlayCircle } from 'lucide-react'
import type { Dispatch, SetStateAction } from 'react'
import type { DiagnosticQuestion, DiagnosticResult, Direction } from '../types'
import { parseOptions } from '../utils'
import { EmptyState } from './EmptyState'

type DiagnosticViewProps = {
  direction: Direction
  questions: DiagnosticQuestion[]
  answers: Record<string, string>
  setAnswers: Dispatch<SetStateAction<Record<string, string>>>
  result: DiagnosticResult | null
  onLoad: () => void
  onSubmit: () => void
}

export function DiagnosticView({
  direction,
  questions,
  answers,
  setAnswers,
  result,
  onLoad,
  onSubmit,
}: DiagnosticViewProps) {
  return (
    <div className="stack">
      <div className="section-toolbar">
        <div>
          <span className="eyebrow">Входная диагностика</span>
          <h2>{direction}</h2>
        </div>
        <button className="secondary-action" onClick={onLoad}>
          <ListChecks size={17} />
          Загрузить вопросы
        </button>
      </div>

      {questions.length === 0 ? (
        <EmptyState
          icon={<ClipboardCheck size={28} />}
          title="Вопросы ещё не загружены"
          text="Загрузите диагностику по выбранному направлению."
        />
      ) : (
        <div className="question-list">
          {questions.map((question, index) => (
            <fieldset key={question.id} className="question-block">
              <legend>
                {index + 1}. {question.questionText}
              </legend>
              <div className="answer-grid">
                {parseOptions(question.optionsText).map((option) => (
                  <label className="answer-option" key={option.value}>
                    <input
                      type="radio"
                      name={question.id}
                      checked={answers[question.id] === option.value}
                      onChange={() => setAnswers((current) => ({ ...current, [question.id]: option.value }))}
                    />
                    <span>{option.label}</span>
                  </label>
                ))}
              </div>
            </fieldset>
          ))}

          <button className="primary-action" onClick={onSubmit} disabled={Object.keys(answers).length === 0}>
            <PlayCircle size={18} />
            Завершить диагностику
          </button>
        </div>
      )}

      {result && (
        <div className="result-panel">
          <strong>Итоговый балл: {result.totalScore}</strong>
          <div className="mini-grid">
            {result.topics.map((topic) => (
              <span key={topic.topicId}>
                {topic.topicTitle}: {topic.score} · {topic.status}
              </span>
            ))}
          </div>
        </div>
      )}
    </div>
  )
}
