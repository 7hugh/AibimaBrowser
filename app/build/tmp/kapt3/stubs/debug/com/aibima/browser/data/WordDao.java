package com.aibima.browser.data;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000H\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0010 \n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\t\n\u0002\u0010\t\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0002\b\u0005\bg\u0018\u00002\u00020\u0001J\u0016\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H\u00a7@\u00a2\u0006\u0002\u0010\u0006J\u0016\u0010\u0007\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\bH\u00a7@\u00a2\u0006\u0002\u0010\tJ\u0014\u0010\n\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00050\f0\u000bH\'J\u0016\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u0010H\u00a7@\u00a2\u0006\u0002\u0010\u0011J\u0014\u0010\u0012\u001a\b\u0012\u0004\u0012\u00020\u00050\fH\u00a7@\u00a2\u0006\u0002\u0010\u0013J\u0014\u0010\u0014\u001a\b\u0012\u0004\u0012\u00020\u00050\fH\u00a7@\u00a2\u0006\u0002\u0010\u0013J\u000e\u0010\u0015\u001a\u00020\u000eH\u00a7@\u00a2\u0006\u0002\u0010\u0013J\u0018\u0010\u0016\u001a\u0004\u0018\u00010\u00052\u0006\u0010\u0004\u001a\u00020\bH\u00a7@\u00a2\u0006\u0002\u0010\tJ\u001c\u0010\u0017\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00050\f0\u000b2\u0006\u0010\u000f\u001a\u00020\u0010H\'J \u0010\u0018\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\b2\b\b\u0002\u0010\u0019\u001a\u00020\u001aH\u00a7@\u00a2\u0006\u0002\u0010\u001bJ\u0016\u0010\u001c\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H\u00a7@\u00a2\u0006\u0002\u0010\u0006J\u0016\u0010\u001d\u001a\u00020\u001e2\u0006\u0010\u0004\u001a\u00020\bH\u00a7@\u00a2\u0006\u0002\u0010\tJ\u0016\u0010\u001f\u001a\u00020\u001e2\u0006\u0010\u0004\u001a\u00020\bH\u00a7@\u00a2\u0006\u0002\u0010\tJ\u0016\u0010 \u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H\u00a7@\u00a2\u0006\u0002\u0010\u0006J\u001e\u0010!\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\b2\u0006\u0010\u000f\u001a\u00020\u0010H\u00a7@\u00a2\u0006\u0002\u0010\"\u00a8\u0006#"}, d2 = {"Lcom/aibima/browser/data/WordDao;", "", "deleteWord", "", "word", "Lcom/aibima/browser/data/WordEntity;", "(Lcom/aibima/browser/data/WordEntity;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "deleteWordById", "", "(Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getAllWords", "Lkotlinx/coroutines/flow/Flow;", "", "getCountByType", "", "type", "Lcom/aibima/browser/data/WordType;", "(Lcom/aibima/browser/data/WordType;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getExcludedWords", "(Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getImportantWords", "getTotalCount", "getWordById", "getWordsByType", "incrementMeetCount", "time", "", "(Ljava/lang/String;JLkotlin/coroutines/Continuation;)Ljava/lang/Object;", "insertWord", "isExcluded", "", "isImportant", "updateWord", "updateWordType", "(Ljava/lang/String;Lcom/aibima/browser/data/WordType;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "app_debug"})
@androidx.room.Dao()
public abstract interface WordDao {
    
    @androidx.room.Query(value = "SELECT * FROM words ORDER BY addTime DESC")
    @org.jetbrains.annotations.NotNull()
    public abstract kotlinx.coroutines.flow.Flow<java.util.List<com.aibima.browser.data.WordEntity>> getAllWords();
    
    @androidx.room.Query(value = "SELECT * FROM words WHERE type = :type ORDER BY addTime DESC")
    @org.jetbrains.annotations.NotNull()
    public abstract kotlinx.coroutines.flow.Flow<java.util.List<com.aibima.browser.data.WordEntity>> getWordsByType(@org.jetbrains.annotations.NotNull()
    com.aibima.browser.data.WordType type);
    
    @androidx.room.Query(value = "SELECT * FROM words WHERE word = :word LIMIT 1")
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object getWordById(@org.jetbrains.annotations.NotNull()
    java.lang.String word, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.aibima.browser.data.WordEntity> $completion);
    
    @androidx.room.Insert(onConflict = 1)
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object insertWord(@org.jetbrains.annotations.NotNull()
    com.aibima.browser.data.WordEntity word, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion);
    
    @androidx.room.Update()
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object updateWord(@org.jetbrains.annotations.NotNull()
    com.aibima.browser.data.WordEntity word, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion);
    
    @androidx.room.Delete()
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object deleteWord(@org.jetbrains.annotations.NotNull()
    com.aibima.browser.data.WordEntity word, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion);
    
    @androidx.room.Query(value = "DELETE FROM words WHERE word = :word")
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object deleteWordById(@org.jetbrains.annotations.NotNull()
    java.lang.String word, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion);
    
    @androidx.room.Query(value = "SELECT COUNT(*) FROM words")
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object getTotalCount(@org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.lang.Integer> $completion);
    
    @androidx.room.Query(value = "SELECT COUNT(*) FROM words WHERE type = :type")
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object getCountByType(@org.jetbrains.annotations.NotNull()
    com.aibima.browser.data.WordType type, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.lang.Integer> $completion);
    
    @androidx.room.Query(value = "SELECT * FROM words WHERE type = \'EXCLUDED\'")
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object getExcludedWords(@org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.util.List<com.aibima.browser.data.WordEntity>> $completion);
    
    @androidx.room.Query(value = "SELECT * FROM words WHERE type = \'IMPORTANT\'")
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object getImportantWords(@org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.util.List<com.aibima.browser.data.WordEntity>> $completion);
    
    @androidx.room.Query(value = "UPDATE words SET meetCount = meetCount + 1, lastMeetTime = :time WHERE word = :word")
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object incrementMeetCount(@org.jetbrains.annotations.NotNull()
    java.lang.String word, long time, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion);
    
    @androidx.room.Query(value = "UPDATE words SET type = :type WHERE word = :word")
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object updateWordType(@org.jetbrains.annotations.NotNull()
    java.lang.String word, @org.jetbrains.annotations.NotNull()
    com.aibima.browser.data.WordType type, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion);
    
    @androidx.room.Query(value = "SELECT EXISTS(SELECT 1 FROM words WHERE word = :word AND type = \'EXCLUDED\')")
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object isExcluded(@org.jetbrains.annotations.NotNull()
    java.lang.String word, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.lang.Boolean> $completion);
    
    @androidx.room.Query(value = "SELECT EXISTS(SELECT 1 FROM words WHERE word = :word AND type = \'IMPORTANT\')")
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object isImportant(@org.jetbrains.annotations.NotNull()
    java.lang.String word, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.lang.Boolean> $completion);
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 3, xi = 48)
    public static final class DefaultImpls {
    }
}