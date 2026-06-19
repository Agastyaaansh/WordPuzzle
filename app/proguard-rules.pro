# Hilt
-keepattributes *Annotation*
-keepclassmembers,allowobfuscation class * {
    @javax.inject.* <fields>;
    @dagger.* <fields>;
}

# Gson
-keepattributes Signature
-keepattributes *Annotation*
-dontwarn sun.misc.**
-keep class com.wordpuzzle.game.data.model.** { *; }
-keep class * extends com.google.gson.TypeAdapter
-keep class * implements com.google.gson.TypeAdapterFactory
-keep class * implements com.google.gson.JsonSerializer
-keep class * implements com.google.gson.JsonDeserializer

# DataStore
-keepclassmembers class * extends com.google.protobuf.GeneratedMessageLite* {
    <fields>;
}
