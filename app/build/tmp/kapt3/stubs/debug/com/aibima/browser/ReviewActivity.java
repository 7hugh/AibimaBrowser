package com.aibima.browser;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u0098\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010#\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0010\t\n\u0002\b\r\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\r\u0018\u0000 T2\u00020\u0001:\u0001TB\u0005\u00a2\u0006\u0002\u0010\u0002J.\u0010%\u001a\u00020&2\u0006\u0010\'\u001a\u00020(2\u0006\u0010)\u001a\u00020\u00152\u0006\u0010*\u001a\u00020\u00042\f\u0010+\u001a\b\u0012\u0004\u0012\u00020&0,H\u0002J\u001e\u0010-\u001a\u00020&2\u0006\u0010.\u001a\u00020\u00152\f\u0010/\u001a\b\u0012\u0004\u0012\u00020\u00150\u0006H\u0002J\b\u00100\u001a\u00020&H\u0002J\u0017\u00101\u001a\u00020\u00152\b\u00102\u001a\u0004\u0018\u000103H\u0002\u00a2\u0006\u0002\u00104J\b\u00105\u001a\u00020&H\u0002J\u001c\u00106\u001a\u00020\u00152\f\u00107\u001a\b\u0012\u0004\u0012\u00020\u00150\u0006H\u0082@\u00a2\u0006\u0002\u00108J\b\u00109\u001a\u00020&H\u0002J\b\u0010:\u001a\u00020&H\u0002J\b\u0010;\u001a\u00020&H\u0002J\b\u0010<\u001a\u00020&H\u0002J\b\u0010=\u001a\u00020&H\u0002J\b\u0010>\u001a\u00020&H\u0002J\u0012\u0010?\u001a\u00020&2\b\u0010@\u001a\u0004\u0018\u00010AH\u0014J\u0012\u0010B\u001a\u00020\u001d2\b\u0010C\u001a\u0004\u0018\u00010DH\u0016J\b\u0010E\u001a\u00020&H\u0014J\u0010\u0010F\u001a\u00020\u001d2\u0006\u0010G\u001a\u00020HH\u0016J\b\u0010I\u001a\u00020&H\u0002J\b\u0010J\u001a\u00020&H\u0002J\b\u0010K\u001a\u00020&H\u0002J\b\u0010L\u001a\u00020&H\u0002J\u0010\u0010M\u001a\u00020&2\u0006\u0010N\u001a\u00020\u0007H\u0002J\u0018\u0010O\u001a\u00020&2\u0006\u0010N\u001a\u00020\u00152\u0006\u0010P\u001a\u00020\u0015H\u0002J\u0010\u0010Q\u001a\u00020&2\u0006\u0010N\u001a\u00020\u0015H\u0002J\b\u0010R\u001a\u00020&H\u0002J\b\u0010S\u001a\u00020&H\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082D\u00a2\u0006\u0002\n\u0000R\u0014\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082.\u00a2\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\tX\u0082.\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\tX\u0082.\u00a2\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082.\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u0004X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u0014\u0010\u000f\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u0011X\u0082.\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0011X\u0082.\u00a2\u0006\u0002\n\u0000R\u0014\u0010\u0013\u001a\b\u0012\u0004\u0012\u00020\u00150\u0014X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010\u0016\u001a\b\u0012\u0004\u0012\u00020\u00150\u0014X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0010\u0010\u0017\u001a\u0004\u0018\u00010\u0018X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0019\u001a\u00020\u0004X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u001a\u001a\u00020\u001bX\u0082.\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u001c\u001a\u00020\u001dX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u001e\u001a\u00020\u001fX\u0082.\u00a2\u0006\u0002\n\u0000R\u000e\u0010 \u001a\u00020\u001fX\u0082.\u00a2\u0006\u0002\n\u0000R\u000e\u0010!\u001a\u00020\u001fX\u0082.\u00a2\u0006\u0002\n\u0000R\u000e\u0010\"\u001a\u00020\u001fX\u0082.\u00a2\u0006\u0002\n\u0000R\u000e\u0010#\u001a\u00020$X\u0082.\u00a2\u0006\u0002\n\u0000\u00a8\u0006U"}, d2 = {"Lcom/aibima/browser/ReviewActivity;", "Landroidx/appcompat/app/AppCompatActivity;", "()V", "WORDS_PER_GROUP", "", "allWords", "", "Lcom/aibima/browser/data/WordEntity;", "btnNext", "Landroid/widget/Button;", "btnPrev", "btnRetry", "chipGroupWords", "Lcom/google/android/material/chip/ChipGroup;", "currentGroupIndex", "currentWords", "loadingProgress", "Landroid/widget/ProgressBar;", "progressBar", "reviewedWords", "", "", "skippedWords", "textToSpeech", "Landroid/speech/tts/TextToSpeech;", "totalGroups", "translateService", "Lcom/aibima/browser/TranslateService;", "ttsReady", "", "tvArticle", "Landroid/widget/TextView;", "tvLoading", "tvNoWords", "tvProgress", "wordRepository", "Lcom/aibima/browser/data/WordRepository;", "addColorButton", "", "parent", "Landroid/widget/LinearLayout;", "text", "color", "onClick", "Lkotlin/Function0;", "displayArticle", "content", "wordList", "displayWordTags", "formatTimeAgo", "timestamp", "", "(Ljava/lang/Long;)Ljava/lang/String;", "generateArticle", "generateArticleWithAI", "words", "(Ljava/util/List;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "initRepository", "initTTS", "initViews", "loadCurrentGroup", "loadWordsForReview", "nextGroup", "onCreate", "savedInstanceState", "Landroid/os/Bundle;", "onCreateOptionsMenu", "menu", "Landroid/view/Menu;", "onDestroy", "onOptionsItemSelected", "item", "Landroid/view/MenuItem;", "prevGroup", "retryCurrentGroup", "saveReviewedWords", "showNoWords", "showWordDetailDialog", "word", "showWordPopup", "translation", "speakWord", "updateNavButtons", "updateProgress", "Companion", "app_debug"})
public final class ReviewActivity extends androidx.appcompat.app.AppCompatActivity {
    private android.widget.TextView tvProgress;
    private android.widget.ProgressBar progressBar;
    private com.google.android.material.chip.ChipGroup chipGroupWords;
    private android.widget.TextView tvArticle;
    private android.widget.TextView tvLoading;
    private android.widget.ProgressBar loadingProgress;
    private android.widget.TextView tvNoWords;
    private android.widget.Button btnPrev;
    private android.widget.Button btnRetry;
    private android.widget.Button btnNext;
    private com.aibima.browser.data.WordRepository wordRepository;
    private com.aibima.browser.TranslateService translateService;
    @org.jetbrains.annotations.NotNull()
    private java.util.List<com.aibima.browser.data.WordEntity> allWords;
    private int currentGroupIndex = 0;
    private int totalGroups = 0;
    @org.jetbrains.annotations.NotNull()
    private java.util.List<com.aibima.browser.data.WordEntity> currentWords;
    @org.jetbrains.annotations.NotNull()
    private final java.util.Set<java.lang.String> skippedWords = null;
    @org.jetbrains.annotations.NotNull()
    private final java.util.Set<java.lang.String> reviewedWords = null;
    @org.jetbrains.annotations.Nullable()
    private android.speech.tts.TextToSpeech textToSpeech;
    private boolean ttsReady = false;
    private final int WORDS_PER_GROUP = 10;
    @org.jetbrains.annotations.NotNull()
    public static final com.aibima.browser.ReviewActivity.Companion Companion = null;
    
