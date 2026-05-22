# Android Production Build Guide

This guide covers creating a production-ready Android APK/AAB for the Drama Platform app.

## 1. Prepare Production Configuration

### 1.1 Update API Base URL

Edit `android/app/src/main/java/com/drama/app/di/NetworkModule.kt`:

```kotlin
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    
    // Production URL - Update this before building
    private const val BASE_URL = "https://drama-app.com/api/"
    
    // ... rest of the module
}
```

Alternatively, use BuildConfig for different environments:

```kotlin
private const val BASE_URL = if (BuildConfig.DEBUG) {
    "http://10.0.2.2:8080/api/"  // Emulator localhost
} else {
    "https://drama-app.com/api/"  // Production
}
```

### 1.2 Create Production Build Type

In `android/app/build.gradle.kts`:

```kotlin
android {
    // ...
    
    buildTypes {
        getByName("release") {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            
            buildConfigField("String", "BASE_URL", "\"https://drama-app.com/api/\"")
        }
        
        getByName("debug") {
            isMinifyEnabled = false
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
            
            buildConfigField("String", "BASE_URL", "\"http://10.0.2.2:8080/api/\"")
        }
    }
}
```

## 2. Generate Signed Keystore

### 2.1 Create Keystore

```bash
# Navigate to android project directory
cd android

# Generate keystore
keytool -genkey -v -keystore drama-release.keystore \
    -alias drama-platform \
    -keyalg RSA \
    -keysize 2048 \
    -validity 10000 \
    -storepass YOUR_STORE_PASSWORD \
    -keypass YOUR_KEY_PASSWORD
```

Follow the prompts:
- First and Last Name: Drama Platform Team
- Organizational Unit: Development
- Organization: Drama Platform
- City/Locality: Beijing
- State/Province: Beijing
- Country Code: CN

### 2.2 Secure Keystore

```bash
# Create keystore directory (DO NOT commit this to git)
mkdir -p ~/.keystores
mv drama-release.keystore ~/.keystores/

# Set permissions
chmod 600 ~/.keystores/drama-release.keystore
```

### 2.3 Backup Keystore

**IMPORTANT**: Backup your keystore file securely! You cannot update the app without it.

```bash
# Backup to secure location (external drive, cloud storage, etc.)
cp ~/.keystores/drama-release.keystore /path/to/backup/location/
```

## 3. Configure Signing

### 3.1 Create keystore.properties

Create `android/keystore.properties` (add to .gitignore):

```properties
storeFile=/home/your-user/.keystores/drama-release.keystore
storePassword=YOUR_STORE_PASSWORD
keyAlias=drama-platform
keyPassword=YOUR_KEY_PASSWORD
```

### 3.2 Update build.gradle.kts

Edit `android/app/build.gradle.kts`:

```kotlin
import java.util.Properties
import java.io.FileInputStream

// Load keystore properties
val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = Properties()
if (keystorePropertiesFile.exists()) {
    keystoreProperties.load(FileInputStream(keystorePropertiesFile))
}

android {
    // ...
    
    signingConfigs {
        create("release") {
            storeFile = file(keystoreProperties.getProperty("storeFile") ?: "")
            storePassword = keystoreProperties.getProperty("storePassword") ?: ""
            keyAlias = keystoreProperties.getProperty("keyAlias") ?: ""
            keyPassword = keystoreProperties.getProperty("keyPassword") ?: ""
        }
    }
    
    buildTypes {
        getByName("release") {
            signingConfig = signingConfigs.getByName("release")
            // ... other config
        }
    }
}
```

### 3.3 Add to .gitignore

Edit `android/.gitignore`:

```gitignore
# Keystore files (NEVER commit these!)
keystore.properties
*.jks
*.keystore

# ... existing entries
```

## 4. Configure ProGuard

### 4.1 Update proguard-rules.pro

Edit `android/app/proguard-rules.pro`:

```proguard
# Keep Kotlin data classes
-keep class com.drama.app.data.model.** { *; }

# Keep Retrofit interfaces
-keep interface com.drama.app.data.remote.** { *; }

# Keep Room database classes
-keep class com.drama.app.data.local.** { *; }

# Keep Compose preview functions
-keep class * extends androidx.compose.ui.tooling.preview.PreviewProvider

# ExoPlayer
-keep class com.google.android.exoplayer2.** { *; }
-dontwarn com.google.android.exoplayer2.**

# OkHttp and Retrofit
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn retrofit2.**

# Gson
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.google.gson.** { *; }
-keep class * implements com.google.gson.TypeAdapterFactory
-keep class * implements com.google.gson.JsonSerializer
-keep class * implements com.google.gson.JsonDeserializer

# Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}

# Keep SSE-related classes
-keep class com.drama.app.data.remote.sse.** { *; }
-keep class okhttp3.sse.** { *; }
```

## 5. Build Release APK

### 5.1 Clean and Build

```bash
cd android

# Clean project
./gradlew clean

# Build release APK
./gradlew assembleRelease

# APK will be at:
# app/build/outputs/apk/release/app-release.apk
```

### 5.2 Verify APK

```bash
# Check APK signature
apksigner verify --print-certs app/build/outputs/apk/release/app-release.apk

# Check APK info
aapt dump badging app/build/outputs/apk/release/app-release.apk | head -20

# Install and test on device
adb install app/build/outputs/apk/release/app-release.apk
```

