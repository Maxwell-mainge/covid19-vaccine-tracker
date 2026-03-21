# COVID-19 Vaccine Tracker

An Android mobile application for booking, managing and tracking COVID-19 vaccination appointments, with separate user and admin experiences.

Built with Kotlin, Firebase Authentication, and Cloud Firestore.

---

## Features

### User
- Register and login with email and password
- Password reset via email
- Book vaccination appointments at available centres with real-time slot availability
- View upcoming and past appointments with status tracking
- Cancel pending appointments
- View vaccination records in a passport-style card layout
- Edit profile (name and phone number)
- About COVID-19 health information screen
- Help & Contact screen with FAQ

### Admin
- Admin dashboard with live system statistics
- View and search all registered users
- Add vaccination records for any user
- View, confirm, complete or cancel appointments
- Provide cancellation reasons when cancelling appointments
- Manage vaccination centres (add/delete, set slot capacity)
- View per-user vaccination record history
- Admin profile management

---

## Tech Stack

| Layer | Technology |
|-------|------------|
| Language | Kotlin |
| UI | XML Layouts + Programmatic Views |
| Authentication | Firebase Authentication |
| Database | Cloud Firestore |
| Session Management | SharedPreferences |
| Min SDK | API 24 (Android 7.0) |
| Target SDK | API 34 |

---

## Project Structure

```
app/src/main/
├── java/com/max/vaccinetracker/
│   ├── models/
│   │   ├── User.kt
│   │   ├── Appointment.kt
│   │   ├── VaccinationRecord.kt
│   │   └── VaccinationCenter.kt
│   ├── utils/
│   │   ├── DataManager.kt        # All Firestore CRUD operations
│   │   └── SessionManager.kt     # Login session via SharedPreferences
│   ├── ui/
│   │   ├── auth/                 # Login & Register
│   │   ├── user/                 # User dashboard, booking, records, profile
│   │   ├── admin/                # Admin dashboard, users, appointments, centres
│   │   ├── AboutCovidActivity.kt
│   │   └── HelpActivity.kt
│   └── MainActivity.kt           # Splash screen entry point
├── res/
│   ├── layout/                   # XML layouts
│   ├── drawable/                 # Icons and shape drawables
│   └── values/                   # Colors, strings, themes
└── AndroidManifest.xml
```

---

## Setup

### Prerequisites
- Android Studio (latest version)
- A Firebase project with Authentication and Firestore enabled
- `google-services.json` placed in the `app/` directory

### Steps
1. Clone the repository
2. Open the project in Android Studio
3. Add your `google-services.json` to `app/`
4. Set up Firestore security rules (see below)
5. Sync project with Gradle files
6. Build and run on an emulator or device (API 24+)

### Firestore Security Rules

```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /users/{userId} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
      allow read: if request.auth != null &&
                  get(/databases/$(database)/documents/users/$(request.auth.uid)).data.role == "ADMIN";
    }
    match /appointments/{appointmentId} {
      allow read, write: if request.auth != null && resource.data.userId == request.auth.uid;
      allow read, write: if request.auth != null &&
                         get(/databases/$(database)/documents/users/$(request.auth.uid)).data.role == "ADMIN";
    }
    match /vaccination_records/{recordId} {
      allow read: if request.auth != null && resource.data.userId == request.auth.uid;
      allow read, write: if request.auth != null &&
                         get(/databases/$(database)/documents/users/$(request.auth.uid)).data.role == "ADMIN";
    }
    match /vaccination_centers/{centerId} {
      allow read: if request.auth != null;
      allow write: if request.auth != null &&
                   get(/databases/$(database)/documents/users/$(request.auth.uid)).data.role == "ADMIN";
    }
  }
}
```

---

## Admin Account Setup

Create an admin account by registering normally through the app, then manually set `"role": "ADMIN"` on that user's document in the Firestore console.

> **Note:** Do not commit admin credentials to the repository.

---

## Future Enhancements

- Push notifications for appointment reminders
- PDF export of vaccination certificate
- QR code generation for digital certificates
- Dark mode
- Multi-language support (Swahili, English)

---

## Requirements

- Android Studio with Kotlin support
- Minimum SDK: API 24 (Android 7.0)
- Target SDK: API 34
- Active internet connection (Firebase)

---

## License

Educational project — Introduction to Mobile Programming, CUEA.

## Author

Maxwell Mainge — March 2026
