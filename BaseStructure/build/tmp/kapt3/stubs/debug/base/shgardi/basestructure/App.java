package base.shgardi.basestructure;

import java.lang.System;

@kotlin.Metadata(mv = {1, 1, 16}, bv = {1, 0, 3}, k = 1, d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\b&\u0018\u0000 \u00102\u00020\u0001:\u0001\u0010B\u0005\u00a2\u0006\u0002\u0010\u0002J\u0012\u0010\u0003\u001a\u00020\u00042\b\u0010\u0005\u001a\u0004\u0018\u00010\u0006H\u0014J\b\u0010\u0007\u001a\u00020\u0006H&J\u000e\u0010\b\u001a\b\u0012\u0004\u0012\u00020\n0\tH\u0002J\u000e\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\n0\tH&J\u0010\u0010\f\u001a\u00020\u00042\u0006\u0010\r\u001a\u00020\u000eH\u0016J\b\u0010\u000f\u001a\u00020\u0004H\u0016\u00a8\u0006\u0011"}, d2 = {"Lbase/shgardi/basestructure/App;", "Landroidx/multidex/MultiDexApplication;", "()V", "attachBaseContext", "", "base", "Landroid/content/Context;", "getAndroidContext", "getModules", "", "Lorg/koin/core/module/Module;", "getModulesList", "onConfigurationChanged", "newConfig", "Landroid/content/res/Configuration;", "onCreate", "Companion", "BaseStructure_debug"})
public abstract class App extends androidx.multidex.MultiDexApplication {
    @org.jetbrains.annotations.NotNull()
    public static base.shgardi.basestructure.App appInstance;
    public static final base.shgardi.basestructure.App.Companion Companion = null;
    
    @java.lang.Override()
    public void onCreate() {
    }
    
    @org.jetbrains.annotations.NotNull()
    public abstract android.content.Context getAndroidContext();
    
    private final java.util.List<org.koin.core.module.Module> getModules() {
        return null;
    }
    
    @java.lang.Override()
    public void onConfigurationChanged(@org.jetbrains.annotations.NotNull()
    android.content.res.Configuration newConfig) {
    }
    
    @java.lang.Override()
    protected void attachBaseContext(@org.jetbrains.annotations.Nullable()
    android.content.Context base) {
    }
    
    @org.jetbrains.annotations.NotNull()
    public abstract java.util.List<org.koin.core.module.Module> getModulesList();
    
    public App() {
        super();
    }
    
    @kotlin.Metadata(mv = {1, 1, 16}, bv = {1, 0, 3}, k = 1, d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002R\u001a\u0010\u0003\u001a\u00020\u0004X\u0086.\u00a2\u0006\u000e\n\u0000\u001a\u0004\b\u0005\u0010\u0006\"\u0004\b\u0007\u0010\b\u00a8\u0006\t"}, d2 = {"Lbase/shgardi/basestructure/App$Companion;", "", "()V", "appInstance", "Lbase/shgardi/basestructure/App;", "getAppInstance", "()Lbase/shgardi/basestructure/App;", "setAppInstance", "(Lbase/shgardi/basestructure/App;)V", "BaseStructure_debug"})
    public static final class Companion {
        
        @org.jetbrains.annotations.NotNull()
        public final base.shgardi.basestructure.App getAppInstance() {
            return null;
        }
        
        public final void setAppInstance(@org.jetbrains.annotations.NotNull()
        base.shgardi.basestructure.App p0) {
        }
        
        private Companion() {
            super();
        }
    }
}