# VoiceUp Android App

Native Android client for **AHL VoiceUp** — an employee grievance and issue-resolution app integrated with **AHL Task Manager**.

## Features
- WhatsApp OTP login (`POST /api/auth/login`, `POST /api/auth/verify-otp`) with persistent cookie-based session (`ahl_session`)
- Employee flow: raise issues, track open/closed issues, review proposed solutions, and accept/close or reject with reason
- Resolver flow: view assigned issues queue and submit solutions
- Profile, language selection (English, Hindi, Marathi), and notifications

## Tech Stack
- Kotlin + Jetpack Compose + Material 3
- Retrofit + OkHttp (`PersistentCookieJar`) + Gson
- Backend API: `https://ahl-task-manager.vercel.app/` (`release` build)

## Build Variants (`app/build.gradle.kts`)
- **`release`:** Connects to production (`https://ahl-task-manager.vercel.app/`)
- **`debug`:** Connects to local development server (`http://192.168.5.168:3000/`)

## Local Build & Test

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug assembleRelease
```

## Related Repositories
- **Backend & AHL Task Manager:** `ahl-official/ahl-task-manager`
- **Web App:** `ahl-official/helpdesk-web-app`
