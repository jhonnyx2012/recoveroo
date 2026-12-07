# Preserve source file names and line numbers for Play Console / Android Vitals crash reports
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Preserve Kotlin metadata and generic signatures needed by serialization and coroutines
-keepattributes Signature,InnerClasses,EnclosingMethod,RuntimeVisibleAnnotations,AnnotationDefault

# Type-safe Navigation Compose routes (@Serializable) and JSON seed DTOs
-keep,includedescriptorclasses class com.jhonnyb.recoveroo.navigation.** { *; }
-keep,includedescriptorclasses class com.jhonnyb.recoveroo.data.seed.** { *; }

# Keep Room3 generated database constructors and implementations
-keep class * extends androidx.room3.RoomDatabase { *; }
-keep class * implements androidx.room3.RoomDatabaseConstructor { *; }
