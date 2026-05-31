import { BrowserRouter, Routes, Route, NavLink } from 'react-router-dom';
import { LayoutDashboard, Upload, Film, Radio } from 'lucide-react';
import Dashboard from './pages/Dashboard';
import UploadPage from './pages/UploadPage';
import VideosPage from './pages/VideosPage';
import LiveStream from './pages/LiveStream';
import './index.css';

export default function App() {
  return (
    <BrowserRouter>
      <div className="app-layout">
        {/* Sidebar */}
        <aside className="sidebar">
          <div className="sidebar-logo">
            <div className="logo-icon">🎥</div>
            <h1>VideoStream</h1>
          </div>
          <nav className="sidebar-nav">
            <NavLink to="/" end className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
              <LayoutDashboard size={20} /> Dashboard
            </NavLink>
            <NavLink to="/upload" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
              <Upload size={20} /> Video Yükle
            </NavLink>
            <NavLink to="/videos" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
              <Film size={20} /> Videolar
            </NavLink>
            <NavLink to="/live" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
              <Radio size={20} /> Canlı Akış
            </NavLink>
          </nav>
          <div style={{ padding: '16px 8px', borderTop: '1px solid var(--border)', marginTop: 'auto' }}>
            <p style={{ color: 'var(--text-muted)', fontSize: '0.75rem' }}>
              AWS Rekognition • WebRTC<br />Spring Boot • PostgreSQL
            </p>
          </div>
        </aside>

        {/* Main Content */}
        <main className="main-content">
          <Routes>
            <Route path="/" element={<Dashboard />} />
            <Route path="/upload" element={<UploadPage />} />
            <Route path="/videos" element={<VideosPage />} />
            <Route path="/live" element={<LiveStream />} />
          </Routes>
        </main>
      </div>
    </BrowserRouter>
  );
}
