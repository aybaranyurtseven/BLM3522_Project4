import { useState, useEffect } from 'react';
import { getStatistics, getVideos } from '../services/api';
import { Video, Upload, BarChart3, CheckCircle, AlertCircle, Clock } from 'lucide-react';

export default function Dashboard() {
  const [stats, setStats] = useState(null);
  const [recentVideos, setRecentVideos] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    try {
      const [statsRes, videosRes] = await Promise.all([
        getStatistics(),
        getVideos(0, 5),
      ]);
      setStats(statsRes.data);
      setRecentVideos(videosRes.data.content || []);
    } catch (err) {
      console.error('Failed to load dashboard data:', err);
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <div className="loading-overlay">
        <div className="spinner"></div>
        <p>Dashboard yükleniyor...</p>
      </div>
    );
  }

  return (
    <div>
      <div className="page-header">
        <h2>📊 Dashboard</h2>
        <p>Video akışı ve analiz sisteminize genel bakış</p>
      </div>

      {/* Stats Grid */}
      <div className="stats-grid">
        <div className="stat-card">
          <div className="stat-icon purple">
            <Video size={24} />
          </div>
          <div className="stat-info">
            <h3>{stats?.totalVideos || 0}</h3>
            <p>Toplam Video</p>
          </div>
        </div>

        <div className="stat-card">
          <div className="stat-icon cyan">
            <Upload size={24} />
          </div>
          <div className="stat-info">
            <h3>{stats?.uploadedVideos || 0}</h3>
            <p>Yüklenen</p>
          </div>
        </div>

        <div className="stat-card">
          <div className="stat-icon amber">
            <Clock size={24} />
          </div>
          <div className="stat-info">
            <h3>{stats?.processingVideos || 0}</h3>
            <p>İşleniyor</p>
          </div>
        </div>

        <div className="stat-card">
          <div className="stat-icon green">
            <CheckCircle size={24} />
          </div>
          <div className="stat-info">
            <h3>{stats?.readyVideos || 0}</h3>
            <p>Analiz Tamamlandı</p>
          </div>
        </div>

        <div className="stat-card">
          <div className="stat-icon red">
            <AlertCircle size={24} />
          </div>
          <div className="stat-info">
            <h3>{stats?.errorVideos || 0}</h3>
            <p>Hata</p>
          </div>
        </div>
      </div>

      {/* Recent Videos */}
      <div className="card">
        <div className="card-header">
          <h3>Son Yüklenen Videolar</h3>
        </div>
        <div className="card-body">
          {recentVideos.length === 0 ? (
            <div className="empty-state">
              <Video size={64} />
              <h3>Henüz video yüklenmemiş</h3>
              <p>Video yüklemek için "Video Yükle" sayfasına gidin.</p>
            </div>
          ) : (
            <table className="data-table">
              <thead>
                <tr>
                  <th>Başlık</th>
                  <th>Dosya Adı</th>
                  <th>Boyut</th>
                  <th>Durum</th>
                  <th>Tarih</th>
                </tr>
              </thead>
              <tbody>
                {recentVideos.map((video) => (
                  <tr key={video.id}>
                    <td style={{ fontWeight: 600 }}>{video.title}</td>
                    <td style={{ color: 'var(--text-muted)' }}>{video.fileName}</td>
                    <td>{formatFileSize(video.fileSize)}</td>
                    <td>
                      <span className={`status-badge ${video.status?.toLowerCase()}`}>
                        {translateStatus(video.status)}
                      </span>
                    </td>
                    <td style={{ color: 'var(--text-muted)', fontSize: '0.8rem' }}>
                      {new Date(video.createdAt).toLocaleDateString('tr-TR')}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>
      </div>
    </div>
  );
}

function formatFileSize(bytes) {
  if (!bytes) return '-';
  const units = ['B', 'KB', 'MB', 'GB'];
  let i = 0;
  let size = bytes;
  while (size >= 1024 && i < units.length - 1) {
    size /= 1024;
    i++;
  }
  return `${size.toFixed(1)} ${units[i]}`;
}

function translateStatus(status) {
  const map = {
    PENDING: 'Bekliyor',
    UPLOADED: 'Yüklendi',
    PROCESSING: 'İşleniyor',
    READY: 'Hazır',
    ERROR: 'Hata',
  };
  return map[status] || status;
}
