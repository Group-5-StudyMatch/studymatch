import axiosClient from './axiosClient'

export const createFormation = (request) => axiosClient.post('/formations', request)

export const generateFormation = (id) => axiosClient.post(`/formations/${id}/generate`)

export const getFormationEligibility = () => axiosClient.get('/formations/eligibility')

export const getFormations = () => axiosClient.get('/formations')

export const getFormation = (id) => axiosClient.get(`/formations/${id}`)

export const linkActivityUnit = (id, courseUnitId) => axiosClient.put(`/formations/${id}/activity/unit`, { courseUnitId })
export const setActivityCompleted = (id, completed) => axiosClient.put(`/formations/${id}/activity/status`, { completed })
