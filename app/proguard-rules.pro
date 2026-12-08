-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

-keepclassmembers class * implements android.speech.RecognitionListener {
    public *;
}

# Google ML Kit Translate
-keep class com.google.mlkit.nl.translate.** { *; }
