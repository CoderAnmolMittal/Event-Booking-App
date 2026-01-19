## Event Registration & QR Ticketing

Kotlin + Jetpack Compose MVVM app backed by Firebase. Supports user registrations, QR ticket generation, and admin-only event management with ticket scanning.

### Features
- Google Sign-In (Firebase Auth)
- Firestore events/registrations with role-based access
- Firebase Storage image uploads
- QR generation (ZXing) and CameraX + MLKit scanning
- Admin dashboard: add events, view registrations, scan tickets

### Setup
1. Create a Firebase project and enable Google Sign-In.
2. Download `google-services.json` into `app/`.
3. In `app/src/main/res/values/strings.xml`, replace `default_web_client_id` with your OAuth client ID from Firebase console.
4. Sync Gradle. The project uses Hilt, Compose Navigation, CameraX, ML Kit, Coil, and Firebase BOM.
5. Deploy security rules from `firebase.rules`.

### Firebase Collections
```
users/{userId}: { email, role }
events/{eventId}: { title, description, imageUrl, capacity, registeredCount, date, createdBy }
registrations/{registrationId}: { eventId, userId, email, qrToken, scanned, createdAt }
```

### Run
- Build & run from Android Studio Arctic/Koala+.
- Login with Google, browse events, register to get QR. Admin role unlocks dashboard, add event, and scan flows.
