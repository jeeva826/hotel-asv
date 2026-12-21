# Hotel ASV — Android starter project

A native Android (Java) offline-first starter app with a professional green-and-white theme.

## Included in this first implementation
- Local SQLite database (`hotel_asv.db`) stored on the device
- Customer creation and customer selection during billing
- Food menu item creation
- Multi-item bill creation with quantities
- Saved order history with customer and line-item association
- Daily, rolling 7-day, and monthly sales summaries
- Dashboard with today's sales and order count

## Build an APK without installing Android Studio
This project includes `.github/workflows/build-apk.yml` for GitHub Actions.

1. Create a GitHub repository and upload the **contents** of this `hotel_asv` folder (not the ZIP file itself).
2. Make sure `.github/workflows/build-apk.yml` is included in the repository.
3. Open the repository's **Actions** tab.
4. Select **Build Hotel ASV APK**, then choose **Run workflow** (or push to `main` to trigger it automatically).
5. When the run completes, open it and download the `Hotel-ASV-debug-APK` artifact.
6. Extract the downloaded artifact ZIP on your Android phone and tap `app-debug.apk` to install. Android may ask you to allow installs from that browser or file manager.

The online build requires internet access and a GitHub account, but no Android Studio installation. A debug APK is suitable for testing; a signed release build is needed for publishing/distribution.

## Build locally
With JDK 17 and Gradle 8.9 installed, run `gradle assembleDebug` from this folder.

## Important MVP limitations
This is an initial implementation, not a production-ready POS release. GST configuration, discounts, bill printing/PDF sharing, editing/deleting records, database backup/restore, multi-item cart, and a signed release APK are not yet implemented. Test with sample data before using it for live hotel accounts. App data is stored locally; uninstalling the app or clearing its data can erase records. Add backup/restore before production use.
