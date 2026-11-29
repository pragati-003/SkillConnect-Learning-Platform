import axios from 'axios';

export const COURSE_SERVICE_URL =
  import.meta.env.VITE_COURSE_SERVICE_URL || 'http://localhost:8081';
export const ENROLLMENT_SERVICE_URL =
  import.meta.env.VITE_ENROLLMENT_SERVICE_URL || 'http://localhost:8082';

export const courseApi = axios.create({
  baseURL: COURSE_SERVICE_URL,
  headers: { 'Content-Type': 'application/json' },
  timeout: 10000,
});

export const enrollmentApi = axios.create({
  baseURL: ENROLLMENT_SERVICE_URL,
  headers: { 'Content-Type': 'application/json' },
  timeout: 10000,
});

export function buildBasicAuthHeader(email, password) {
  const bytes = new TextEncoder().encode(`${email}:${password}`);
  let binary = '';
  bytes.forEach((b) => {
    binary += String.fromCharCode(b);
  });
  return `Basic ${btoa(binary)}`;
}

export function extractErrorMessage(err, fallback = 'Something went wrong. Please try again.') {
  if (err?.response?.data) {
    const data = err.response.data;
    if (data.validationErrors && typeof data.validationErrors === 'object') {
      const firstError = Object.values(data.validationErrors)[0];
      if (firstError) return firstError;
    }
    if (data.message) return data.message;
  }
  if (err?.code === 'ERR_NETWORK' || !err?.response) {
    return 'Unable to connect to the backend service. Please make sure the Spring Boot microservices are running.';
  }
  return fallback;
}

export async function loginUser(credentials) {
  const response = await enrollmentApi.post('/api/auth/login', credentials);
  return response.data;
}

export async function registerStudent(payload) {
  const response = await enrollmentApi.post('/api/auth/register', payload);
  return response.data;
}

export async function fetchCourses(keyword = '', category = '') {
  const params = {};
  if (keyword && keyword.trim()) params.keyword = keyword.trim();
  if (category && category.trim()) params.category = category.trim();
  const response = await courseApi.get('/api/courses', { params });
  return response.data;
}

export async function fetchCourseById(courseId) {
  const response = await courseApi.get(`/api/courses/${courseId}`);
  return response.data;
}

export async function createCourse(courseData, authHeader) {
  const response = await courseApi.post('/api/courses', courseData, {
    headers: { Authorization: authHeader },
  });
  return response.data;
}

export async function updateCourse(courseId, courseData, authHeader) {
  const response = await courseApi.put(`/api/courses/${courseId}`, courseData, {
    headers: { Authorization: authHeader },
  });
  return response.data;
}

export async function deleteCourse(courseId, authHeader) {
  const response = await courseApi.delete(`/api/courses/${courseId}`, {
    headers: { Authorization: authHeader },
  });
  return response.data;
}

export async function enrollInCourse(studentId, courseId, authHeader) {
  const response = await enrollmentApi.post(
    '/api/enrollments',
    { studentId, courseId },
    { headers: { Authorization: authHeader } }
  );
  return response.data;
}

export async function fetchStudentEnrollments(studentId, authHeader) {
  const response = await enrollmentApi.get(`/api/enrollments/student/${studentId}`, {
    headers: { Authorization: authHeader },
  });
  return response.data;
}
