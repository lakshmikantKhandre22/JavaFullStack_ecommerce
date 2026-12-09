const TOKEN_KEY = 'accessToken'
const USER_KEY = 'currentUser'

export const getAccessToken = () => localStorage.getItem(TOKEN_KEY)

export const setAccessToken = (token) => {
  localStorage.setItem(TOKEN_KEY, token)
}

export const setCurrentUser = (user) => {
  localStorage.setItem(USER_KEY, JSON.stringify(user))
}

export const getCurrentUser = () => {
  const user = localStorage.getItem(USER_KEY)
  return user ? JSON.parse(user) : null
}

export const clearAccessToken = () => {
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(USER_KEY)
}
