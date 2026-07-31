const TOKEN_KEY = 'api-estoque-token'

export function getToken(): string | null {
  return localStorage.getItem(TOKEN_KEY)
}

export function setToken(token: string): void {
  localStorage.setItem(TOKEN_KEY, token)
}

export function removeToken(): void {
  localStorage.removeItem(TOKEN_KEY)
}

export function parseJwt(token: string): { sub: string; role: string; exp: number } | null {
  try {
    const base64Url = token.split('.')[1]
    const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/')
    const payload = JSON.parse(atob(base64))

    if (payload.exp && Date.now() >= payload.exp * 1000) {
      return null
    }

    return {
      sub: payload.sub || '',
      role: payload.role || 'VIEWER',
      exp: payload.exp || 0,
    }
  } catch {
    return null
  }
}
