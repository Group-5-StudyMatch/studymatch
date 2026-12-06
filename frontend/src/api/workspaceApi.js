import axiosClient from './axiosClient'

export const getMyActivities = () => axiosClient.get('/me/activities')
export const getGroupMessages = (groupId, signal) => axiosClient.get(`/me/groups/${groupId}/messages`, { signal })
export const sendGroupMessage = (groupId, body) => axiosClient.post(`/me/groups/${groupId}/messages`, { body })
