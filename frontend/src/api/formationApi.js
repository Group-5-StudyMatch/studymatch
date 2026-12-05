import axiosClient from './axiosClient'

// Integration seam: align this URL and payload with the G5 controller when merged.
export const generateFormation = (studentIds, strategy) =>
  axiosClient.post('/formations/generate', { studentIds, strategy })
