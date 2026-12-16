# PHUN-DING SCORE

A privacy first, offline-first student mark calculator for high-school and university students, in keeping track of assignments and term marks.

## What it does

- Calculate weighted current marks and the minimum exam mark needed to reach a target.
- Supports multiple assessments with weights.
- Lets students enter an exam/test date and shows a countdown.
- Gives a clear risk warning when the target/pass mark is in danger.
- Stores data locally on the device only.
- No account, backend, analytics, payments or personal-health data.
- Inclues a simple subject/course dashboard.
- Export/share is intentionally not included in v1 so no unecessary permisssions are requested.

## Run 

1. Install Node.js LTS
2. Open a terminal in this folder.
3. Run:
    npm install
4. Start:
    npm start
5. Use the Expo terminal options to open Android/iOS, or press `w` for web.

For Android Studio emulator:
    npm run android

For iOS simulator (macOS):
    npm run ios

For browser:
    npm run web

## Tests

Run:
    npm test

## Privacy/security

There are no API keys, passwords, tokens, backend URLs, or secrets in this project.
All student data is kept locally with AsyncStorage. Since v1 does not handle sensitive personal/financial/health information, encrypted database storage is not required by the stated specification.
Neverthelessm the app deliberately stores the minimum information for its features.

## Design

The app is optimised for one-handed use and small screens. It uses large controls, high contrast text, readable labels, and human readable validation messages.

## Important

The included notification feature is local-device scheduling only. No network is used.

## DINISO GWABENI