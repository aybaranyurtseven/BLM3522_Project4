import axios from 'axios';

const API_BASE = import.meta.env.VITE_API_URL || 'http://localhost:8081/api';

const api = axios.create({
  baseURL: API_BASE,
  headers: { 'Content-Type': 'application/json' },
});

// ── Video APIs ──
export const getVideos = (page = 0, size = 20) =>
  api.get(`/videos?page=${page}&size=${size}`);

export const getVideo = (id) => api.get(`/videos/${id}`);

export const getUploadUrl = (data) => api.post('/videos/upload-url', data);

export const confirmUpload = (id) => api.post(`/videos/${id}/confirm`);

export const deleteVideo = (id) => api.delete(`/videos/${id}`);

export const getStatistics = () => api.get('/videos/statistics');

// ── Analysis APIs ──
export const startAnalysis = (videoId) => api.post(`/videos/${videoId}/analyze`);

export const getAnalysisResults = (videoId) => api.get(`/videos/${videoId}/analysis`);

export const getLabels = (videoId) => api.get(`/videos/${videoId}/labels`);

export const checkJobStatus = (jobId) => api.get(`/videos/analysis/${jobId}/status`);

// ── Upload file directly to S3 via pre-signed URL ──
export const uploadToS3 = (presignedUrl, file, onProgress) => {
  return axios.put(presignedUrl, file, {
    headers: { 'Content-Type': file.type },
    onUploadProgress: (e) => {
      if (onProgress && e.total) {
        onProgress(Math.round((e.loaded * 100) / e.total));
      }
    },
  });
};

export default api;
