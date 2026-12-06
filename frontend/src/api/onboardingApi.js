import axiosClient from './axiosClient'

export const getSkills = (studentId) => studentId == null ? axiosClient.get('/skills') : axiosClient.get(`/students/${studentId}/skills`)

export const submitOnboarding = (studentId, skills) =>
  axiosClient.post(`/students/${studentId}/onboarding`, { skills })