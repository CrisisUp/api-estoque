import axios from 'axios'
import { getToken, removeToken, parseJwt } from './auth'

/** URL base da API — relativa em dev (proxy do Vite) ou via VITE_API_URL em produção. */
export const API_BASE_URL = import.meta.env.VITE_API_URL || ''

const api = axios.create({
  baseURL: API_BASE_URL,
})

api.interceptors.request.use((config) => {
  const token = getToken()
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      removeToken()
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)

export function isTokenExpired(): boolean {
  const token = getToken()
  if (!token) return true
  const decoded = parseJwt(token)
  return !decoded || Date.now() >= decoded.exp * 1000
}

export default api
