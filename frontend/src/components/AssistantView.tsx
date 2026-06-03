import { Bot } from 'lucide-react'
import type { Topic } from '../types'

type AssistantViewProps = {
  topic?: Topic
  question: string
  answer: string
  setQuestion: (value: string) => void
  onAsk: () => void
}

export function AssistantView({ topic, question, answer, setQuestion, onAsk }: AssistantViewProps) {
  return (
    <div className="assistant-layout">
      <div className="assistant-input">
        <span className="eyebrow">ИИ-помощник</span>
        <h2>{topic ? `Вопрос по теме: ${topic.title}` : 'Учебный консультант'}</h2>
        <textarea minLength={3} maxLength={3000} value={question} onChange={(event) => setQuestion(event.target.value)} />
        <button className="primary-action" onClick={onAsk} disabled={question.trim().length < 3}>
          <Bot size={18} />
          Спросить
        </button>
      </div>
      <div className="assistant-answer">
        {answer || 'Здесь появится ответ помощника. Он объясняет маршрут и темы, но не меняет базу знаний.'}
      </div>
    </div>
  )
}
