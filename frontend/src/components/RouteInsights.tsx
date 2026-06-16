import { Lightbulb } from 'lucide-react'
import type { RouteExplanation } from '../types'

type RouteInsightsProps = {
  explanation: RouteExplanation | null
  onReload: () => void
}

export function RouteInsights({ explanation, onReload }: RouteInsightsProps) {
  return (
    <div className="inspector-block">
      <span className="eyebrow">Почему так</span>
      <button className="secondary-action full-width" onClick={onReload}>
        <Lightbulb size={17} />
        Объяснить маршрут
      </button>
      {explanation && (
        <div className="explain-list compact">
          {explanation.nextActions.slice(0, 3).map((text) => (
            <p key={text}>{text}</p>
          ))}
        </div>
      )}
    </div>
  )
}
