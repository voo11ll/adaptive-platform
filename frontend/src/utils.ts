import type { RouteDto } from './types'

export function calculateCompletion(route: RouteDto | null) {
  if (!route?.items.length) return 0
  const completed = route.items.filter((item) => item.status === 'COMPLETED').length
  return Math.round((completed * 100) / route.items.length)
}

export function parseOptions(optionsText: string) {
  return optionsText.split(';').map((raw) => {
    const trimmed = raw.trim()
    const match = trimmed.match(/^([A-DА-Г])\)\s*(.*)$/i)
    return {
      value: match?.[1]?.toUpperCase() ?? trimmed.charAt(0).toUpperCase(),
      label: trimmed,
    }
  })
}
