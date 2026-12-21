# Hotel ASV – Offline Android Billing

A native Android starter app using Java and SQLite. Data is stored locally on the device; no internet connection is required for normal billing.

## Included
- Dashboard with today's sales and order count
- Add and view customers
- Select an existing customer or create a new one during billing
- Add food items and prices
- Create bills with multiple food items and quantities
- Save orders with customer and line-item associations
- View recent order history
- GitHub Actions workflow to build a debug APK

## Build APK with GitHub
1. Upload/commit the complete contents of this project to the root of your `jeeva826/hotel-asv` repository.
2. Open the repository's **Actions** tab.
3. Select **Build Hotel ASV APK** and choose **Run workflow**, or push a commit to `main`.
4. When the run finishes successfully, open the run and download the `Hotel-ASV-debug-apk` artifact.
5. Extract the ZIP; install `app-debug.apk` on your Android phone. If prompted, allow installation from that source.

## Build locally
Open this folder in Android Studio and run the `app` configuration, or run `gradle assembleDebug` with JDK 17 and Gradle 8.9 installed.

## Important
This is an initial working foundation, not a production-certified POS system. The current version does not yet include GST/tax configuration, discounts, thermal/Bluetooth printing, PDF invoice sharing, edit/void/refund workflows, staff login, or backup/restore. Validate calculations and test with sample data before using it for real sales. Back up the device regularly. The debug APK is unsigned for Play Store distribution.
