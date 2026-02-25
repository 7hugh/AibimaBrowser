package com.aibima.browser;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000l\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u000b\n\u0002\u0018\u0002\n\u0002\b\u0005\u0018\u00002\u00020\u0001:\u00014B\u0005\u00a2\u0006\u0002\u0010\u0002J\u0012\u0010\u0014\u001a\u00020\u00152\b\u0010\u0016\u001a\u0004\u0018\u00010\u0017H\u0002J\b\u0010\u0018\u001a\u00020\u0015H\u0002J\b\u0010\u0019\u001a\u00020\u0015H\u0017J\u0012\u0010\u001a\u001a\u00020\u00152\b\u0010\u001b\u001a\u0004\u0018\u00010\u001cH\u0014J\u0010\u0010\u001d\u001a\u00020\u00072\u0006\u0010\u001e\u001a\u00020\u001fH\u0016J\b\u0010 \u001a\u00020\u0015H\u0014J\u0012\u0010!\u001a\u00020\u00152\b\u0010\u0016\u001a\u0004\u0018\u00010\u0017H\u0014J\u0010\u0010\"\u001a\u00020\u00072\u0006\u0010#\u001a\u00020$H\u0016J\b\u0010%\u001a\u00020\u0015H\u0002J\"\u0010&\u001a\u00020\u00152\u0006\u0010\'\u001a\u00020\u00042\u0006\u0010(\u001a\u00020\u00042\b\b\u0002\u0010)\u001a\u00020\u0004H\u0002J\b\u0010*\u001a\u00020\u0015H\u0002J\b\u0010+\u001a\u00020\u0015H\u0002J\u0010\u0010,\u001a\u00020\u00152\u0006\u0010-\u001a\u00020\u0004H\u0002J\u0018\u0010.\u001a\u00020\u00152\u0006\u0010-\u001a\u00020\u00042\u0006\u0010/\u001a\u000200H\u0002J\u0010\u00101\u001a\u00020\u00152\u0006\u0010-\u001a\u00020\u0004H\u0002J\b\u00102\u001a\u00020\u0015H\u0002J\b\u00103\u001a\u00020\u0015H\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082.\u00a2\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u000bX\u0082.\u00a2\u0006\u0002\n\u0000R\u0010\u0010\f\u001a\u0004\u0018\u00010\rX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000fX\u0082.\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u0011X\u0082.\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0013X\u0082.\u00a2\u0006\u0002\n\u0000\u00a8\u00065"}, d2 = {"Lcom/aibima/browser/MainActivity;", "Landroidx/appcompat/app/AppCompatActivity;", "()V", "currentTitle", "", "currentUrl", "isTranslateScriptInjected", "", "linkRepository", "Lcom/aibima/browser/data/LinkRepository;", "progressBar", "Landroid/widget/ProgressBar;", "textToSpeech", "Landroid/speech/tts/TextToSpeech;", "translateService", "Lcom/aibima/browser/TranslateService;", "webView", "Landroid/webkit/WebView;", "wordRepository", "Lcom/aibima/browser/data/WordRepository;", "handleIntent", "", "intent", "Landroid/content/Intent;", "injectTranslateScript", "onBackPressed", "onCreate", "savedInstanceState", "Landroid/os/Bundle;", "onCreateOptionsMenu", "menu", "Landroid/view/Menu;", "onDestroy", "onNewIntent", "onOptionsItemSelected", "item", "Landroid/view/MenuItem;", "restorePage", "saveLinkFromShare", "url", "sourceApp", "sharedText", "setupActionBar", "setupWebView", "showWordOptions", "word", "toggleWordType", "type", "Lcom/aibima/browser/data/WordType;", "translateWord", "triggerTranslation", "updateWordStylesInWebView", "TranslateBridge", "app_debug"})
public final class MainActivity extends androidx.appcompat.app.AppCompatActivity {
    private android.webkit.WebView webView;
    private android.widget.ProgressBar progressBar;
    private com.aibima.browser.TranslateService translateService;
    private com.aibima.browser.data.LinkRepository linkRepository;
    private com.aibima.browser.data.WordRepository wordRepository;
    @org.jetbrains.annotations.Nullable()
    private android.speech.tts.TextToSpeech textToSpeech;
    private boolean isTranslateScriptInjected = false;
    @org.jetbrains.annotations.NotNull()
    private java.lang.String currentUrl = "";
    @org.jetbrains.annotations.NotNull()
    private java.lang.String currentTitle = "";
    
