import { useState, useRef } from 'react';
import { Upload, FileVideo, X } from 'lucide-react';
import { getUploadUrl, uploadToS3, confirmUpload } from '../services/api';
import useToast from '../hooks/useToast';

export default function UploadPage() {
  const [dragActive, setDragActive] = useState(false);
  const [selectedFile, setSelectedFile] = useState(null);
  const [title, setTitle] = useState('');
  const [description, setDescription] = useState('');
  const [uploading, setUploading] = useState(false);
  const [progress, setProgress] = useState(0);
  const [uploadStep, setUploadStep] = useState('');
  const fileInputRef = useRef(null);
  const { addToast, ToastContainer } = useToast();

  const handleDrag = (e) => {
    e.preventDefault();
    e.stopPropagation();
    if (e.type === 'dragenter' || e.type === 'dragover') setDragActive(true);
    else if (e.type === 'dragleave') setDragActive(false);
  };

  const handleDrop = (e) => {
    e.preventDefault();
    e.stopPropagation();
    setDragActive(false);
    const file = e.dataTransfer.files[0];
    if (file && file.type.startsWith('video/')) {
      setSelectedFile(file);
      if (!title) setTitle(file.name.replace(/\.[^/.]+$/, ''));
    } else {
      addToast('Lütfen bir video dosyası seçin', 'error');
    }
  };

  const handleFileSelect = (e) => {
    const file = e.target.files[0];
    if (file) {
      setSelectedFile(file);
      if (!title) setTitle(file.name.replace(/\.[^/.]+$/, ''));
    }
  };

  const handleUpload = async () => {
    if (!selectedFile || !title.trim()) {
      addToast('Lütfen dosya seçin ve başlık girin', 'error');
      return;
    }

    setUploading(true);
    setProgress(0);

    try {
      // Step 1: Get pre-signed upload URL
      setUploadStep('Upload URL alınıyor...');
      const urlRes = await getUploadUrl({
        title: title.trim(),
        description: description.trim(),
        fileName: selectedFile.name,
        contentType: selectedFile.type,
        fileSize: selectedFile.size,
      });

      const { videoId, uploadUrl } = urlRes.data;

      // Step 2: Upload directly to S3
      setUploadStep("S3'e yükleniyor...");
      await uploadToS3(uploadUrl, selectedFile, (pct) => setProgress(pct));

      // Step 3: Confirm upload
      setUploadStep('Upload doğrulanıyor...');
      await confirmUpload(videoId);

      setProgress(100);
      addToast('Video başarıyla yüklendi! 🎉', 'success');

      // Reset form
      setSelectedFile(null);
      setTitle('');
      setDescription('');
      setProgress(0);
      setUploadStep('');

    } catch (err) {
      console.error('Upload failed:', err);
      addToast(`Yükleme başarısız: ${err.response?.data?.message || err.message}`, 'error');
    } finally {
      setUploading(false);
    }
  };

  const removeFile = () => {
    setSelectedFile(null);
    setProgress(0);
    if (fileInputRef.current) fileInputRef.current.value = '';
  };

  return (
    <div>
      <ToastContainer />
      <div className="page-header">
        <h2>📤 Video Yükle</h2>
        <p>Video dosyanızı AWS S3'e yükleyin ve analiz için hazırlayın</p>
      </div>

      <div className="card" style={{ marginBottom: 24 }}>
        <div className="card-body">
          {/* Upload Zone */}
          <div
            className={`upload-zone ${dragActive ? 'drag-active' : ''}`}
            onDragEnter={handleDrag}
            onDragLeave={handleDrag}
            onDragOver={handleDrag}
            onDrop={handleDrop}
            onClick={() => fileInputRef.current?.click()}
          >
            <input
              ref={fileInputRef}
              type="file"
              accept="video/*"
              onChange={handleFileSelect}
              style={{ display: 'none' }}
            />
            <div className="upload-icon">
              <Upload size={28} />
            </div>
            <h3>
              Videoyu sürükleyip bırakın veya <span className="highlight">tıklayarak seçin</span>
            </h3>
            <p>MP4, AVI, MOV, WebM — Maks. 500MB</p>
          </div>

          {/* Selected File Info */}
          {selectedFile && (
            <div
              style={{
                marginTop: 20,
                padding: 16,
                background: 'var(--bg-secondary)',
                borderRadius: 'var(--radius-sm)',
                display: 'flex',
                alignItems: 'center',
                gap: 12,
              }}
            >
              <FileVideo size={24} style={{ color: 'var(--accent-primary)' }} />
              <div style={{ flex: 1 }}>
                <div style={{ fontWeight: 600, fontSize: '0.9rem' }}>
                  {selectedFile.name}
                </div>
                <div style={{ color: 'var(--text-muted)', fontSize: '0.8rem' }}>
                  {(selectedFile.size / (1024 * 1024)).toFixed(2)} MB —{' '}
                  {selectedFile.type}
                </div>
              </div>
              <button
                className="btn btn-icon btn-secondary"
                onClick={(e) => {
                  e.stopPropagation();
                  removeFile();
                }}
              >
                <X size={16} />
              </button>
            </div>
          )}

          {/* Form Fields */}
          {selectedFile && (
            <div style={{ marginTop: 24 }}>
              <div className="form-group">
                <label>Başlık *</label>
                <input
                  type="text"
                  className="form-input"
                  value={title}
                  onChange={(e) => setTitle(e.target.value)}
                  placeholder="Video başlığı"
                />
              </div>
              <div className="form-group">
                <label>Açıklama</label>
                <textarea
                  className="form-input"
                  value={description}
                  onChange={(e) => setDescription(e.target.value)}
                  placeholder="Video açıklaması (opsiyonel)"
                />
              </div>
            </div>
          )}

          {/* Progress */}
          {uploading && (
            <div style={{ marginTop: 20 }}>
              <div
                style={{
                  display: 'flex',
                  justifyContent: 'space-between',
                  marginBottom: 8,
                  fontSize: '0.85rem',
                }}
              >
                <span style={{ color: 'var(--text-secondary)' }}>{uploadStep}</span>
                <span style={{ fontWeight: 600, color: 'var(--accent-primary)' }}>
                  {progress}%
                </span>
              </div>
              <div className="progress-bar">
                <div
                  className="progress-bar-fill"
                  style={{ width: `${progress}%` }}
                ></div>
              </div>
            </div>
          )}

          {/* Upload Button */}
          {selectedFile && (
            <div style={{ marginTop: 24, display: 'flex', gap: 12 }}>
              <button
                className="btn btn-primary"
                onClick={handleUpload}
                disabled={uploading || !title.trim()}
              >
                <Upload size={16} />
                {uploading ? 'Yükleniyor...' : 'Yükle'}
              </button>
              <button
                className="btn btn-secondary"
                onClick={removeFile}
                disabled={uploading}
              >
                İptal
              </button>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
