# Add project specific ProGuard rules here.
# Keep Ktor classes
-keep class io.ktor.** { *; }
-keep class kotlinx.serialization.** { *; }
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

# Keep serializable classes
-keepclassmembers class com.analogpromptbox.data.api.** {
    *;
}
-keepclassmembers class com.analogpromptbox.domain.model.** {
    *;
}