    public MainActivity() {
        super();
    }
    
    @java.lang.Override()
    protected void onCreate(@org.jetbrains.annotations.Nullable()
    android.os.Bundle savedInstanceState) {
    }
    
    private final void setupActionBar() {
    }
    
    private final void setupWebView() {
    }
    
    private final void injectTranslateScript() {
    }
    
    private final void handleIntent(android.content.Intent intent) {
    }
    
    private final void saveLinkFromShare(java.lang.String url, java.lang.String sourceApp, java.lang.String sharedText) {
    }
    
    @java.lang.Override()
    protected void onNewIntent(@org.jetbrains.annotations.Nullable()
    android.content.Intent intent) {
    }
    
    @java.lang.Override()
    public boolean onCreateOptionsMenu(@org.jetbrains.annotations.NotNull()
    android.view.Menu menu) {
        return false;
    }
    
    @java.lang.Override()
    public boolean onOptionsItemSelected(@org.jetbrains.annotations.NotNull()
    android.view.MenuItem item) {
        return false;
    }
    
    private final void triggerTranslation() {
    }
    
    private final void restorePage() {
    }
    
    private final void showWordOptions(java.lang.String word) {
    }
    
    private final void translateWord(java.lang.String word) {
    }
    
    private final void toggleWordType(java.lang.String word, com.aibima.browser.data.WordType type) {
    }
    
    private final void updateWordStylesInWebView() {
    }
    
    @java.lang.Override()
    @java.lang.Deprecated()
    public void onBackPressed() {
    }
    
    @java.lang.Override()
    protected void onDestroy() {
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0006\b\u0086\u0004\u0018\u00002\u00020\u0001B\u0005\u00a2\u0006\u0002\u0010\u0002J\u0010\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006H\u0007J\u0010\u0010\u0007\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006H\u0007J\u0010\u0010\b\u001a\u00020\t2\u0006\u0010\u0005\u001a\u00020\u0006H\u0007J\u0010\u0010\n\u001a\u00020\t2\u0006\u0010\u000b\u001a\u00020\u0006H\u0007J\u0018\u0010\f\u001a\u00020\t2\u0006\u0010\r\u001a\u00020\u00062\u0006\u0010\u000e\u001a\u00020\u0006H\u0007\u00a8\u0006\u000f"}, d2 = {"Lcom/aibima/browser/MainActivity$TranslateBridge;", "", "(Lcom/aibima/browser/MainActivity;)V", "isWordExcluded", "", "word", "", "isWordImportant", "onWordClick", "", "showToast", "message", "translateTexts", "textsJson", "callback", "app_debug"})
    public final class TranslateBridge {
        
        public TranslateBridge() {
            super();
        }
        
        @android.webkit.JavascriptInterface()
        public final void translateTexts(@org.jetbrains.annotations.NotNull()
        java.lang.String textsJson, @org.jetbrains.annotations.NotNull()
        java.lang.String callback) {
        }
        
        @android.webkit.JavascriptInterface()
        public final void showToast(@org.jetbrains.annotations.NotNull()
        java.lang.String message) {
        }
        
        @android.webkit.JavascriptInterface()
        public final void onWordClick(@org.jetbrains.annotations.NotNull()
        java.lang.String word) {
        }
        
        @android.webkit.JavascriptInterface()
        public final boolean isWordExcluded(@org.jetbrains.annotations.NotNull()
        java.lang.String word) {
            return false;
        }
        
        @android.webkit.JavascriptInterface()
        public final boolean isWordImportant(@org.jetbrains.annotations.NotNull()
        java.lang.String word) {
            return false;
        }
    }
}