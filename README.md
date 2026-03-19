# COVID-19 Vaccine Tracker - Android App

## Project Overview
A mobile application to track COVID-19 vaccination appointments and records with user authentication and admin functionality.

## Features
- User Registration & Login
- Book Vaccination Appointments
- View Vaccination Records
- Admin Dashboard (view all users, appointments, add records)
- Digital Vaccine Certificate

## Default Admin Credentials
- Email: admin@vaccine.com
- Password: admin123

## Setup Instructions

### 1. Copy Project Files
Copy all the files from this folder structure into your Android Studio project:
- Replace `app/build.gradle.kts`
- Replace `build.gradle.kts` (root)
- Replace `settings.gradle.kts`
- Copy all files in `app/src/main/` to your project's `app/src/main/`

### 2. Sync Project
- Open Android Studio
- File → Sync Project with Gradle Files
- Wait for sync to complete

### 3. Build Project
- Build → Rebuild Project
- Wait for build to complete

### 4. Run App
- Click the green "Run" button or press Shift+F10
- Select an emulator or connected device

## Project Structure
```
app/src/main/
├── java/com/max/vaccinetracker/
│   ├── models/           # Data models (User, Appointment, VaccinationRecord)
│   ├── utils/            # Utilities (DataManager, SessionManager)
│   ├── ui/
│   │   ├── auth/         # Login & Register screens
│   │   ├── user/         # User dashboard & features
│   │   └── admin/        # Admin dashboard & features
│   └── MainActivity.kt   # Entry point
├── res/
│   ├── layout/           # XML layouts
│   └── values/           # Strings, colors, themes
└── AndroidManifest.xml
```

## Data Storage
- Uses SharedPreferences with Gson for JSON serialization
- No external database required
- Data persists across app sessions

## Key Components

### Models
- **User**: User account information
- **Appointment**: Vaccination appointment details
- **VaccinationRecord**: Completed vaccination records

### Utilities
- **DataManager**: Handles all data operations (CRUD)
- **SessionManager**: Manages user login sessions

### UI Screens
1. **MainActivity**: Splash/Welcome screen
2. **LoginActivity**: User login
3. **RegisterActivity**: New user registration
4. **UserDashboardActivity**: User's main screen
5. **AdminDashboardActivity**: Admin's main screen

## Testing the App

### As Regular User:
1. Register a new account
2. Login with your credentials
3. Book an appointment
4. View your records (admin must add them)

### As Admin:
1. Login with admin credentials
2. View all users and appointments
3. Add vaccination records for users
4. View statistics

## Troubleshooting

### Build Errors
- Ensure you're using Android Studio with Kotlin support
- Check that compileSdk = 34 is supported
- Verify internet connection for Gradle sync

### Runtime Errors
- Check AndroidManifest.xml is properly configured
- Ensure all activities are registered
- Verify minimum SDK (API 24 / Android 7.0)

## Future Enhancements
- Push notifications for appointments
- QR code generation for certificates
- Export records as PDF
- Multi-language support
- Dark mode

## Requirements
- Android Studio (latest version)
- Minimum SDK: API 24 (Android 7.0)
- Target SDK: API 34
- Kotlin support

## License
Educational project for CUEA Mobile App Development course

## Author
[Maxwell Mainge]
Date: February 2026
