# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.kts.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile
-printseeds /home/t-e-s/seeds.txt
# Retrofit does reflection on generic parameters. InnerClasses is required to use Signature and
# EnclosingMethod is required to use InnerClasses.
-keepattributes Signature, InnerClasses, EnclosingMethod

# Retrofit does reflection on method and parameter annotations.
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations

# Keep annotation default values (e.g., retrofit2.http.Field.encoded).
-keepattributes AnnotationDefault

# Retain service method parameters when optimizing.
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}

# Ignore JSR 305 annotations for embedding nullability information.
-dontwarn javax.annotation.**

# Guarded by a NoClassDefFoundError try/catch and only used when on the classpath.
-dontwarn kotlin.Unit

# Top-level functions that can only be used by Kotlin.
-dontwarn retrofit2.KotlinExtensions
-dontwarn retrofit2.KotlinExtensions$*

# With R8 full mode, it sees no subtypes of Retrofit interfaces since they are created with a Proxy
# and replaces all potential values with null. Explicitly keeping the interfaces prevents this.
-if interface * { @retrofit2.http.* <methods>; }
-keep,allowobfuscation interface <1>

# Keep generic signature of Call, Response (R8 full mode strips signatures from non-kept items).
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response

# With R8 full mode generic signatures are stripped for classes that are not
# kept. Suspend functions are wrapped in continuations where the type argument
# is used.
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation
# JSR 305 annotations are for embedding nullability information.
-dontwarn javax.annotation.**

# A resource is loaded with a relative path so the package of this class must be preserved.
-adaptresourcefilenames okhttp3/internal/publicsuffix/PublicSuffixDatabase.gz

# Animal Sniffer compileOnly dependency to ensure APIs are compatible with older versions of Java.
-dontwarn org.codehaus.mojo.animal_sniffer.*

# OkHttp platform used only on JVM and when Conscrypt and other security providers are available.
-dontwarn okhttp3.internal.platform.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
## Bottom Navigation
-keep public class com.google.android.material.bottomnavigation.* { *; }

-keep class androidx.lifecycle.** { *; }
-keepattributes *Annotation*
-dontwarn sun.misc.**
# Application classes that will be serialized/deserialized over Gson
-keep class com.google.gson.examples.android.model.** { <fields>; }

# Prevent proguard from stripping interface information from TypeAdapter, TypeAdapterFactory,
# JsonSerializer, JsonDeserializer instances (so they can be used in @JsonAdapter)
-keep class * extends com.google.gson.TypeAdapter
-keep class * implements com.google.gson.TypeAdapterFactory
-keep class * implements com.google.gson.JsonSerializer
-keep class * implements com.google.gson.JsonDeserializer

# Prevent R8 from leaving Data object members always null
-keepclassmembers,allowobfuscation class * {
  @com.google.gson.annotations.SerializedName <fields>;
}

# Retain generic signatures of TypeToken and its subclasses with R8 version 3.0 and higher.
-keep,allowobfuscation,allowshrinking class com.google.gson.reflect.TypeToken
-keep,allowobfuscation,allowshrinking class * extends com.google.gson.reflect.TypeToken
# in order to provide the most meaningful crash reports, add the following line:
-keepattributes SourceFile,LineNumberTable
# If you are using custom exceptions, add this line so that custom exception types are skipped during obfuscation:
-keep public class * extends java.lang.Exception


# To prevent obfusticating model classes
-keep class com.mnasat.nashmi.courier.domain.models.responses.* { *; }
-keep class com.mnasat.nashmi.courier.domain.models.requests.* { *; }
-keep class com.mnasat.nashmi.courier.domain.models.compensation.* { *; }
-keep class com.mnasat.nashmi.courier.domain.models.compensation.create.* { *; }
-keep class com.mnasat.nashmi.courier.domain.models.compensation.create.response.* { *; }
-keep class com.mnasat.nashmi.courier.domain.models.compensation.create.request.* { *; }
-keep class com.mnasat.nashmi.courier.domain.models.compensation.details.* { *; }
-keep class com.mnasat.nashmi.courier.domain.models.compensation.list.* { *; }
-keep class com.mnasat.nashmi.courier.domain.models.compensation.myOrdersToday.* { *; }
-keep class com.mnasat.nashmi.courier.domain.models.compensation.policy.* { *; }
-keep class com.mnasat.nashmi.courier.domain.models.compensation.questions.* { *; }
-keep class com.mnasat.nashmi.courier.domain.models.segment_reward.* { *; }
#order_history
-keep class com.mnasat.nashmi.courier.data.datasource.remote.orders.order_history.* { *; }
-keep class com.mnasat.nashmi.courier.data.datasource.remote.orders.order_history_details.* { *; }
# Banking accounts
-keep class com.mnasat.nashmi.courier.data.finance.bank_accounts.dto.* { *; }
-keep class com.mnasat.nashmi.courier.data.finance.bank_accounts.dto.primaryAccount.* { *; }

