import { useState, useEffect } from 'react';
import { getVideos, deleteVideo, startAnalysis, getLabels } from '../services/api';
import { Video, Trash2, Search, Play, Tag } from 'lucide-react';
import useToast from '../hooks/useToast';

export default function VideosPage() {
  const [videos, setVideos] = useState([]);
  const [loading, setLoading] = useState(true);
  const [selectedVideo, setSelectedVideo] = useState(null);
  const [labels, setLabels] = useState([]);
  const [analyzing, setAnalyzing] = useState(null);
  const { addToast, ToastContainer } = useToast();

  useEffect(() => { loadVideos(); }, []);

  const loadVideos = async () => {
    try {
      const res = await getVideos(0, 50);
      setVideos(res.data.content || []);
    } catch (err) {
      addToast('Video listesi yüklenemedi', 'error');
    } finally { setLoading(false); }
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Bu videoyu silmek istediğinize emin misiniz?')) return;
    try {
      await deleteVideo(id);
      setVideos(prev => prev.filter(v => v.id !== id));
      if (selectedVideo?.id === id) setSelectedVideo(null);
      addToast('Video silindi', 'success');
    } catch { addToast('Silme başarısız', 'error'); }
  };

  const handleAnalyze = async (video) => {
    setAnalyzing(video.id);
    try {
      await startAnalysis(video.id);
      addToast('Analiz başlatıldı!', 'info');
      loadVideos();
    } catch (err) {
      addToast('Analiz başlatılamadı', 'error');
    } finally { setAnalyzing(null); }
  };

  const handleViewLabels = async (video) => {
    setSelectedVideo(video);
    try {
      const res = await getLabels(video.id);
      setLabels(res.data || []);
    } catch { setLabels([]); }
  };

  if (loading) return <div className="loading-overlay"><div className="spinner"></div></div>;

  return (
    <div>
      <ToastContainer />
      <div className="page-header">
        <h2>🎬 Videolar</h2>
        <p>Yüklenen videoları yönetin ve analiz edin</p>
      </div>
      {videos.length === 0 ? (
        <div className="card"><div className="empty-state"><Video size={64} /><h3>Henüz video yok</h3></div></div>
      ) : (
        <div style={{ display: 'flex', gap: 24, flexWrap: 'wrap' }}>
          <div style={{ flex: selectedVideo ? '0 0 55%' : '1', minWidth: 0 }}>
            <div className="video-grid">
              {videos.map(video => (
                <div className="video-card" key={video.id}>
                  <div className="video-thumbnail"><Video size={40} /></div>
                  <div className="video-card-body">
                    <h4>{video.title}</h4>
                    <div className="video-meta">
                      <span>{formatSize(video.fileSize)}</span>
                      <span className={`status-badge ${video.status?.toLowerCase()}`}>
                        {{ PENDING:'Bekliyor', UPLOADED:'Yüklendi', PROCESSING:'İşleniyor', READY:'Hazır', ERROR:'Hata' }[video.status] || video.status}
                      </span>
                    </div>
                    <div className="video-card-actions">
                      {(video.status === 'UPLOADED' || video.status === 'READY') && (
                        <button className="btn btn-primary btn-sm" onClick={() => handleAnalyze(video)} disabled={analyzing === video.id}>
                          <Search size={14} /> {analyzing === video.id ? '...' : 'Analiz'}
                        </button>
                      )}
                      {video.status === 'READY' && (
                        <button className="btn btn-secondary btn-sm" onClick={() => handleViewLabels(video)}>
                          <Tag size={14} /> Etiketler
                        </button>
                      )}
                      {video.streamUrl && (
                        <a href={video.streamUrl} target="_blank" rel="noopener noreferrer" className="btn btn-secondary btn-sm"><Play size={14} /></a>
                      )}
                      <button className="btn btn-danger btn-sm" onClick={() => handleDelete(video.id)}><Trash2 size={14} /></button>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          </div>
          {selectedVideo && (
            <div style={{ flex: '0 0 40%', minWidth: 300 }}>
              <div className="card" style={{ position: 'sticky', top: 32 }}>
                <div className="card-header">
                  <h3>🏷️ Etiketler — {selectedVideo.title}</h3>
                  <button className="btn btn-secondary btn-sm" onClick={() => setSelectedVideo(null)}>Kapat</button>
                </div>
                <div className="card-body">
                  {labels.length === 0 ? (
                    <div className="empty-state"><Tag size={48} /><h3>Etiket yok</h3></div>
                  ) : (
                    <div className="labels-cloud">
                      {labels.map((l, i) => (
                        <div className="label-tag" key={i}>
                          <span>{l.labelName}</span>
                          <span className="confidence">{l.confidence?.toFixed(1)}%</span>
                        </div>
                      ))}
                    </div>
                  )}
                </div>
              </div>
            </div>
          )}
        </div>
      )}
    </div>
  );
}

function formatSize(b) {
  if (!b) return '-';
  const u = ['B','KB','MB','GB']; let i=0, s=b;
  while (s>=1024 && i<u.length-1) { s/=1024; i++; }
  return `${s.toFixed(1)} ${u[i]}`;
}
