import axios from 'axios'

const request = axios.create({
  baseURL: '/api',
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json'
  }
})

request.interceptors.response.use(
  (res) => {
    if (res.data.code === 0) {
      return res.data.data
    }
    console.error('[API Error]', res.data.msg)
    return null
  },
  (err) => {
    console.error('[API Request Failed]', err.message)
    return null
  }
)

export default request
