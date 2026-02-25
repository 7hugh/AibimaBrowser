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
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
import java.lang.Long;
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
public final class LinkDao_Impl implements LinkDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<LinkEntity> __insertionAdapterOfLinkEntity;

  private final EntityDeletionOrUpdateAdapter<LinkEntity> __deletionAdapterOfLinkEntity;

  private final EntityDeletionOrUpdateAdapter<LinkEntity> __updateAdapterOfLinkEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteLinkById;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAllLinks;

  public LinkDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfLinkEntity = new EntityInsertionAdapter<LinkEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `links` (`id`,`url`,`title`,`sourceApp`,`sharedText`,`addTime`,`visitCount`,`lastVisitTime`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final LinkEntity entity) {
        statement.bindLong(1, entity.getId());
        if (entity.getUrl() == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.getUrl());
        }
        if (entity.getTitle() == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.getTitle());
        }
        if (entity.getSourceApp() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getSourceApp());
        }
        if (entity.getSharedText() == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.getSharedText());
        }
        statement.bindLong(6, entity.getAddTime());
        statement.bindLong(7, entity.getVisitCount());
        statement.bindLong(8, entity.getLastVisitTime());
      }
    };
    this.__deletionAdapterOfLinkEntity = new EntityDeletionOrUpdateAdapter<LinkEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `links` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final LinkEntity entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__updateAdapterOfLinkEntity = new EntityDeletionOrUpdateAdapter<LinkEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `links` SET `id` = ?,`url` = ?,`title` = ?,`sourceApp` = ?,`sharedText` = ?,`addTime` = ?,`visitCount` = ?,`lastVisitTime` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final LinkEntity entity) {
        statement.bindLong(1, entity.getId());
        if (entity.getUrl() == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.getUrl());
        }
        if (entity.getTitle() == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.getTitle());
        }
        if (entity.getSourceApp() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getSourceApp());
        }
        if (entity.getSharedText() == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.getSharedText());
        }
        statement.bindLong(6, entity.getAddTime());
        statement.bindLong(7, entity.getVisitCount());
        statement.bindLong(8, entity.getLastVisitTime());
        statement.bindLong(9, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteLinkById = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM links WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteAllLinks = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM links";
        return _query;
      }
    };
  }

  @Override
  public Object insertLink(final LinkEntity link, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfLinkEntity.insertAndReturnId(link);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteLink(final LinkEntity link, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfLinkEntity.handle(link);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateLink(final LinkEntity link, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfLinkEntity.handle(link);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteLinkById(final long id, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteLinkById.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, id);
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
          __preparedStmtOfDeleteLinkById.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteAllLinks(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAllLinks.acquire();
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
          __preparedStmtOfDeleteAllLinks.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<LinkEntity>> getAllLinks() {
    final String _sql = "SELECT * FROM links ORDER BY addTime DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"links"}, new Callable<List<LinkEntity>>() {
      @Override
      @NonNull
      public List<LinkEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "url");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfSourceApp = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceApp");
          final int _cursorIndexOfSharedText = CursorUtil.getColumnIndexOrThrow(_cursor, "sharedText");
          final int _cursorIndexOfAddTime = CursorUtil.getColumnIndexOrThrow(_cursor, "addTime");
          final int _cursorIndexOfVisitCount = CursorUtil.getColumnIndexOrThrow(_cursor, "visitCount");
          final int _cursorIndexOfLastVisitTime = CursorUtil.getColumnIndexOrThrow(_cursor, "lastVisitTime");
          final List<LinkEntity> _result = new ArrayList<LinkEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final LinkEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpUrl;
            if (_cursor.isNull(_cursorIndexOfUrl)) {
              _tmpUrl = null;
            } else {
              _tmpUrl = _cursor.getString(_cursorIndexOfUrl);
            }
            final String _tmpTitle;
            if (_cursor.isNull(_cursorIndexOfTitle)) {
              _tmpTitle = null;
            } else {
              _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            }
            final String _tmpSourceApp;
            if (_cursor.isNull(_cursorIndexOfSourceApp)) {
              _tmpSourceApp = null;
            } else {
              _tmpSourceApp = _cursor.getString(_cursorIndexOfSourceApp);
            }
            final String _tmpSharedText;
            if (_cursor.isNull(_cursorIndexOfSharedText)) {
              _tmpSharedText = null;
            } else {
              _tmpSharedText = _cursor.getString(_cursorIndexOfSharedText);
            }
            final long _tmpAddTime;
            _tmpAddTime = _cursor.getLong(_cursorIndexOfAddTime);
            final int _tmpVisitCount;
            _tmpVisitCount = _cursor.getInt(_cursorIndexOfVisitCount);
            final long _tmpLastVisitTime;
            _tmpLastVisitTime = _cursor.getLong(_cursorIndexOfLastVisitTime);
            _item = new LinkEntity(_tmpId,_tmpUrl,_tmpTitle,_tmpSourceApp,_tmpSharedText,_tmpAddTime,_tmpVisitCount,_tmpLastVisitTime);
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
  public Object getLinkByUrl(final String url, final Continuation<? super LinkEntity> $completion) {
    final String _sql = "SELECT * FROM links WHERE url = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (url == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, url);
    }
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<LinkEntity>() {
      @Override
      @Nullable
      public LinkEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "url");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfSourceApp = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceApp");
          final int _cursorIndexOfSharedText = CursorUtil.getColumnIndexOrThrow(_cursor, "sharedText");
          final int _cursorIndexOfAddTime = CursorUtil.getColumnIndexOrThrow(_cursor, "addTime");
          final int _cursorIndexOfVisitCount = CursorUtil.getColumnIndexOrThrow(_cursor, "visitCount");
          final int _cursorIndexOfLastVisitTime = CursorUtil.getColumnIndexOrThrow(_cursor, "lastVisitTime");
          final LinkEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpUrl;
            if (_cursor.isNull(_cursorIndexOfUrl)) {
              _tmpUrl = null;
            } else {
              _tmpUrl = _cursor.getString(_cursorIndexOfUrl);
            }
            final String _tmpTitle;
            if (_cursor.isNull(_cursorIndexOfTitle)) {
              _tmpTitle = null;
            } else {
              _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            }
            final String _tmpSourceApp;
            if (_cursor.isNull(_cursorIndexOfSourceApp)) {
              _tmpSourceApp = null;
            } else {
              _tmpSourceApp = _cursor.getString(_cursorIndexOfSourceApp);
            }
            final String _tmpSharedText;
            if (_cursor.isNull(_cursorIndexOfSharedText)) {
              _tmpSharedText = null;
            } else {
              _tmpSharedText = _cursor.getString(_cursorIndexOfSharedText);
            }
            final long _tmpAddTime;
            _tmpAddTime = _cursor.getLong(_cursorIndexOfAddTime);
            final int _tmpVisitCount;
            _tmpVisitCount = _cursor.getInt(_cursorIndexOfVisitCount);
            final long _tmpLastVisitTime;
            _tmpLastVisitTime = _cursor.getLong(_cursorIndexOfLastVisitTime);
            _result = new LinkEntity(_tmpId,_tmpUrl,_tmpTitle,_tmpSourceApp,_tmpSharedText,_tmpAddTime,_tmpVisitCount,_tmpLastVisitTime);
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
  public Flow<List<LinkEntity>> searchLinks(final String keyword) {
    final String _sql = "SELECT * FROM links WHERE title LIKE ? OR url LIKE ? OR sharedText LIKE ? ORDER BY addTime DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 3);
    int _argIndex = 1;
    if (keyword == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, keyword);
    }
    _argIndex = 2;
    if (keyword == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, keyword);
    }
    _argIndex = 3;
    if (keyword == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, keyword);
    }
    return CoroutinesRoom.createFlow(__db, false, new String[] {"links"}, new Callable<List<LinkEntity>>() {
      @Override
      @NonNull
      public List<LinkEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "url");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfSourceApp = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceApp");
          final int _cursorIndexOfSharedText = CursorUtil.getColumnIndexOrThrow(_cursor, "sharedText");
          final int _cursorIndexOfAddTime = CursorUtil.getColumnIndexOrThrow(_cursor, "addTime");
          final int _cursorIndexOfVisitCount = CursorUtil.getColumnIndexOrThrow(_cursor, "visitCount");
          final int _cursorIndexOfLastVisitTime = CursorUtil.getColumnIndexOrThrow(_cursor, "lastVisitTime");
          final List<LinkEntity> _result = new ArrayList<LinkEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final LinkEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpUrl;
            if (_cursor.isNull(_cursorIndexOfUrl)) {
              _tmpUrl = null;
            } else {
              _tmpUrl = _cursor.getString(_cursorIndexOfUrl);
            }
            final String _tmpTitle;
            if (_cursor.isNull(_cursorIndexOfTitle)) {
              _tmpTitle = null;
            } else {
              _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            }
            final String _tmpSourceApp;
            if (_cursor.isNull(_cursorIndexOfSourceApp)) {
              _tmpSourceApp = null;
            } else {
              _tmpSourceApp = _cursor.getString(_cursorIndexOfSourceApp);
            }
            final String _tmpSharedText;
            if (_cursor.isNull(_cursorIndexOfSharedText)) {
              _tmpSharedText = null;
            } else {
              _tmpSharedText = _cursor.getString(_cursorIndexOfSharedText);
            }
            final long _tmpAddTime;
            _tmpAddTime = _cursor.getLong(_cursorIndexOfAddTime);
            final int _tmpVisitCount;
            _tmpVisitCount = _cursor.getInt(_cursorIndexOfVisitCount);
            final long _tmpLastVisitTime;
            _tmpLastVisitTime = _cursor.getLong(_cursorIndexOfLastVisitTime);
            _item = new LinkEntity(_tmpId,_tmpUrl,_tmpTitle,_tmpSourceApp,_tmpSharedText,_tmpAddTime,_tmpVisitCount,_tmpLastVisitTime);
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
  public Flow<Integer> getLinkCount() {
    final String _sql = "SELECT COUNT(*) FROM links";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"links"}, new Callable<Integer>() {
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
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
