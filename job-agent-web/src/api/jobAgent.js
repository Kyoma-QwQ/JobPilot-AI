import { request } from './client'

function post(path, body) {
  return request(path, { method: 'POST', body, auth: true })
}

export function runAgent(jobDescription, goal) {
  return post('/agent', { jobDescription, goal })
}

export function continueAgentChat(conversationId, message) {
  return post('/api/agent/chat', { conversationId, message })
}

export function recommendJobs(techStack) {
  return post('/recommend', { techStack })
}

export function getJobDetail(jobName, techStack) {
  return post('/job-detail', { jobName, techStack })
}

export function evaluateAnswer(question, difficulty, knowledgePoint, userAnswer) {
  return post('/evaluate-answer', { question, difficulty, knowledgePoint, userAnswer })
}

export function analyzeJob(jobDescription) {
  return post('/analyze', { jobDescription })
}

export function createQuestions(job) {
  return post('/question', job)
}

export function createPreparation(job) {
  return post('/prepare', job)
}
