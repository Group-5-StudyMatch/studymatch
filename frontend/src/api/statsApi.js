import axiosClient from './axiosClient'

// numbers for the dashboard cards (ADMIN and TEACHER)
export const getStats = () => axiosClient.get('/stats')