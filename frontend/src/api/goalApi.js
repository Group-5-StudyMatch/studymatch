import axiosClient from './axiosClient'

// development goals of one student
export const getGoals = (studentId) =>
  axiosClient.get(`/students/${studentId}/goals`)

export const addGoal = (studentId, goal) =>
  axiosClient.post(`/students/${studentId}/goals`, goal)

export const deleteGoal = (studentId, goalId) =>
  axiosClient.delete(`/students/${studentId}/goals/${goalId}`)