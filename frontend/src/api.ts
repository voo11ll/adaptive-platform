import type {
  Analytics,
  AssistantResponse,
  AssessmentResponse,
  AuthResponse,
  CareerGoal,
  ConstructorResponse,
  DiagnosticQuestion,
  DiagnosticResult,
  Direction,
  Material,
  MaterialNote,
  ProfileRequest,
  RouteExplanation,
  RouteDto,
  RoutePreview,
  Topic,
  UserProfile,
  WeeklyPlan,
} from './types'

const API_URL = import.meta.env.VITE_API_URL ?? ''

type RequestOptions = {
  method?: 'GET' | 'POST' | 'PUT' | 'DELETE'
  body?: unknown
  token?: string | null
}

async function request<T>(path: string, options: RequestOptions = {}): Promise<T> {
  const headers: Record<string, string> = {
    'Content-Type': 'application/json',
  }

  if (options.token) {
    headers.Authorization = `Bearer ${options.token}`
  }

  let response: Response
  try {
    response = await fetch(`${API_URL}${path}`, {
      method: options.method ?? 'GET',
      headers,
      body: options.body ? JSON.stringify(options.body) : undefined,
    })
  } catch {
    throw new Error('Бекенд недоступен. Проверь, что Spring Boot запущен на порту 8080.')
  }

  if (!response.ok) {
    let message = `Ошибка запроса ${response.status}`
    try {
      const payload = await response.json()
      message = payload.detail ?? payload.message ?? message
    } catch {
      // Empty error responses are possible for security filters.
    }
    throw new Error(message)
  }

  if (response.status === 204) {
    return undefined as T
  }

  return response.json() as Promise<T>
}

export const api = {
  register: (body: { email: string; password: string; fullName: string }) =>
    request<AuthResponse>('/api/auth/register', { method: 'POST', body }),

  login: (body: { email: string; password: string }) =>
    request<AuthResponse>('/api/auth/login', { method: 'POST', body }),

  getProfile: (token: string) => request<UserProfile>('/api/profile/me', { token }),

  saveProfile: (token: string, body: ProfileRequest) =>
    request<UserProfile>('/api/profile', { method: 'POST', token, body }),

  getGoals: (token: string, direction?: Direction) =>
    request<CareerGoal[]>(`/api/goals${direction ? `?direction=${direction}` : ''}`, { token }),

  getTopics: (token: string, direction: Direction) =>
    request<Topic[]>(`/api/knowledge/topics?direction=${direction}`, { token }),

  getQuestions: (token: string, direction: Direction) =>
    request<DiagnosticQuestion[]>(`/api/diagnostics/questions?direction=${direction}`, { token }),

  submitDiagnostic: (token: string, direction: Direction, answers: Record<string, string>) =>
    request<DiagnosticResult>('/api/diagnostics/submit', {
      method: 'POST',
      token,
      body: { direction, answers },
    }),

  generateRoute: (token: string, direction: Direction) =>
    request<RouteDto>(`/api/routes/generate?direction=${direction}`, { method: 'POST', token }),

  getActiveRoute: (token: string) => request<RouteDto>('/api/routes/active', { token }),

  previewRoute: (token: string, direction: Direction, weeklyHours = 6) =>
    request<RoutePreview>(`/api/routes/preview?direction=${direction}&weeklyHours=${weeklyHours}`, { token }),

  getRouteExplanation: (token: string) => request<RouteExplanation>('/api/routes/explanation', { token }),

  getWeeklyPlan: (token: string, weeklyHours = 6) =>
    request<WeeklyPlan>(`/api/routes/weekly-plan?weeklyHours=${weeklyHours}`, { token }),

  getMaterials: (token: string, topicId: string, includeAdditional = true) =>
    request<Material[]>(`/api/materials?topicId=${topicId}&includeAdditional=${includeAdditional}`, { token }),

  getMaterialNotes: (token: string, topicId: string) => request<MaterialNote[]>(`/api/notes?topicId=${topicId}`, { token }),

  saveMaterialNote: (token: string, body: { materialId: string; topicId: string; note: string; favorite: boolean }) =>
    request<MaterialNote>('/api/notes', { method: 'POST', token, body }),

  startTopic: (token: string, topicId: string) =>
    request<RouteDto>(`/api/routes/topics/${topicId}/start`, { method: 'POST', token }),

  submitAssessment: (token: string, topicId: string, score: number) =>
    request<AssessmentResponse>('/api/routes/assessment', { method: 'POST', token, body: { topicId, score } }),

  addTopic: (token: string, routeId: string, topicId: string) =>
    request<ConstructorResponse>(`/api/routes/${routeId}/topics/${topicId}`, { method: 'POST', token }),

  removeTopic: (token: string, routeId: string, topicId: string) =>
    request<ConstructorResponse>(`/api/routes/${routeId}/topics/${topicId}`, { method: 'DELETE', token }),

  reorderRoute: (token: string, routeId: string, topicIds: string[]) =>
    request<ConstructorResponse>(`/api/routes/${routeId}/reorder`, { method: 'PUT', token, body: { topicIds } }),

  getAnalytics: (token: string) => request<Analytics>('/api/analytics/me', { token }),

  askAssistant: (token: string, topicId: string | null, question: string) =>
    request<AssistantResponse>('/api/assistant/ask', {
      method: 'POST',
      token,
      body: { topicId, question },
    }),
}