## 6. Build Android App Bundle (AAB)

### 6.1 Build AAB

```bash
cd android

# Build AAB (required for Play Store)
./gradlew bundleRelease

# AAB will be at:
# app/build/outputs/bundle/release/app-release.aab
```

### 6.2 Test AAB Locally

```bash
# Install bundletool
brew install bundletool  # macOS
# or download from GitHub

# Generate APKs from AAB
bundletool build-apks --bundle=app/build/outputs/bundle/release/app-release.aab \
    --output=app-release.apks \
    --ks=~/.keystores/drama-release.keystore \
    --ks-pass=pass:YOUR_STORE_PASSWORD \
    --ks-key-alias=drama-platform \
    --key-pass=pass:YOUR_KEY_PASSWORD

# Install on connected device
bundletool install-apks --apks=app-release.apks
```

## 7. Pre-Release Checklist

### 7.1 Configuration Check

- [ ] BASE_URL points to production server
- [ ] Debug logging disabled
- [ ] Analytics/tracking configured (if applicable)
- [ ] App version and version code updated
- [ ] App icon and splash screen correct
- [ ] All API endpoints tested with production server

### 7.2 Code Quality Check

- [ ] All TODO comments resolved or documented
- [ ] No hardcoded test data
- [ ] No debug flags enabled
- [ ] ProGuard rules tested
- [ ] Release build runs without crashes

### 7.3 Testing Check

- [ ] Install APK on physical device
- [ ] Test all major features:
  - [ ] Series list loads
  - [ ] Video playback works
  - [ ] Highlights display correctly
  - [ ] Branch selection works
  - [ ] AI generation functions
  - [ ] SSE streaming works over HTTPS
- [ ] Test on different Android versions (8.0+)
- [ ] Test on different screen sizes
- [ ] Test network failure scenarios
- [ ] Test offline functionality

### 7.4 Security Check

- [ ] Keystore backed up securely
- [ ] keystore.properties not in version control
- [ ] No sensitive data in code
- [ ] HTTPS enforced (no HTTP endpoints)

## 8. Version Management

### 8.1 Update Version

Edit `android/app/build.gradle.kts`:

```kotlin
android {
    defaultConfig {
        applicationId = "com.drama.app"
        minSdk = 26
        targetSdk = 34
        versionCode = 1       // Increment for each release
        versionName = "1.0.0" // Update version string
    }
}
```

### 8.2 Version Naming Convention

- versionName: `major.minor.patch` (e.g., `1.0.0`)
- versionCode: Increment by 1 for each release (must always increase)

```kotlin
// Example for version 1.1.0
versionCode = 2
versionName = "1.1.0"

// Example for version 2.0.0
versionCode = 3
versionName = "2.0.0"
```

## 9. Distribution

### 9.1 Internal Distribution

```bash
# Share APK directly
# Upload to: Google Drive, GitHub Releases, etc.

# Generate installable APK
./gradlew assembleRelease
# Share: app/build/outputs/apk/release/app-release.apk
```

### 9.2 Play Store Distribution

1. Create Google Play Developer account ($25 one-time fee)
2. Create new app in Play Console
3. Upload AAB file
4. Fill in store listing details:
   - App name: Drama Interactive Platform
   - Short description: Interactive short drama streaming app
   - Full description: [Detailed description]
   - Screenshots: [Required sizes]
   - App icon: 512x512 PNG
   - Feature graphic: 1024x500 PNG
5. Complete content rating questionnaire
6. Set pricing and distribution
7. Submit for review

### 9.3 GitHub Release Distribution

See [Project Delivery Guide](./project-delivery.md) for detailed instructions.

## 10. Update Release Process

### 10.1 For Bug Fixes

```bash
# 1. Update version
versionCode = 2
versionName = "1.0.1"

# 2. Build new APK
./gradlew clean assembleRelease

# 3. Test thoroughly

# 4. Distribute update
```

### 10.2 For Feature Updates

```bash
# 1. Update version
versionCode = 3
versionName = "1.1.0"

# 2. Update CHANGELOG.md

# 3. Build and test

# 4. Create new GitHub release
```

## 11. Troubleshooting

### 11.1 Build Fails

```bash
# Check for lint errors
./gradlew lintRelease

# Check for dependency issues
./gradlew dependencies --configuration releaseRuntimeClasspath
```

### 11.2 Signing Errors

```bash
# Verify keystore
keytool -list -v -keystore ~/.keystores/drama-release.keystore -alias drama-platform

# Check keystore.properties paths are absolute
```

### 11.3 ProGuard Errors

```bash
# Build with detailed errors
./gradlew assembleRelease --stacktrace

# Add keep rules for any classes mentioned in errors
```

### 11.4 Install Errors

```bash
# Check if app is already installed
adb shell pm list packages | grep drama

# Uninstall previous version
adb uninstall com.drama.app

# Clean install
adb install app/build/outputs/apk/release/app-release.apk
```

## 12. Post-Release

- [ ] Test downloaded APK/AAB on multiple devices
- [ ] Verify all features work with production backend
- [ ] Monitor crash reports (if Crashlytics enabled)
- [ ] Prepare for next release cycle
