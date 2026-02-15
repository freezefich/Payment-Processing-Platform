import api from './api'

export const useAuthService = () => {
  const login = (user) => {
    const formData = new URLSearchParams()
    formData.append('email', user.email)
    formData.append('password', user.password)

    return api.post('/auth/login', formData, {
      headers: {
        'Content-Type': 'application/x-www-form-urlencoded'
      }
    })
  }

  const logout = () => {
  }

  return {
    login,
    logout
  }
}