-keep class com.mnasat.nashmi.courier.presentation.models.* { *; }
-keep class com.mnasat.nashmi.courier.presentation.models.rewards.* { *; }
#premiumProgram
-keep class com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto.* { *; }
-keep class com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.* { *; }
#remote.configrations
-keep class com.mnasat.nashmi.courier.data.remote.configrations.* { *; }
#loyalty
-keep class com.mnasat.nashmi.courier.data.finance.loyalty.dto.badges.* { *; }
-keep class com.mnasat.nashmi.courier.data.finance.loyalty.dto.my_points.* { *; }
-keep class com.mnasat.nashmi.courier.data.finance.loyalty.dto.points_history.* { *; }
-keep class com.mnasat.nashmi.courier.data.finance.loyalty.dto.redeempoint.* { *; }
#data.models.responses
-keep class com.mnasat.nashmi.courier.data.models.responses.* { *; }


#signalr socket
 -keep class com.microsoft.signalr.** { *; }
 -keep interface com.microsoft.signalr.** { *; }

#kotlinx
-keepnames class kotlinx.** { *; }

#InterCom
-keep class io.intercom.android.** { *; }
-keep class com.intercom.** { *; }
# shared preference
-optimizationpasses 5
-dontusemixedcaseclassnames
-verbose
-optimizations !code/simplification/arithmetic,!field/*,!class/merging/*

-keep public class * extends android.app.Activity
-keep public class * extends android.app.Application
-keep public class * extends android.app.Service
-keep public class * extends android.content.BroadcastReceiver
-keep public class * extends android.content.ContentProvider
-keep public class * extends android.app.backup.BackupAgentHelper
-keep public class * extends android.preference.Preference

-keepclasseswithmembernames class * {
    native <methods>;
}

-keepclasseswithmembers class * {
    public <init>(android.content.Context, android.util.AttributeSet);
}

-keepclasseswithmembers class * {
    public <init>(android.content.Context, android.util.AttributeSet, int);
}

-keepclassmembers class * extends android.app.Activity {
   public void *(android.view.View);
}

-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

-keep class * implements android.os.Parcelable {
  public static final android.os.Parcelable$Creator *;
}

# for huawi services
     -ignorewarnings
     -keepattributes *Annotation*
     -keepattributes Exceptions
     -keepattributes InnerClasses
     -keepattributes Signature
     -keepattributes SourceFile,LineNumberTable
     -keep class com.huawei.hianalytics.**{*;}
     -keep class com.huawei.updatesdk.**{*;}
     -keep class com.huawei.hms.**{*;}


# When editing this file, update the following files as well:
# - META-INF/com.android.tools/proguard/coroutines.pro
# - META-INF/com.android.tools/r8/coroutines.pro

# ServiceLoader support
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}

# Most of volatile fields are updated with AFU and should not be mangled
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}

# Same story for the standard library's SafeContinuation that also uses AtomicReferenceFieldUpdater
-keepclassmembers class kotlin.coroutines.SafeContinuation {
    volatile <fields>;
}


 # for removing android logging
 -assumenosideeffects class android.util.Log {
     public static boolean isLoggable(java.lang.String, int);
     public static int v(...);
     public static int i(...);
     public static int w(...);
     public static int d(...);
     public static int e(...);
 }
 -assumenosideeffects class
                   android.util.Log {
     public static int v(...);
     public static int i(...);
     public static int w(...);
     public static int d(...);
     public static int e(...);
 }
 -assumenosideeffects class kotlin.jvm.internal.Intrinsics {
     public static void checkNotNull(...);
     public static void checkExpressionValueIsNotNull(...);
         public static void checkNotNullExpressionValue(...);
         public static void checkParameterIsNotNull(...);
         public static void checkNotNullParameter(...);
         public static void checkReturnedValueIsNotNull(...);
         public static void checkFieldIsNotNull(...);
         public static void throwUninitializedPropertyAccessException(...);
         public static void throwNpe(...);
         public static void throwJavaNpe(...);
         public static void throwAssert(...);
         public static void throwIllegalArgument(...);
         public static void throwIllegalState(...);
 }
