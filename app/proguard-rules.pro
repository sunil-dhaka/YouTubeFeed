-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
-keepattributes *Annotation*
-keep class kotlin.Metadata { *; }
-dontwarn javax.lang.model.**

# Keep WebView JS bridge methods invoked from the bundled player.html
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}

# Room entities/DAOs (Room ships its own consumer rules; these are belt-and-suspenders)
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keep @androidx.room.Dao interface *
