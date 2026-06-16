import {
  BarChart3,
  BookOpen,
  Bot,
  CalendarDays,
  ClipboardCheck,
  LayoutDashboard,
  Loader2,
  LogOut,
  Map,
  RefreshCw,
  Route,
  Sparkles,
  Target,
  UserRound,
} from 'lucide-react'
import { useEffect, useMemo, useState } from 'react'
import type { FormEvent } from 'react'
import { api } from './api'
import { AnalyticsView } from './components/AnalyticsView'
import { AssistantView } from './components/AssistantView'
import { ConstructorView } from './components/ConstructorView'
import { DiagnosticView } from './components/DiagnosticView'
import { GoalsView } from './components/GoalsView'
import { MaterialsView } from './components/MaterialsView'
import { NavButton } from './components/NavButton'
import { ProfileView } from './components/ProfileView'
import { RoadmapView } from './components/RoadmapView'
import { RouteInsights } from './components/RouteInsights'
import { WeeklyPlanView } from './components/WeeklyPlanView'
import { directions, modeLabels, pageTitle } from './config'
import type { Section } from './config'
import type {
  Analytics,
  CareerGoal,
  DiagnosticQuestion,
  DiagnosticResult,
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
import { calculateCompletion } from './utils'
import './App.css'

type AuthMode = 'login' | 'register'

const defaultProfile: ProfileRequest = {
  careerGoalId: null,
  direction: 'BACKEND',
  desiredTechnologies: ['Python', 'FastAPI', 'Java', 'Spring Boot', 'Docker', 'CI', 'Portfolio'],
  currentLevel: 'BASIC',
  professionalGoals: 'Хочу собрать портфолио-проект, закрыть пробелы в знаниях и подготовиться к работе.',
  preferredFormat: 'BALANCED',
}

function App() {
  const [token, setToken] = useState(() => localStorage.getItem('lp_token') ?? '')
  const [email, setEmail] = useState(() => localStorage.getItem('lp_email') ?? '')
  const [fullName, setFullName] = useState(() => localStorage.getItem('lp_name') ?? '')
  const [password, setPassword] = useState('password123')
  const [authMode, setAuthMode] = useState<AuthMode>('register')
  const [section, setSection] = useState<Section>('roadmap')
  const [profileDraft, setProfileDraft] = useState<ProfileRequest>(defaultProfile)
  const [profile, setProfile] = useState<UserProfile | null>(null)
  const [topics, setTopics] = useState<Topic[]>([])
  const [goals, setGoals] = useState<CareerGoal[]>([])
  const [questions, setQuestions] = useState<DiagnosticQuestion[]>([])
  const [answers, setAnswers] = useState<Record<string, string>>({})
  const [diagnosticResult, setDiagnosticResult] = useState<DiagnosticResult | null>(null)
  const [route, setRoute] = useState<RouteDto | null>(null)
  const [selectedTopicId, setSelectedTopicId] = useState('')
  const [materials, setMaterials] = useState<Material[]>([])
  const [materialNotes, setMaterialNotes] = useState<Record<string, MaterialNote>>({})
  const [score, setScore] = useState(85)
  const [analytics, setAnalytics] = useState<Analytics | null>(null)
  const [routePreview, setRoutePreview] = useState<RoutePreview | null>(null)
  const [routeExplanation, setRouteExplanation] = useState<RouteExplanation | null>(null)
  const [weeklyPlan, setWeeklyPlan] = useState<WeeklyPlan | null>(null)
  const [weeklyHours, setWeeklyHours] = useState(6)
  const [assistantQuestion, setAssistantQuestion] = useState('Почему этот блок стоит именно здесь в маршруте?')
  const [assistantAnswer, setAssistantAnswer] = useState('')
  const [busy, setBusy] = useState(false)
  const [notice, setNotice] = useState('')
  const [error, setError] = useState('')

  const direction = profile?.direction ?? profileDraft.direction
  const completion = analytics?.completionPercent ?? calculateCompletion(route)
  const currentTopic = useMemo(
    () => topics.find((topic) => topic.id === selectedTopicId || topic.id === route?.currentItem?.topicId),
    [route?.currentItem?.topicId, selectedTopicId, topics],
  )

  useEffect(() => {
    if (token) {
      void bootstrap(token)
    }
    // bootstrap intentionally runs only when the auth token changes.
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [token])

  async function run<T>(action: () => Promise<T>, success?: string): Promise<T | null> {
    setBusy(true)
    setError('')
    setNotice('')
    try {
      const result = await action()
      if (success) setNotice(success)
      return result
    } catch (exception) {
      setError(exception instanceof Error ? exception.message : 'Неизвестная ошибка')
      return null
    } finally {
      setBusy(false)
    }
  }

  async function bootstrap(nextToken = token) {
    setBusy(true)
    setError('')
    setNotice('')

    let savedProfile: UserProfile
    try {
      savedProfile = await api.getProfile(nextToken)
    } catch (exception) {
      const message = exception instanceof Error ? exception.message : 'Неизвестная ошибка'
      if (message.includes('Profile not found')) {
        setSection('profile')
        return
      }
      if (message.includes('401') || message.includes('403') || message.includes('Пользователь не найден')) {
        logout()
        setError('Сессия устарела. Войдите заново или создайте новый аккаунт.')
        return
      }
      setError(message)
      setSection('profile')
      return
    } finally {
      setBusy(false)
    }

    setProfile(savedProfile)
    setProfileDraft({
      careerGoalId: savedProfile.careerGoalId,
      direction: savedProfile.direction,
      desiredTechnologies: savedProfile.desiredTechnologies,
      currentLevel: savedProfile.currentLevel,
      professionalGoals: savedProfile.professionalGoals,
      preferredFormat: savedProfile.preferredFormat,
    })

    await loadGoals(nextToken, savedProfile.direction)
    await loadKnowledge(nextToken, savedProfile.direction)
    const loadedRoute = await loadRoute(nextToken)
    if (loadedRoute) {
      await loadAnalytics(nextToken)
      await loadRouteExplanation(nextToken)
      await loadWeeklyPlan(nextToken)
    }
  }

  async function loadKnowledge(nextToken = token, nextDirection = direction) {
    const result = await run(() => api.getTopics(nextToken, nextDirection))
    if (result) setTopics(result)
  }

  async function loadGoals(nextToken = token, nextDirection = direction) {
    const result = await run(() => api.getGoals(nextToken, nextDirection))
    if (result) setGoals(result)
  }

  async function loadRoute(nextToken = token) {
    setBusy(true)
    try {
      const result = await api.getActiveRoute(nextToken)
      setRoute(result)
      setSelectedTopicId(result.currentItem?.topicId ?? result.items[0]?.topicId ?? '')
      return result
    } catch (exception) {
      const message = exception instanceof Error ? exception.message : 'Неизвестная ошибка'
      if (message.includes('Active route not found')) {
        setRoute(null)
        return null
      }
      setError(message)
      return null
    } finally {
      setBusy(false)
    }
  }

  async function loadAnalytics(nextToken = token) {
    const result = await run(() => api.getAnalytics(nextToken))
    if (result) setAnalytics(result)
  }

  async function loadRouteExplanation(nextToken = token) {
    const result = await run(() => api.getRouteExplanation(nextToken))
    if (result) setRouteExplanation(result)
  }

  async function loadWeeklyPlan(nextToken = token) {
    const result = await run(() => api.getWeeklyPlan(nextToken, weeklyHours))
    if (result) setWeeklyPlan(result)
  }

  async function previewRoute() {
    const result = await run(() => api.previewRoute(token, profileDraft.direction, weeklyHours), 'Предпросмотр маршрута рассчитан')
    if (result) setRoutePreview(result)
  }

  async function handleAuth(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const result = await run(
      () =>
        authMode === 'register'
          ? api.register({ email, password, fullName: fullName || 'Студент' })
          : api.login({ email, password }),
      authMode === 'register' ? 'Аккаунт создан' : 'Вход выполнен',
    )

    if (!result) return

    localStorage.setItem('lp_token', result.token)
    localStorage.setItem('lp_email', result.email)
    localStorage.setItem('lp_name', result.fullName)
    setToken(result.token)
    setEmail(result.email)
    setFullName(result.fullName)
    setSection('profile')
  }

  async function saveProfile(event?: FormEvent<HTMLFormElement>) {
    event?.preventDefault()
    const result = await run(() => api.saveProfile(token, profileDraft))
    if (!result) return
    setProfile(result)
    setProfileDraft((current) => ({ ...current, careerGoalId: result.careerGoalId }))
    await loadGoals(token, result.direction)
    await loadKnowledge(token, result.direction)
    await previewRoute()
    setNotice('Профиль сохранён. Можно проходить диагностику или формировать маршрут.')
    setSection('diagnostic')
  }

  async function loadQuestions() {
    const result = await run(() => api.getQuestions(token, direction), 'Диагностика загружена')
    if (!result) return
    setQuestions(result)
    setAnswers({})
    setSection('diagnostic')
  }

  async function submitDiagnostic() {
    const result = await run(() => api.submitDiagnostic(token, direction, answers), 'Диагностика завершена')
    if (!result) return
    setDiagnosticResult(result)
    await loadRoute(token)
    await loadAnalytics(token)
    setNotice(`Диагностика завершена. Итоговый балл: ${result.totalScore}%. Маршрут обновлён.`)
    setSection('roadmap')
  }

  async function generateRoute() {
    const result = await run(() => api.generateRoute(token, direction), 'Маршрут сформирован')
    if (!result) return
    setRoute(result)
    setSelectedTopicId(result.currentItem?.topicId ?? result.items[0]?.topicId ?? '')
    await loadAnalytics(token)
    await loadRouteExplanation(token)
    await loadWeeklyPlan(token)
    setNotice(`Маршрут сформирован: ${result.items.length} блоков.`)
  }

  async function openMaterials(topicId: string) {
    const routeItem = route?.items.find((item) => item.topicId === topicId)
    if (routeItem?.status === 'LOCKED') {
      setError('Блок пока закрыт. Сначала завершите предыдущий доступный блок.')
      setNotice('')
      setSelectedTopicId(topicId)
      return
    }

    setSelectedTopicId(topicId)
    setMaterials([])
    const startedRoute = await run(() => api.startTopic(token, topicId))
    if (startedRoute) setRoute(startedRoute)
    const result = await run(() => api.getMaterials(token, topicId, true))
    if (!result) return
    setMaterials(result)
    const notes = await run(() => api.getMaterialNotes(token, topicId))
    if (notes) {
      setMaterialNotes(Object.fromEntries(notes.map((note) => [note.materialId, note])))
    }
    setSection('materials')
  }

  async function openCurrentMaterials() {
    const currentTopicId = route?.currentItem?.topicId
    const selectedItem = route?.items.find((item) => item.topicId === selectedTopicId)
    const fallbackTopicId = selectedItem?.status !== 'LOCKED' ? selectedItem?.topicId : undefined
    const topicId = currentTopicId ?? fallbackTopicId ?? route?.items.find((item) => item.status !== 'LOCKED')?.topicId

    if (!topicId) {
      setSection('materials')
      return
    }

    await openMaterials(topicId)
  }

  async function submitAssessment() {
    if (!selectedTopicId) return
    const result = await run(
      () => api.submitAssessment(token, selectedTopicId, score),
      score >= 80 ? 'Блок отмечен как освоенный' : 'Маршрут адаптирован по результату',
    )
    if (!result) return
    setRoute(result.route)
    await loadAnalytics(token)
    await loadRouteExplanation(token)
    await loadWeeklyPlan(token)
    setNotice(
      result.score >= 80
        ? 'Блок завершён. Следующий блок маршрута открыт.'
        : 'Маршрут адаптирован: добавлены рекомендации для повторения.',
    )
  }

  async function saveMaterialNote(materialId: string, topicId: string, note: string, favorite: boolean) {
    setMaterialNotes((current) => ({
      ...current,
      [materialId]: {
        id: current[materialId]?.id ?? materialId,
        materialId,
        topicId,
        note,
        favorite,
        updatedAt: new Date().toISOString(),
      },
    }))
    const result = await run(() => api.saveMaterialNote(token, { materialId, topicId, note, favorite }), 'Заметка сохранена')
    if (result) {
      setMaterialNotes((current) => ({ ...current, [materialId]: result }))
    }
  }

  async function addTopic(topicId: string) {
    if (!route) return
    const result = await run(() => api.addTopic(token, route.id, topicId))
    if (!result) return
    setRoute(result.route)
    setNotice(result.warnings.length ? `Блок добавлен, но есть предупреждения: ${result.warnings.join('; ')}` : 'Блок добавлен в маршрут.')
    await loadAnalytics(token)
  }

  async function removeTopic(topicId: string) {
    if (!route) return
    const result = await run(() => api.removeTopic(token, route.id, topicId))
    if (!result) return
    setRoute(result.route)
    setNotice(result.success ? 'Блок удалён из маршрута.' : `Удаление остановлено: ${result.warnings.join('; ')}`)
    await loadAnalytics(token)
  }

  async function moveTopic(topicId: string, directionStep: -1 | 1) {
    if (!route) return
    const ids = route.items.map((item) => item.topicId)
    const index = ids.indexOf(topicId)
    const nextIndex = index + directionStep
    if (index < 0 || nextIndex < 0 || nextIndex >= ids.length) return
    const nextIds = [...ids]
    ;[nextIds[index], nextIds[nextIndex]] = [nextIds[nextIndex], nextIds[index]]
    const result = await run(() => api.reorderRoute(token, route.id, nextIds))
    if (!result) return
    setRoute(result.route)
    setNotice(result.success ? 'Порядок маршрута обновлён.' : `Порядок не изменён: ${result.warnings.join('; ')}`)
  }

  async function askAssistant() {
    const topicId = selectedTopicId || route?.currentItem?.topicId || null
    const result = await run(() => api.askAssistant(token, topicId, assistantQuestion))
    if (result) setAssistantAnswer(result.answer)
  }

  function logout() {
    localStorage.removeItem('lp_token')
    localStorage.removeItem('lp_email')
    localStorage.removeItem('lp_name')
    setToken('')
    setProfile(null)
    setRoute(null)
    setAnalytics(null)
    setSection('roadmap')
  }

  if (!token) {
    return (
      <main className="auth-page">
        <section className="auth-visual" aria-label="Адаптивная платформа">
          <div className="brand-mark">
            <Route size={30} />
          </div>
          <h1>Адаптивная платформа </h1>
          <p>Индивидуальная учебная программа под цель, уровень и интересы пользователя в ИТ-направлениях.</p>
          <div className="roadmap-preview" aria-hidden="true">
            {['Профиль', 'Диагностика', 'Маршрут', 'Адаптация'].map((label, index) => (
              <div className="preview-step" key={label}>
                <span>{index + 1}</span>
                <strong>{label}</strong>
              </div>
            ))}
          </div>
        </section>

        <section className="auth-panel">
          <div className="auth-tabs">
            <button className={authMode === 'register' ? 'active' : ''} onClick={() => setAuthMode('register')}>
              Регистрация
            </button>
            <button className={authMode === 'login' ? 'active' : ''} onClick={() => setAuthMode('login')}>
              Вход
            </button>
          </div>
          <form onSubmit={handleAuth} className="form-stack">
            <label>
              Email
              <input required type="email" value={email} onChange={(event) => setEmail(event.target.value)} placeholder="student@example.com" />
            </label>
            {authMode === 'register' && (
              <label>
                Имя
                <input required minLength={2} value={fullName} onChange={(event) => setFullName(event.target.value)} placeholder="Иван Студент" />
              </label>
            )}
            <label>
              Пароль
              <input required minLength={8} value={password} onChange={(event) => setPassword(event.target.value)} type="password" />
            </label>
            <button className="primary-action" type="submit" disabled={busy}>
              {busy ? <Loader2 className="spin" size={18} /> : <UserRound size={18} />}
              {authMode === 'register' ? 'Создать аккаунт' : 'Войти'}
            </button>
            {error && <p className="message error">{error}</p>}
          </form>
        </section>
      </main>
    )
  }

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="sidebar-brand">
          <div className="brand-mark small">
            <Route size={22} />
          </div>
          <div>
            <strong>Адаптивная платформа</strong>
            <span>{email}</span>
          </div>
        </div>

        <nav className="nav-list">
          <NavButton icon={<LayoutDashboard size={18} />} label="Roadmap" active={section === 'roadmap'} onClick={() => setSection('roadmap')} />
          <NavButton icon={<UserRound size={18} />} label="Профиль" active={section === 'profile'} onClick={() => setSection('profile')} />
          <NavButton icon={<Target size={18} />} label="Цели" active={section === 'goals'} onClick={() => setSection('goals')} />
          <NavButton icon={<ClipboardCheck size={18} />} label="Диагностика" active={section === 'diagnostic'} onClick={() => setSection('diagnostic')} />
          <NavButton icon={<BookOpen size={18} />} label="Материалы" active={section === 'materials'} onClick={() => void openCurrentMaterials()} />
          <NavButton icon={<CalendarDays size={18} />} label="План" active={section === 'plan'} onClick={() => void loadWeeklyPlan().then(() => setSection('plan'))} />
          <NavButton icon={<Map size={18} />} label="Конструктор" active={section === 'constructor'} onClick={() => setSection('constructor')} />
          <NavButton icon={<BarChart3 size={18} />} label="Аналитика" active={section === 'analytics'} onClick={() => setSection('analytics')} />
          <NavButton icon={<Bot size={18} />} label="ИИ-помощник" active={section === 'assistant'} onClick={() => setSection('assistant')} />
        </nav>

        <button className="ghost-action" onClick={logout}>
          <LogOut size={17} />
          Выйти
        </button>
      </aside>

      <main className="workspace">
        <header className="topbar">
          <div>
            <span className="eyebrow">Core app</span>
            <h1>{pageTitle(section)}</h1>
          </div>
          <div className="topbar-actions">
            <button className="secondary-action" onClick={() => void bootstrap()} disabled={busy}>
              <RefreshCw size={17} />
              Обновить
            </button>
            <button className="primary-action" onClick={() => void generateRoute()} disabled={busy}>
              <Sparkles size={17} />
              Сформировать маршрут
            </button>
          </div>
        </header>

        {(notice || error) && <div className={`status-line ${error ? 'error' : 'success'}`}>{error || notice}</div>}

        <section className="content-grid">
          <div className="main-panel">
            {section === 'roadmap' && (
              <RoadmapView
                route={route}
                topics={topics}
                onGenerate={generateRoute}
                onOpenMaterials={openMaterials}
                onSelect={setSelectedTopicId}
                selectedTopicId={selectedTopicId}
              />
            )}
            {section === 'profile' && (
              <ProfileView
                draft={profileDraft}
                setDraft={setProfileDraft}
                onSave={saveProfile}
                onDirectionChange={(nextDirection) => {
                  void loadKnowledge(token, nextDirection)
                  void loadGoals(token, nextDirection)
                }}
              />
            )}
            {section === 'goals' && (
              <GoalsView
                goals={goals}
                direction={direction}
                draft={profileDraft}
                setDraft={setProfileDraft}
                preview={routePreview}
                onPreview={previewRoute}
                onSaveProfile={() => void saveProfile()}
              />
            )}
            {section === 'diagnostic' && (
              <DiagnosticView
                direction={direction}
                questions={questions}
                answers={answers}
                setAnswers={setAnswers}
                result={diagnosticResult}
                onLoad={loadQuestions}
                onSubmit={submitDiagnostic}
              />
            )}
            {section === 'materials' && (
              <MaterialsView
                topic={currentTopic}
                selectedTopicId={selectedTopicId}
                route={route}
                materials={materials}
                score={score}
                setScore={setScore}
                onOpenMaterials={openMaterials}
                onSubmitAssessment={submitAssessment}
                notes={materialNotes}
                onSaveNote={(materialId, topicId, note, favorite) => void saveMaterialNote(materialId, topicId, note, favorite)}
              />
            )}
            {section === 'plan' && (
              <WeeklyPlanView
                plan={weeklyPlan}
                weeklyHours={weeklyHours}
                setWeeklyHours={setWeeklyHours}
                onReload={() => void loadWeeklyPlan()}
              />
            )}
            {section === 'constructor' && (
              <ConstructorView route={route} topics={topics} onAdd={addTopic} onRemove={removeTopic} onMove={moveTopic} />
            )}
            {section === 'analytics' && <AnalyticsView analytics={analytics} route={route} onReload={() => void loadAnalytics()} />}
            {section === 'assistant' && (
              <AssistantView
                topic={currentTopic}
                question={assistantQuestion}
                answer={assistantAnswer}
                setQuestion={setAssistantQuestion}
                onAsk={askAssistant}
              />
            )}
          </div>

          <aside className="inspector">
            <div className="metric-row">
              <span>Прогресс</span>
              <strong>{completion}%</strong>
            </div>
            <div className="progress-track">
              <span style={{ width: `${completion}%` }} />
            </div>

            <div className="inspector-block">
              <span className="eyebrow">Текущий блок</span>
              <h2>{route?.currentItem?.title ?? 'Маршрут не сформирован'}</h2>
              <p>
                {route?.currentItem
                  ? `${route.currentItem.technology} · ${modeLabels[route.currentItem.mode]}`
                  : 'Сначала заполните профиль и пройдите диагностику.'}
              </p>
            </div>

            <div className="inspector-block">
              <span className="eyebrow">Направление</span>
              <div className="direction-stack">
                {directions.map((item) => (
                  <button
                    key={item.value}
                    className={direction === item.value ? 'direction-option active' : 'direction-option'}
                    onClick={() => setProfileDraft((draft) => ({ ...draft, direction: item.value }))}
                  >
                    <strong>{item.label}</strong>
                    <span>{item.hint}</span>
                  </button>
                ))}
              </div>
            </div>

            <RouteInsights explanation={routeExplanation} onReload={() => void loadRouteExplanation()} />
          </aside>
        </section>
      </main>
    </div>
  )
}

export default App
