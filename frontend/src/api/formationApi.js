import axiosClient from './axiosClient'

export const createFormation = (request) => axiosClient.post('/formations', request)

export const generateFormation = (id) => axiosClient.post(`/formations/${id}/generate`)

export const getFormationEligibility = () => axiosClient.get('/formations/eligibility')

export const getFormations = () => axiosClient.get('/formations')

export const getFormation = (id) => axiosClient.get(`/formations/${id}`)

// manual adjustments of generated groups
export const moveStudent = (formationId, request) =>
  axiosClient.post(`/formations/${formationId}/groups/move`, request)

export const swapStudents = (formationId, request) =>
  axiosClient.post(`/formations/${formationId}/groups/swap`, request)