    public ReviewActivity() {
        super();
    }
    
    @java.lang.Override()
    protected void onCreate(@org.jetbrains.annotations.Nullable()
    android.os.Bundle savedInstanceState) {
    }
    
    @java.lang.Override()
    public boolean onCreateOptionsMenu(@org.jetbrains.annotations.Nullable()
    android.view.Menu menu) {
        return false;
    }
    
    @java.lang.Override()
    public boolean onOptionsItemSelected(@org.jetbrains.annotations.NotNull()
    android.view.MenuItem item) {
        return false;
    }
    
    private final void initViews() {
    }
    
    private final void initTTS() {
    }
    
    private final void initRepository() {
    }
    
    private final void loadWordsForReview() {
    }
    
    private final void showNoWords() {
    }
    
    private final void loadCurrentGroup() {
    }
    
    private final void updateProgress() {
    }
    
    private final void displayWordTags() {
    }
    
    private final void generateArticle() {
    }
    
    private final java.lang.Object generateArticleWithAI(java.util.List<java.lang.String> words, kotlin.coroutines.Continuation<? super java.lang.String> $completion) {
        return null;
    }
    
    private final void displayArticle(java.lang.String content, java.util.List<java.lang.String> wordList) {
    }
    
    private final void showWordPopup(java.lang.String word, java.lang.String translation) {
    }
    
    private final void addColorButton(android.widget.LinearLayout parent, java.lang.String text, int color, kotlin.jvm.functions.Function0<kotlin.Unit> onClick) {
    }
    
    private final void showWordDetailDialog(com.aibima.browser.data.WordEntity word) {
    }
    
    private final java.lang.String formatTimeAgo(java.lang.Long timestamp) {
        return null;
    }
    
    private final void speakWord(java.lang.String word) {
    }
    
    private final void updateNavButtons() {
    }
    
    private final void prevGroup() {
    }
    
    private final void nextGroup() {
    }
    
    private final void retryCurrentGroup() {
    }
    
    private final void saveReviewedWords() {
    }
    
    @java.lang.Override()
    protected void onDestroy() {
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u000e\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006\u00a8\u0006\u0007"}, d2 = {"Lcom/aibima/browser/ReviewActivity$Companion;", "", "()V", "start", "", "context", "Landroid/content/Context;", "app_debug"})
    public static final class Companion {
        
        private Companion() {
            super();
        }
        
        public final void start(@org.jetbrains.annotations.NotNull()
        android.content.Context context) {
        }
    }
}