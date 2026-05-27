import axios from 'axios';

/**
 * Axios instance configured for the AROGYA backend.
 * Automatically attaches JWT token to all requests.
 */
const API = axios.create({
  baseURL: '',
  headers: { 'Content-Type': 'application/json' },
});

// ─── Request Interceptor: attach JWT token ─────────────────────────────────
API.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('arogya_token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// ─── Response Interceptor: handle 401 (token expired) ─────────────────────
API.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('arogya_token');
      localStorage.removeItem('arogya_user');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

// ─── Auth APIs ─────────────────────────────────────────────────────────────
export const authAPI = {
  register: (data) => API.post('/auth/register', data),
  login: (data) => API.post('/auth/login', data),
  forgotPassword: (data) => API.post('/auth/forgot-password', data),
};

// ─── Mood APIs ─────────────────────────────────────────────────────────────
export const moodAPI = {
  addMood: (data) => API.post('/mood/add', data),
  getHistory: () => API.get('/mood/history'),
  getAnalytics: () => API.get('/mood/analytics'),
};

// ─── Assessment APIs ───────────────────────────────────────────────────────
export const assessmentAPI = {
  submit: (data) => API.post('/assessment/submit', data),
  getHistory: () => API.get('/assessment/history'),
};

// ─── Appointment APIs ──────────────────────────────────────────────────────
export const appointmentAPI = {
  book: (data) => API.post('/appointment/book', data),
  approve: (id, data) => API.put(`/appointment/approve/${id}`, data),
  reject: (id, remarks) => API.put(`/appointment/reject/${id}`, null, { params: { remarks } }),
  getMyAppointments: () => API.get('/appointment/my'),
  getCounselorAppointments: () => API.get('/appointment/counselor'),
  getAllAppointments: () => API.get('/appointment/all'),
};

// ─── Counselor APIs ────────────────────────────────────────────────────────
export const counselorAPI = {
  getAll: () => API.get('/counselor/all'),
  getById: (id) => API.get(`/counselor/${id}`),
  search: (specialization) => API.get('/counselor/search', { params: { specialization } }),
  add: (data) => API.post('/counselor/add', data),
};

// ─── Community APIs ────────────────────────────────────────────────────────
export const communityAPI = {
  createPost: (data) => API.post('/community/post', data),
  addComment: (data) => API.post('/community/comment', data),
  likePost: (id) => API.put(`/community/like/${id}`),
  reportPost: (id) => API.put(`/community/report/${id}`),
  getAllPosts: () => API.get('/community/all'),
  getPostById: (id) => API.get(`/community/${id}`),
};

// ─── Wellness APIs ─────────────────────────────────────────────────────────
export const wellnessAPI = {
  getAll: () => API.get('/wellness/all'),
  getByCategory: (type) => API.get(`/wellness/category/${type}`),
  add: (data) => API.post('/wellness/add', data),
  delete: (id) => API.delete(`/wellness/${id}`),
};

// ─── Admin APIs ────────────────────────────────────────────────────────────
export const adminAPI = {
  getStats: () => API.get('/admin/stats'),
  getAllUsers: () => API.get('/admin/users'),
  getReportedPosts: () => API.get('/admin/reported-posts'),
  deletePost: (id) => API.delete(`/admin/post/${id}`),
  deleteUser: (id) => API.delete(`/admin/user/${id}`),
};

// ─── Sentiment Analysis API ────────────────────────────────────────────────
export const sentimentAPI = {
  analyse: (text) => API.post('/sentiment/analyse', { text }),
};

// ─── User Profile API ──────────────────────────────────────────────────────
export const userAPI = {
  getMyProfile: () => API.get('/user/me'),
  getUserById: (id) => API.get(`/user/${id}`),
};

export default API;
