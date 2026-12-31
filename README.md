# CampusConnect (Sprint 2)

Android app (Kotlin) with Firebase Authentication and Firestore.

## How to run
1. Create a Firebase project and add an Android app with package `com.campusconnect`.
2. Put `google-services.json` in the `app` folder.
3. Enable Email/Password login and create a Firestore database.
4. Publish `firestore.rules` in Firestore > Rules.
5. Save a service account key as `seed/serviceAccountKey.json` (never upload it).
6. In PowerShell:
   `cd seed`
   `npm.cmd install`
   `$env:SEED_PASSWORD="your-password"; node seed.js`
7. Open the project in Android Studio (JDK 17), sync and run.

Test accounts: admin `cctest0@student.umt.edu.pk`, student `cctest1@student.umt.edu.pk`.

## Who did what
| Work | Branch | Done by |
|---|---|---|
| Login, profile, dashboard, rules, seed data | main | tayyabazeemi415-lgtm |
| Academic feed | feature/feed | tayyabazeemi415-lgtm |
| Resource library | feature/resources | tayyabazeemi415-lgtm |
| Course Q&A | feature/qa | tayyabazeemi415-lgtm |
| Community issues | feature/issues | tayyabazeemi415-lgtm |
ir,I completed Sprint 2 by myself because my team members did not contribute.
