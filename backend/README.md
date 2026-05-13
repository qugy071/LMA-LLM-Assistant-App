# SIT305 Task 10.1 Backend

This backend supports the Android Learning Assistant app with MongoDB-backed history, profile sharing, and test-mode purchase APIs.

## Setup

```bash
cd backend
npm install
cp .env.example .env
npm run dev
```

Set `MONGODB_URI` to your MongoDB Atlas connection string. Do not commit `.env`.

For Android Emulator demos, set:

```env
PUBLIC_BASE_URL=http://10.0.2.2:3000
```

For real-device demos, use a deployed backend URL, ngrok URL, or your computer's LAN IP.

## Main Routes

- `POST /api/history`
- `GET /api/history/:userId`
- `GET /api/profile/:userId`
- `POST /api/share-profile`
- `GET /api/public-profile/:shareToken`
- `POST /api/purchase`
