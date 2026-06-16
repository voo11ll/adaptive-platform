export type Direction = 'BACKEND' | 'FRONTEND' | 'QA'
export type SkillLevel = 'BEGINNER' | 'BASIC' | 'INTERMEDIATE' | 'ADVANCED'
export type LearningPreference = 'MORE_PRACTICE' | 'BALANCED' | 'MORE_THEORY'

export type AuthResponse = {
  token: string
  userId: string
  email: string
  fullName: string
  role: 'STUDENT' | 'ADMIN'
}

export type ProfileRequest = {
  careerGoalId?: string | null
  direction: Direction
  desiredTechnologies: string[]
  currentLevel: SkillLevel
  professionalGoals: string
  preferredFormat: LearningPreference
}

export type UserProfile = ProfileRequest & {
  id: string
  userId: string
  createdAt: string
  updatedAt: string
}

export type Topic = {
  id: string
  direction: Direction
  title: string
  description: string
  technology: string
  sequenceNumber: number
  targetTopic: boolean
}

export type DiagnosticQuestion = {
  id: string
  direction: Direction
  topicId: string
  questionText: string
  optionsText: string
  difficulty: string
}

export type DiagnosticResult = {
  diagnosticResultId: string
  totalScore: number
  routeId: string
  topics: Array<{
    topicId: string
    topicTitle: string
    score: number
    status: 'MASTERED' | 'PARTIALLY_MASTERED' | 'NOT_MASTERED'
  }>
}

export type RouteItem = {
  id: string
  topicId: string
  title: string
  technology: string
  position: number
  mode: 'FULL' | 'PRACTICE_ONLY' | 'ADDITIONAL_SUPPORT'
  status: 'AVAILABLE' | 'LOCKED' | 'IN_PROGRESS' | 'COMPLETED' | 'NEEDS_REVIEW'
  source: 'GENERATED' | 'MANUAL' | 'ADAPTATION'
}

export type RouteDto = {
  id: string
  userId: string
  direction: Direction
  currentItem: RouteItem | null
  items: RouteItem[]
}

export type Material = {
  id: string
  topicId: string
  title: string
  content: string
  type: 'THEORY' | 'PRACTICE' | 'TEST' | 'LINK'
  difficulty: string
  position: number
  additional: boolean
  url: string | null
}

export type AssessmentResponse = {
  topicId: string
  score: number
  action: string
  route: RouteDto
  addedTopicIds: string[]
  recommendedMaterialIds: string[]
}

export type ConstructorResponse = {
  success: boolean
  warnings: string[]
  route: RouteDto
}

export type Analytics = {
  userId: string
  completionPercent: number
  averageAssessmentScore: number
  currentItem: RouteItem | null
  completedBlocks: number
  totalBlocks: number
  remainingBlocks: number
  estimatedWeeksLeft: number
  strongTopics: string[]
  weakTopics: string[]
  nextActions: string[]
  scoreDynamics: number[]
  routeHistory: string[]
}

export type AssistantResponse = {
  answer: string
}

export type CareerGoal = {
  id: string
  title: string
  direction: Direction
  description: string
  technologies: string[]
  recommendedLevel: SkillLevel
  weeklyHoursHint: number
}

export type RoutePreview = {
  direction: Direction
  totalBlocks: number
  estimatedHours: number
  estimatedWeeks: number
  items: RouteItem[]
  explanations: string[]
}

export type RouteExplanation = {
  explanations: string[]
  nextActions: string[]
}

export type WeeklyPlan = {
  weeklyHours: number
  estimatedWeeks: number
  weeks: Array<{
    weekNumber: number
    plannedHours: number
    items: RouteItem[]
  }>
}

export type MaterialNote = {
  id: string
  materialId: string
  topicId: string
  note: string
  favorite: boolean
  updatedAt: string
}
