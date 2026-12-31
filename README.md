# CampusConnect (Sprint 2)

## Run
1. In the Firebase console create a project and add an Android app with package `com.campusconnect`.
2. Put the downloaded `google-services.json` in `app/`.
3. Enable Authentication > Email/Password and create a Firestore database.
4. Paste `firestore.rules` into Firestore > Rules and publish.
5. Project settings > Service accounts > generate a key. Save it as `seed/serviceAccountKey.json`. Never commit it.
6. In `seed/`: `npm install`, then `SEED_PASSWORD=yourpassword node seed.js`
   (PowerShell: `$env:SEED_PASSWORD="yourpassword"; node seed.js`)
7. Open this folder in Android Studio (JDK 17), sync and run.

Admin: `cctest0@student.umt.edu.pk`. Student: `cctest1@student.umt.edu.pk`. Password: the one you set.

## Who did what (fill in truthfully)
| Feature | File | Branch | Owner |
|---|---|---|---|
| Posts and comments | features/Feed.kt | feature/feed | |
| Resource library | features/Resources.kt | feature/resources | |
| Questions and answers | features/Qa.kt | feature/qa | |
| Community issues | features/Issues.kt | feature/issues | |

Shared: login, dashboard, ListActivity, rules and seed data.

## GitHub flow
Push the shared files to `main` first, without the four feature files. Then each member, on their own account:

    git checkout main && git pull
    git checkout -b feature/feed
    git add <your feature file>
    git commit -m "Add posts and comments"
    git push -u origin feature/feed

Open a pull request and have a teammate merge it. The app builds only after all four are merged.

## Test checklist
- [ ] Register, verify email, log in, close and reopen the app
- [ ] Add, view, edit, delete in all four features
- [ ] Search and both filters
- [ ] Student cannot edit others' items or see "Manage courses"
- [ ] Admin can change an issue status
- [ ] Empty fields are rejected and delete asks first
