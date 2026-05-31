# 🎥 Video Akışı ve İşleme Uygulaması

Gerçek zamanlı video akışı yönetimi, AWS Rekognition ile video analizi (nesne tanıma, etiketleme) ve bulut tabanlı video işleme çözümlerini içeren full-stack uygulama.

## 🏗️ Mimari

```
┌─────────────────────┐     ┌──────────────────────┐     ┌──────────────────────┐
│   React Frontend    │────▶│  Spring Boot Backend │────▶│     AWS Services     │
│   (Vite + React)    │     │  (REST + WebSocket)  │     │  S3 / Rekognition    │
│                     │     │                      │     │  SNS / SQS           │
└─────────────────────┘     └──────────────────────┘     └──────────────────────┘
                                      │
                                      ▼
                              ┌──────────────┐
                              │  PostgreSQL   │
                              └──────────────┘
```

## 🛠️ Teknolojiler

| Katman | Teknoloji |
|--------|-----------|
| **Backend** | Java 17, Spring Boot 3.2, Spring Data JPA, Spring WebSocket |
| **Frontend** | React 19, Vite, Axios, React Router, Lucide Icons |
| **Veritabanı** | PostgreSQL (prod), H2 (dev) |
| **Bulut** | AWS S3, AWS Rekognition, AWS SNS/SQS |
| **Video Akışı** | WebRTC (tarayıcı kamerası + signaling) |
| **API Dökümantasyonu** | Swagger / OpenAPI 3.0 |

## 📋 Özellikler

- ✅ **Video Yükleme:** Drag & drop ile S3'e doğrudan yükleme (pre-signed URL)
- ✅ **Video Analizi:** AWS Rekognition ile nesne tanıma ve etiketleme
- ✅ **Canlı Akış:** WebRTC ile tarayıcı kamerası demo
- ✅ **Dashboard:** Video istatistikleri ve son yüklenen videolar
- ✅ **REST API:** Tam CRUD + analiz endpointleri
- ✅ **Asenkron İşleme:** SNS/SQS ile Rekognition sonuç bildirimleri

## 🚀 Kurulum

### Gereksinimler
- Java 17+
- Maven 3.8+
- Node.js 18+
- PostgreSQL 14+ (veya H2 ile dev profili)
- AWS CLI (yapılandırılmış credentials)

### Backend

```bash
cd video-streaming-app

# Dev profili ile çalıştır (H2 in-memory DB)
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Veya PostgreSQL ile:
# 1. PostgreSQL'de 'videostream' veritabanı oluşturun
# 2. application.properties içinde bağlantı bilgilerini güncelleyin
mvn spring-boot:run
```

### Frontend

```bash
cd video-streaming-app/frontend
npm install
npm run dev
```

Frontend: http://localhost:5173
Backend API: http://localhost:8080
Swagger UI: http://localhost:8080/swagger-ui.html

### AWS Yapılandırması

1. **S3 Bucket oluşturun:**
```bash
aws s3 mb s3://video-streaming-app-bucket --region eu-west-1
```

2. **application.properties dosyasını güncelleyin:**
```properties
aws.region=eu-west-1
aws.s3.bucket-name=video-streaming-app-bucket
```

3. **IAM izinleri:** Kullanıcınızın şu izinlere sahip olması gerekir:
   - `s3:PutObject`, `s3:GetObject`, `s3:DeleteObject`, `s3:HeadObject`
   - `rekognition:StartLabelDetection`, `rekognition:GetLabelDetection`
   - `sns:*`, `sqs:*` (opsiyonel — bildirim pipeline için)

## 📡 API Endpoints

### Video Yönetimi
| Method | Endpoint | Açıklama |
|--------|----------|----------|
| POST | `/api/videos/upload-url` | Pre-signed upload URL al |
| POST | `/api/videos/{id}/confirm` | Upload tamamlandı bildirimi |
| GET | `/api/videos` | Tüm videoları listele |
| GET | `/api/videos/{id}` | Video detayı |
| DELETE | `/api/videos/{id}` | Video sil |
| GET | `/api/videos/statistics` | Dashboard istatistikleri |

### Video Analizi
| Method | Endpoint | Açıklama |
|--------|----------|----------|
| POST | `/api/videos/{id}/analyze` | Analiz başlat |
| GET | `/api/videos/{id}/analysis` | Analiz sonuçları |
| GET | `/api/videos/{id}/labels` | Tespit edilen etiketler |
| GET | `/api/videos/analysis/{jobId}/status` | İş durumu |

### WebRTC Signaling (WebSocket)
- Endpoint: `ws://localhost:8080/ws`
- Mesaj tipleri: `JOIN_ROOM`, `OFFER`, `ANSWER`, `ICE_CANDIDATE`, `LEAVE_ROOM`

## 📁 Proje Yapısı

```
video-streaming-app/
├── pom.xml
├── src/main/java/com/videostream/
│   ├── VideoStreamingApplication.java
│   ├── config/          # AWS, WebSocket, CORS config
│   ├── controller/      # REST + WebSocket controllers
│   ├── service/         # İş mantığı katmanı
│   ├── model/           # JPA entity'ler
│   ├── dto/             # Data transfer nesneleri
│   ├── repository/      # JPA repository'ler
│   └── exception/       # Hata yönetimi
├── src/main/resources/
│   ├── application.properties
│   └── application-dev.properties
└── frontend/
    ├── src/
    │   ├── App.jsx          # Ana uygulama + routing
    │   ├── pages/           # Sayfa bileşenleri
    │   ├── services/        # API çağrıları
    │   └── hooks/           # React hooks
    └── index.html
```
