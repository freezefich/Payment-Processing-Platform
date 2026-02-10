import axios from 'axios'


export const useAuthService = () => {
  const login = (user) => {
    const formData = new URLSearchParams()
    formData.append('username', user.username)
    formData.append('password', user.password)

    return axios.post('/api/auth/login', formData, {
      headers: {
        'Content-Type': 'application/x-www-form-urlencoded'
      },
      withCredentials: true
    })
  }

  const logout = () => {
    // to be implemented when backend logout endpoint is ready
  }

  return {
    login,
    logout
  }
}