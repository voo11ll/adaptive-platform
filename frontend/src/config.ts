import type { Direction, LearningPreference, ProfileRequest, RouteItem, SkillLevel } from './types'

export type Section = 'roadmap' | 'profile' | 'goals' | 'diagnostic' | 'materials' | 'plan' | 'constructor' | 'analytics' | 'assistant'

export const directions: Array<{ value: Direction; label: string; hint: string }> = [
  { value: 'BACKEND', label: 'Backend', hint: 'Python, Java, FastAPI, Spring Boot' },
  { value: 'FRONTEND', label: 'Frontend', hint: 'JavaScript, React, Vue' },
  { value: 'QA', label: 'QA', hint: 'Тестирование, тест-дизайн, pytest' },
]

export const routeTemplates: Array<{ label: string; hint: string; draft: ProfileRequest }> = [
  {
    label: 'Backend Python',
    hint: 'Python, pytest, SQL, FastAPI, REST, Docker, портфолио',
    draft: {
      direction: 'BACKEND',
      desiredTechnologies: ['Python', 'pytest', 'SQL', 'FastAPI', 'REST API', 'Docker', 'CI', 'Portfolio'],
      currentLevel: 'BEGINNER',
      professionalGoals: 'Хочу стать backend-разработчиком на Python, собрать REST API на FastAPI и оформить портфолио-проект.',
      preferredFormat: 'BALANCED',
    },
  },
  {
    label: 'Backend Java',
    hint: 'Java, Spring Boot, JPA, безопасность, CI/CD',
    draft: {
      direction: 'BACKEND',
      desiredTechnologies: ['Java', 'Spring Boot', 'Spring Data JPA', 'безопасность', 'JWT', 'Docker', 'CI', 'Portfolio'],
      currentLevel: 'BEGINNER',
      professionalGoals: 'Хочу стать Java backend-разработчиком, освоить Spring Boot, JPA, безопасность API и собрать итоговый проект.',
      preferredFormat: 'MORE_PRACTICE',
    },
  },
  {
    label: 'Frontend React',
    hint: 'HTML/CSS, TypeScript, React, API, UI, deploy',
    draft: {
      direction: 'FRONTEND',
      desiredTechnologies: ['HTML/CSS', 'JavaScript', 'TypeScript', 'React', 'REST API', 'UI/UX', 'Vite', 'Portfolio'],
      currentLevel: 'BEGINNER',
      professionalGoals: 'Хочу сделать frontend core app на React с авторизацией, roadmap-графом, API-интеграцией и деплоем.',
      preferredFormat: 'BALANCED',
    },
  },
  {
    label: 'Frontend Vue',
    hint: 'HTML/CSS, TypeScript, Vue, Pinia, API',
    draft: {
      direction: 'FRONTEND',
      desiredTechnologies: ['HTML/CSS', 'JavaScript', 'TypeScript', 'Vue', 'Pinia', 'REST API', 'Vite', 'Portfolio'],
      currentLevel: 'BEGINNER',
      professionalGoals: 'Хочу освоить Vue, собрать SPA с API, состоянием, маршрутизацией и аккуратным интерфейсом рабочего приложения.',
      preferredFormat: 'MORE_PRACTICE',
    },
  },
  {
    label: 'QA Automation',
    hint: 'Тест-дизайн, SQL, API, Python, pytest, Playwright',
    draft: {
      direction: 'QA',
      desiredTechnologies: ['Manual QA', 'Test Design', 'SQL', 'API Testing', 'Python', 'pytest', 'Playwright', 'CI', 'Portfolio'],
      currentLevel: 'BEGINNER',
      professionalGoals: 'Хочу перейти в QA Automation, научиться тестировать API и UI, писать pytest и Playwright автотесты.',
      preferredFormat: 'MORE_PRACTICE',
    },
  },
]

export const levelLabels: Record<SkillLevel, string> = {
  BEGINNER: 'Начинающий',
  BASIC: 'Базовый',
  INTERMEDIATE: 'Средний',
  ADVANCED: 'Продвинутый',
}

export const preferenceLabels: Record<LearningPreference, string> = {
  MORE_PRACTICE: 'Больше практики',
  BALANCED: 'Баланс',
  MORE_THEORY: 'Больше теории',
}

export const statusLabels: Record<RouteItem['status'], string> = {
  AVAILABLE: 'Доступен',
  LOCKED: 'Закрыт',
  IN_PROGRESS: 'В процессе',
  COMPLETED: 'Пройден',
  NEEDS_REVIEW: 'Повторить',
}

export const modeLabels: Record<RouteItem['mode'], string> = {
  FULL: 'Полный блок',
  PRACTICE_ONLY: 'Только практика',
  ADDITIONAL_SUPPORT: 'Поддержка',
}

export function pageTitle(section: Section) {
  const titles: Record<Section, string> = {
    roadmap: 'Индивидуальный roadmap',
    profile: 'Профиль обучения',
    goals: 'Карьерные цели',
    diagnostic: 'Входная диагностика',
    materials: 'Материалы блока',
    plan: 'Недельный план',
    constructor: 'Конструктор программы',
    analytics: 'Аналитика прогресса',
    assistant: 'ИИ-помощник',
  }
  return titles[section]
}
