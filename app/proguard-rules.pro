# ProGuard rules for SmartScan - QR & Barcode (Google Play Release Optimization)

# Allow R8 Full Mode to aggressively inline and shrink internal UI classes, view hierarchies, and lambdas.
# Keep only domain models and database entities required for Room reflection and serialization.
-keep class com.mtalha.smartscanner.core.database.entity.** { *; }
-keep class com.mtalha.smartscanner.domain.model.** { *; }
-keep class * extends androidx.lifecycle.ViewModel { <init>(...); }

# Google ML Kit Barcode Scanning
-keep class com.google.mlkit.** { *; }
-dontwarn com.google.mlkit.**

# ZXing MultiFormatWriter
-keep class com.google.zxing.** { *; }
-dontwarn com.google.zxing.**

# AndroidX CameraX Suite
-keep class androidx.camera.** { *; }
-dontwarn androidx.camera.**

# AndroidX Room & DataStore
-keep class androidx.room.** { *; }
-keep class androidx.datastore.** { *; }
-dontwarn androidx.room.**
-dontwarn androidx.datastore.**

# Dagger Hilt
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }
