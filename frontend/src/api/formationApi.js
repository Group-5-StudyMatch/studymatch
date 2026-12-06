import axiosClient from './axiosClient'

// Integration seam: align this URL and payload with the G5 controller when merged.
export const generateFormation = (studentIds, strategy) =>
  axiosClient.post('/formations/generate', { studentIds, strategy })

export const getFormations = () => axiosClient.get('/formations')

export const getFormation = (id) => axiosClient.get(`/formations/${id}`)