package com.aibima.browser.data;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Boolean;
import java.lang.Class;
import java.lang.Exception;
import java.lang.IllegalArgumentException;
import java.lang.Integer;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@SuppressWarnings({"unchecked", "deprecation"})
public final class WordDao_Impl implements WordDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<WordEntity> __insertionAdapterOfWordEntity;

  private final EntityDeletionOrUpdateAdapter<WordEntity> __deletionAdapterOfWordEntity;

  private final EntityDeletionOrUpdateAdapter<WordEntity> __updateAdapterOfWordEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteWordById;

  private final SharedSQLiteStatement __preparedStmtOfIncrementMeetCount;

  private final SharedSQLiteStatement __preparedStmtOfUpdateWordType;

  public WordDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfWordEntity = new EntityInsertionAdapter<WordEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `words` (`word`,`chinese`,`type`,`meetCount`,`addTime`,`lastMeetTime`) VALUES (?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final WordEntity entity) {
        if (entity.getWord() == null) {
          statement.bindNull(1);
        } else {
          statement.bindString(1, entity.getWord());
        }
        if (entity.getChinese() == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.getChinese());
        }
        statement.bindString(3, __WordType_enumToString(entity.getType()));
        statement.bindLong(4, entity.getMeetCount());
        statement.bindLong(5, entity.getAddTime());
        statement.bindLong(6, entity.getLastMeetTime());
      }
    };
    this.__deletionAdapterOfWordEntity = new EntityDeletionOrUpdateAdapter<WordEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `words` WHERE `word` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final WordEntity entity) {
        if (entity.getWord() == null) {
          statement.bindNull(1);
        } else {
          statement.bindString(1, entity.getWord());
        }
      }
    };
    this.__updateAdapterOfWordEntity = new EntityDeletionOrUpdateAdapter<WordEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `words` SET `word` = ?,`chinese` = ?,`type` = ?,`meetCount` = ?,`addTime` = ?,`lastMeetTime` = ? WHERE `word` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final WordEntity entity) {
        if (entity.getWord() == null) {
          statement.bindNull(1);
        } else {
          statement.bindString(1, entity.getWord());
        }
        if (entity.getChinese() == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.getChinese());
        }
        statement.bindString(3, __WordType_enumToString(entity.getType()));
        statement.bindLong(4, entity.getMeetCount());
        statement.bindLong(5, entity.getAddTime());
        statement.bindLong(6, entity.getLastMeetTime());
        if (entity.getWord() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getWord());
        }
      }
    };
    this.__preparedStmtOfDeleteWordById = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM words WHERE word = ?";
        return _query;
      }
    };
    this.__preparedStmtOfIncrementMeetCount = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE words SET meetCount = meetCount + 1, lastMeetTime = ? WHERE word = ?";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateWordType = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE words SET type = ? WHERE word = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insertWord(final WordEntity word, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfWordEntity.insert(word);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteWord(final WordEntity word, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfWordEntity.handle(word);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateWord(final WordEntity word, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfWordEntity.handle(word);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteWordById(final String word, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteWordById.acquire();
        int _argIndex = 1;
        if (word == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindString(_argIndex, word);
        }
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteWordById.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object incrementMeetCount(final String word, final long time,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfIncrementMeetCount.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, time);
        _argIndex = 2;
        if (word == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindString(_argIndex, word);
        }
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfIncrementMeetCount.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object updateWordType(final String word, final WordType type,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateWordType.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, __WordType_enumToString(type));
        _argIndex = 2;
        if (word == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindString(_argIndex, word);
        }
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfUpdateWordType.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<WordEntity>> getAllWords() {
    final String _sql = "SELECT * FROM words ORDER BY addTime DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"words"}, new Callable<List<WordEntity>>() {
      @Override
      @NonNull
      public List<WordEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfWord = CursorUtil.getColumnIndexOrThrow(_cursor, "word");
          final int _cursorIndexOfChinese = CursorUtil.getColumnIndexOrThrow(_cursor, "chinese");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfMeetCount = CursorUtil.getColumnIndexOrThrow(_cursor, "meetCount");
          final int _cursorIndexOfAddTime = CursorUtil.getColumnIndexOrThrow(_cursor, "addTime");
          final int _cursorIndexOfLastMeetTime = CursorUtil.getColumnIndexOrThrow(_cursor, "lastMeetTime");
          final List<WordEntity> _result = new ArrayList<WordEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final WordEntity _item;
            final String _tmpWord;
            if (_cursor.isNull(_cursorIndexOfWord)) {
              _tmpWord = null;
            } else {
              _tmpWord = _cursor.getString(_cursorIndexOfWord);
            }
            final String _tmpChinese;
            if (_cursor.isNull(_cursorIndexOfChinese)) {
              _tmpChinese = null;
            } else {
              _tmpChinese = _cursor.getString(_cursorIndexOfChinese);
            }
            final WordType _tmpType;
            _tmpType = __WordType_stringToEnum(_cursor.getString(_cursorIndexOfType));
            final int _tmpMeetCount;
            _tmpMeetCount = _cursor.getInt(_cursorIndexOfMeetCount);
            final long _tmpAddTime;
            _tmpAddTime = _cursor.getLong(_cursorIndexOfAddTime);
            final long _tmpLastMeetTime;
            _tmpLastMeetTime = _cursor.getLong(_cursorIndexOfLastMeetTime);
            _item = new WordEntity(_tmpWord,_tmpChinese,_tmpType,_tmpMeetCount,_tmpAddTime,_tmpLastMeetTime);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<WordEntity>> getWordsByType(final WordType type) {
    final String _sql = "SELECT * FROM words WHERE type = ? ORDER BY addTime DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, __WordType_enumToString(type));
    return CoroutinesRoom.createFlow(__db, false, new String[] {"words"}, new Callable<List<WordEntity>>() {
      @Override
      @NonNull
      public List<WordEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfWord = CursorUtil.getColumnIndexOrThrow(_cursor, "word");
          final int _cursorIndexOfChinese = CursorUtil.getColumnIndexOrThrow(_cursor, "chinese");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfMeetCount = CursorUtil.getColumnIndexOrThrow(_cursor, "meetCount");
          final int _cursorIndexOfAddTime = CursorUtil.getColumnIndexOrThrow(_cursor, "addTime");
          final int _cursorIndexOfLastMeetTime = CursorUtil.getColumnIndexOrThrow(_cursor, "lastMeetTime");
          final List<WordEntity> _result = new ArrayList<WordEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final WordEntity _item;
            final String _tmpWord;
            if (_cursor.isNull(_cursorIndexOfWord)) {
              _tmpWord = null;
            } else {
              _tmpWord = _cursor.getString(_cursorIndexOfWord);
            }
            final String _tmpChinese;
            if (_cursor.isNull(_cursorIndexOfChinese)) {
              _tmpChinese = null;
            } else {
              _tmpChinese = _cursor.getString(_cursorIndexOfChinese);
            }
            final WordType _tmpType;
            _tmpType = __WordType_stringToEnum(_cursor.getString(_cursorIndexOfType));
            final int _tmpMeetCount;
            _tmpMeetCount = _cursor.getInt(_cursorIndexOfMeetCount);
            final long _tmpAddTime;
            _tmpAddTime = _cursor.getLong(_cursorIndexOfAddTime);
            final long _tmpLastMeetTime;
            _tmpLastMeetTime = _cursor.getLong(_cursorIndexOfLastMeetTime);
            _item = new WordEntity(_tmpWord,_tmpChinese,_tmpType,_tmpMeetCount,_tmpAddTime,_tmpLastMeetTime);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getWordById(final String word, final Continuation<? super WordEntity> $completion) {
    final String _sql = "SELECT * FROM words WHERE word = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (word == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, word);
    }
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<WordEntity>() {
      @Override
      @Nullable
      public WordEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfWord = CursorUtil.getColumnIndexOrThrow(_cursor, "word");
          final int _cursorIndexOfChinese = CursorUtil.getColumnIndexOrThrow(_cursor, "chinese");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfMeetCount = CursorUtil.getColumnIndexOrThrow(_cursor, "meetCount");
          final int _cursorIndexOfAddTime = CursorUtil.getColumnIndexOrThrow(_cursor, "addTime");
          final int _cursorIndexOfLastMeetTime = CursorUtil.getColumnIndexOrThrow(_cursor, "lastMeetTime");
          final WordEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpWord;
            if (_cursor.isNull(_cursorIndexOfWord)) {
              _tmpWord = null;
            } else {
              _tmpWord = _cursor.getString(_cursorIndexOfWord);
            }
            final String _tmpChinese;
            if (_cursor.isNull(_cursorIndexOfChinese)) {
              _tmpChinese = null;
            } else {
              _tmpChinese = _cursor.getString(_cursorIndexOfChinese);
            }
            final WordType _tmpType;
            _tmpType = __WordType_stringToEnum(_cursor.getString(_cursorIndexOfType));
            final int _tmpMeetCount;
            _tmpMeetCount = _cursor.getInt(_cursorIndexOfMeetCount);
            final long _tmpAddTime;
            _tmpAddTime = _cursor.getLong(_cursorIndexOfAddTime);
            final long _tmpLastMeetTime;
            _tmpLastMeetTime = _cursor.getLong(_cursorIndexOfLastMeetTime);
            _result = new WordEntity(_tmpWord,_tmpChinese,_tmpType,_tmpMeetCount,_tmpAddTime,_tmpLastMeetTime);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getTotalCount(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM words";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final Integer _tmp;
            if (_cursor.isNull(0)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getInt(0);
            }
            _result = _tmp;
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getCountByType(final WordType type,
      final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM words WHERE type = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, __WordType_enumToString(type));
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final Integer _tmp;
            if (_cursor.isNull(0)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getInt(0);
            }
            _result = _tmp;
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getExcludedWords(final Continuation<? super List<WordEntity>> $completion) {
    final String _sql = "SELECT * FROM words WHERE type = 'EXCLUDED'";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<WordEntity>>() {
      @Override
      @NonNull
      public List<WordEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfWord = CursorUtil.getColumnIndexOrThrow(_cursor, "word");
          final int _cursorIndexOfChinese = CursorUtil.getColumnIndexOrThrow(_cursor, "chinese");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfMeetCount = CursorUtil.getColumnIndexOrThrow(_cursor, "meetCount");
          final int _cursorIndexOfAddTime = CursorUtil.getColumnIndexOrThrow(_cursor, "addTime");
          final int _cursorIndexOfLastMeetTime = CursorUtil.getColumnIndexOrThrow(_cursor, "lastMeetTime");
          final List<WordEntity> _result = new ArrayList<WordEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final WordEntity _item;
            final String _tmpWord;
            if (_cursor.isNull(_cursorIndexOfWord)) {
              _tmpWord = null;
            } else {
              _tmpWord = _cursor.getString(_cursorIndexOfWord);
            }
            final String _tmpChinese;
            if (_cursor.isNull(_cursorIndexOfChinese)) {
              _tmpChinese = null;
            } else {
              _tmpChinese = _cursor.getString(_cursorIndexOfChinese);
            }
            final WordType _tmpType;
            _tmpType = __WordType_stringToEnum(_cursor.getString(_cursorIndexOfType));
            final int _tmpMeetCount;
            _tmpMeetCount = _cursor.getInt(_cursorIndexOfMeetCount);
            final long _tmpAddTime;
            _tmpAddTime = _cursor.getLong(_cursorIndexOfAddTime);
            final long _tmpLastMeetTime;
            _tmpLastMeetTime = _cursor.getLong(_cursorIndexOfLastMeetTime);
            _item = new WordEntity(_tmpWord,_tmpChinese,_tmpType,_tmpMeetCount,_tmpAddTime,_tmpLastMeetTime);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getImportantWords(final Continuation<? super List<WordEntity>> $completion) {
    final String _sql = "SELECT * FROM words WHERE type = 'IMPORTANT'";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<WordEntity>>() {
      @Override
      @NonNull
      public List<WordEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfWord = CursorUtil.getColumnIndexOrThrow(_cursor, "word");
          final int _cursorIndexOfChinese = CursorUtil.getColumnIndexOrThrow(_cursor, "chinese");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfMeetCount = CursorUtil.getColumnIndexOrThrow(_cursor, "meetCount");
          final int _cursorIndexOfAddTime = CursorUtil.getColumnIndexOrThrow(_cursor, "addTime");
          final int _cursorIndexOfLastMeetTime = CursorUtil.getColumnIndexOrThrow(_cursor, "lastMeetTime");
          final List<WordEntity> _result = new ArrayList<WordEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final WordEntity _item;
            final String _tmpWord;
            if (_cursor.isNull(_cursorIndexOfWord)) {
              _tmpWord = null;
            } else {
              _tmpWord = _cursor.getString(_cursorIndexOfWord);
            }
            final String _tmpChinese;
            if (_cursor.isNull(_cursorIndexOfChinese)) {
              _tmpChinese = null;
            } else {
              _tmpChinese = _cursor.getString(_cursorIndexOfChinese);
            }
            final WordType _tmpType;
            _tmpType = __WordType_stringToEnum(_cursor.getString(_cursorIndexOfType));
            final int _tmpMeetCount;
            _tmpMeetCount = _cursor.getInt(_cursorIndexOfMeetCount);
            final long _tmpAddTime;
            _tmpAddTime = _cursor.getLong(_cursorIndexOfAddTime);
            final long _tmpLastMeetTime;
            _tmpLastMeetTime = _cursor.getLong(_cursorIndexOfLastMeetTime);
            _item = new WordEntity(_tmpWord,_tmpChinese,_tmpType,_tmpMeetCount,_tmpAddTime,_tmpLastMeetTime);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object isExcluded(final String word, final Continuation<? super Boolean> $completion) {
    final String _sql = "SELECT EXISTS(SELECT 1 FROM words WHERE word = ? AND type = 'EXCLUDED')";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (word == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, word);
    }
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Boolean>() {
      @Override
      @NonNull
      public Boolean call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Boolean _result;
          if (_cursor.moveToFirst()) {
            final Integer _tmp;
            if (_cursor.isNull(0)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getInt(0);
            }
            _result = _tmp == null ? null : _tmp != 0;
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object isImportant(final String word, final Continuation<? super Boolean> $completion) {
    final String _sql = "SELECT EXISTS(SELECT 1 FROM words WHERE word = ? AND type = 'IMPORTANT')";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (word == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, word);
    }
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Boolean>() {
      @Override
      @NonNull
      public Boolean call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Boolean _result;
          if (_cursor.moveToFirst()) {
            final Integer _tmp;
            if (_cursor.isNull(0)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getInt(0);
            }
            _result = _tmp == null ? null : _tmp != 0;
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }

  private String __WordType_enumToString(@NonNull final WordType _value) {
    switch (_value) {
      case NORMAL: return "NORMAL";
      case IMPORTANT: return "IMPORTANT";
      case EXCLUDED: return "EXCLUDED";
      default: throw new IllegalArgumentException("Can't convert enum to string, unknown enum value: " + _value);
    }
  }

  private WordType __WordType_stringToEnum(@NonNull final String _value) {
    switch (_value) {
      case "NORMAL": return WordType.NORMAL;
      case "IMPORTANT": return WordType.IMPORTANT;
      case "EXCLUDED": return WordType.EXCLUDED;
      default: throw new IllegalArgumentException("Can't convert value to enum, unknown value: " + _value);
    }
  }
}
