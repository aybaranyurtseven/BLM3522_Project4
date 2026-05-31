import { useState, useRef, useEffect } from 'react';
import { Video, VideoOff, Mic, MicOff } from 'lucide-react';

export default function LiveStream() {
  const [streaming, setStreaming] = useState(false);
  const [muted, setMuted] = useState(false);
  const videoRef = useRef(null);
  const streamRef = useRef(null);

  const startStream = async () => {
    try {
      const stream = await navigator.mediaDevices.getUserMedia({
        video: { width: 1280, height: 720 },
        audio: true,
      });
      streamRef.current = stream;
      if (videoRef.current) videoRef.current.srcObject = stream;
      setStreaming(true);
    } catch (err) {
      alert('Kamera erişimi reddedildi: ' + err.message);
    }
  };

  const stopStream = () => {
    if (streamRef.current) {
      streamRef.current.getTracks().forEach(t => t.stop());
      streamRef.current = null;
    }
    if (videoRef.current) videoRef.current.srcObject = null;
    setStreaming(false);
  };

  const toggleMute = () => {
    if (streamRef.current) {
      streamRef.current.getAudioTracks().forEach(t => { t.enabled = !t.enabled; });
      setMuted(!muted);
    }
  };

  useEffect(() => { return () => stopStream(); }, []);

  return (
    <div>
      <div className="page-header">
        <h2>📹 Canlı Akış</h2>
        <p>WebRTC ile canlı video akışı — kamera demo</p>
      </div>
      <div className="card">
        <div className="card-body">
          <div className="stream-container">
            <video ref={videoRef} autoPlay playsInline muted className="stream-video"
              style={{ background: streaming ? '#000' : 'var(--bg-secondary)' }} />
            {!streaming && (
              <div style={{
                position: 'absolute', inset: 0, display: 'flex', flexDirection: 'column',
                alignItems: 'center', justifyContent: 'center', color: 'var(--text-muted)',
              }}>
                <Video size={48} style={{ marginBottom: 12, opacity: 0.3 }} />
                <p>Akışı başlatmak için aşağıdaki butona tıklayın</p>
              </div>
            )}
          </div>
          <div className="stream-controls">
            {!streaming ? (
              <button className="stream-btn start" onClick={startStream} title="Akışı Başlat">
                <Video size={22} />
              </button>
            ) : (
              <>
                <button className="stream-btn stop" onClick={stopStream} title="Akışı Durdur">
                  <VideoOff size={22} />
                </button>
                <button className="stream-btn mute" onClick={toggleMute} title={muted ? 'Sesi Aç' : 'Sesi Kapat'}>
                  {muted ? <MicOff size={20} /> : <Mic size={20} />}
                </button>
              </>
            )}
          </div>
          <div style={{ marginTop: 24, padding: 20, background: 'var(--bg-secondary)', borderRadius: 'var(--radius-md)' }}>
            <h4 style={{ marginBottom: 8 }}>ℹ️ WebRTC Hakkında</h4>
            <p style={{ color: 'var(--text-secondary)', fontSize: '0.875rem', lineHeight: 1.7 }}>
              Bu demo, tarayıcınızın <strong>getUserMedia</strong> API'sini kullanarak kameranıza erişir.
              Tam WebRTC uygulamasında, Spring Boot WebSocket sunucusu üzerinden SDP offer/answer
              ve ICE candidate değişimi yapılarak iki eş (peer) arasında doğrudan video akışı sağlanır.
              Backend'de <code>/ws</code> endpoint'i üzerinden STOMP signaling sunucusu hazırdır.
            </p>
          </div>
        </div>
      </div>
    </div>
  );
}
