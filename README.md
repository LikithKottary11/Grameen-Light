# Grameen-Light

Citizen-led village streetlight monitoring and complaint management Android application.

## Problem Statement
Village streetlights often remain ON during daytime due to manual errors or remain OFF for long periods when fused, causing electricity wastage and delayed maintenance.

## Features
- Streetlight complaint reporting
- Voice-based complaint reporting
- Pole number quick search
- Google Maps streetlight tracking
- Admin complaint dashboard
- Repair status tracking
- Energy savings analytics
- CO₂ reduction monitoring
- Firebase cloud synchronization

## Technologies Used
- Kotlin
- Jetpack Compose
- Firebase Firestore
- Firebase Authentication
- Google Maps API
- MVVM Architecture
- Coroutines
- Hilt Dependency Injection
- Material Design 3

## Project Structure

```text
app/
├── data/
├── domain/
├── ui/
│   ├── admin/
│   ├── analytics/
│   ├── auth/
│   ├── dashboard/
│   ├── map/
│   └── reports/

## Setup Instructions
1. Clone repository
2. Open in Android Studio
3. Add Firebase configuration file:
   app/google-services.json
4. Add Google Maps API key
5. Sync Gradle
6. Run the application

## Screenshots
<img width="250" alt="WhatsApp Image 2026-05-15 at 3 35 28 PM (1)" src="https://github.com/user-attachments/assets/56d2e572-420e-4139-a6e9-83839be65fe9" />
<img width="250" alt="WhatsApp Image 2026-05-15 at 3 35 28 PM (2)" src="https://github.com/user-attachments/assets/6f394b6d-97af-471c-b53b-55d55a2f9ded" />
<img width="250" alt="WhatsApp Image 2026-05-15 at 3 35 26 PM (1)" src="https://github.com/user-attachments/assets/5db15007-af69-4d4a-82c8-3767276056d1" />
<img width="250" alt="WhatsApp Image 2026-05-15 at 3 35 27 PM (2)" src="https://github.com/user-attachments/assets/cd046d01-42d1-4d19-b630-7e345a0e1e24" />
<img width="250" alt="WhatsApp Image 2026-05-15 at 3 35 27 PM" src="https://github.com/user-attachments/assets/0f8f069e-c854-4116-a8f6-761e4502a832" />
<img width="250" alt="WhatsApp Image 2026-05-15 at 3 35 28 PM" src="https://github.com/user-attachments/assets/9a5f646e-56bf-4ab3-9329-d224db9cfd11" />
<img width="250" alt="WhatsApp Image 2026-05-15 at 3 35 26 PM" src="https://github.com/user-attachments/assets/61842b19-7dad-4f6d-954a-4acee407f0a8" />

## APK Download
[Download APK](https://drive.google.com/file/d/19aujM_QNRmS9f_Yn6biANGU1xHlG2Nw0/view?usp=drive_link)

## Future Enhancements
- Villager feedback system
- Push notifications
- GPS nearest pole detection
- Photo-based complaint reporting
- AI-based fault prediction
