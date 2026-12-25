# Keep AndroidViewModel constructors invoked reflectively by ViewModelProvider
-keep class * extends androidx.lifecycle.AndroidViewModel {
    public <init>(android.app.Application);
}

# Keep LocalLifecycleOwner bridge looked up reflectively by lifecycle-runtime-compose 2.8.x
-keep class androidx.compose.ui.platform.AndroidCompositionLocals_androidKt {
    public static androidx.compose.runtime.ProvidableCompositionLocal getLocalLifecycleOwner();
}
