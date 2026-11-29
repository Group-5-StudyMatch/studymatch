import axiosClient from './axiosClient'

export const loginUser = (email, password) =>
  axiosClient.post('/auth/login', { email, password })

export const getCurrentUser = (signal) =>
  axiosClient.get('/auth/me', { signal })
