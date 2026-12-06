import axiosClient from './axiosClient'

// user accounts (ADMIN only)
export const getUsers = () => axiosClient.get('/users')

export const createUser = (user) => axiosClient.post('/users', user)

export const updateUser = (id, changes) => axiosClient.put(`/users/${id}`, changes)

export const resetPassword = (id, password) =>
  axiosClient.put(`/users/${id}/password`, { password })