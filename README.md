# Universal Yoga Admin App

The Universal Yoga Admin App is an Android application built in Java to help administrators manage yoga classes. Admins can add new classes, update class details, and store them in Firebase Firestore. This app is designed for internal use by studio staff.

## 📱 Features

- Add new yoga classes with:
  - Type (e.g., Hatha, Vinyasa)
  - Day & Time
  - Duration
  - Capacity
  - Price
  - Description
- Store class data in Firebase Firestore
- Simple and clean interface for fast data entry

## 🔧 Tools & Technologies

- Android Studio (Java)
- Firebase Firestore
- Material Components
- XML UI layouts

## 🚀 Getting Started

### Prerequisites

- Android Studio installed
- Firebase project with Firestore enabled
- Google Services JSON (`google-services.json`) in `app/` directory

### Installation

1. Clone this repository or copy project files into Android Studio.
2. Add your `google-services.json` file to `app/` folder.
3. Sync Gradle and build the project.
4. Run on a connected device or emulator.

### Firebase Configuration

Ensure you have correctly set up your Firestore rules. A basic example:

```js
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /classes/{document=**} {
      allow read, write: if true; // For testing only
    }
  }
}
