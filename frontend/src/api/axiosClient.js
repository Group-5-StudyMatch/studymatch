import axios from 'axios'

const axiosClient = axios.create({
  baseURL: '/api',
  headers: { 'Content-Type': 'application/json' },
})

axiosClient.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token && config.url !== '/auth/login') {
  config.headers.Authorization = `Bearer ${token}`
}
  return config
})

export default axiosClient

axiosClient.interceptors.response.use(
  (response) => response,

  (error) => {
    const token = localStorage.getItem('token')

    if (
      error.response?.status === 401 &&
      token &&
      error.config?.url !== '/auth/login' &&
      error.config?.headers?.Authorization === `Bearer ${token}`
    ) {
      localStorage.removeItem('token')
      window.dispatchEvent(new Event('auth:expired'))
    }

    return Promise.reject(error)
  }
)