package com.example.nextpill.data.local;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.example.nextpill.data.model.DailyLog;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class DailyLogDao_Impl implements DailyLogDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<DailyLog> __insertionAdapterOfDailyLog;

  public DailyLogDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfDailyLog = new EntityInsertionAdapter<DailyLog>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `daily_logs` (`date`,`totalDoses`,`takenDoses`,`missedDoses`,`isStreakDay`) VALUES (?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final DailyLog entity) {
        statement.bindString(1, entity.getDate());
        statement.bindLong(2, entity.getTotalDoses());
        statement.bindLong(3, entity.getTakenDoses());
        statement.bindLong(4, entity.getMissedDoses());
        final int _tmp = entity.isStreakDay() ? 1 : 0;
        statement.bindLong(5, _tmp);
      }
    };
  }

  @Override
  public Object insertLog(final DailyLog log, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfDailyLog.insert(log);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<DailyLog>> getAllLogs() {
    final String _sql = "SELECT * FROM daily_logs ORDER BY date DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"daily_logs"}, new Callable<List<DailyLog>>() {
      @Override
      @NonNull
      public List<DailyLog> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfTotalDoses = CursorUtil.getColumnIndexOrThrow(_cursor, "totalDoses");
          final int _cursorIndexOfTakenDoses = CursorUtil.getColumnIndexOrThrow(_cursor, "takenDoses");
          final int _cursorIndexOfMissedDoses = CursorUtil.getColumnIndexOrThrow(_cursor, "missedDoses");
          final int _cursorIndexOfIsStreakDay = CursorUtil.getColumnIndexOrThrow(_cursor, "isStreakDay");
          final List<DailyLog> _result = new ArrayList<DailyLog>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final DailyLog _item;
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final int _tmpTotalDoses;
            _tmpTotalDoses = _cursor.getInt(_cursorIndexOfTotalDoses);
            final int _tmpTakenDoses;
            _tmpTakenDoses = _cursor.getInt(_cursorIndexOfTakenDoses);
            final int _tmpMissedDoses;
            _tmpMissedDoses = _cursor.getInt(_cursorIndexOfMissedDoses);
            final boolean _tmpIsStreakDay;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsStreakDay);
            _tmpIsStreakDay = _tmp != 0;
            _item = new DailyLog(_tmpDate,_tmpTotalDoses,_tmpTakenDoses,_tmpMissedDoses,_tmpIsStreakDay);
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
  public Object getRecentLogs(final int limit,
      final Continuation<? super List<DailyLog>> $completion) {
    final String _sql = "SELECT * FROM daily_logs ORDER BY date DESC LIMIT ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, limit);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<DailyLog>>() {
      @Override
      @NonNull
      public List<DailyLog> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfTotalDoses = CursorUtil.getColumnIndexOrThrow(_cursor, "totalDoses");
          final int _cursorIndexOfTakenDoses = CursorUtil.getColumnIndexOrThrow(_cursor, "takenDoses");
          final int _cursorIndexOfMissedDoses = CursorUtil.getColumnIndexOrThrow(_cursor, "missedDoses");
          final int _cursorIndexOfIsStreakDay = CursorUtil.getColumnIndexOrThrow(_cursor, "isStreakDay");
          final List<DailyLog> _result = new ArrayList<DailyLog>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final DailyLog _item;
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final int _tmpTotalDoses;
            _tmpTotalDoses = _cursor.getInt(_cursorIndexOfTotalDoses);
            final int _tmpTakenDoses;
            _tmpTakenDoses = _cursor.getInt(_cursorIndexOfTakenDoses);
            final int _tmpMissedDoses;
            _tmpMissedDoses = _cursor.getInt(_cursorIndexOfMissedDoses);
            final boolean _tmpIsStreakDay;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsStreakDay);
            _tmpIsStreakDay = _tmp != 0;
            _item = new DailyLog(_tmpDate,_tmpTotalDoses,_tmpTakenDoses,_tmpMissedDoses,_tmpIsStreakDay);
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
  public Object getLogForDate(final String date, final Continuation<? super DailyLog> $completion) {
    final String _sql = "SELECT * FROM daily_logs WHERE date = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, date);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<DailyLog>() {
      @Override
      @Nullable
      public DailyLog call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfTotalDoses = CursorUtil.getColumnIndexOrThrow(_cursor, "totalDoses");
          final int _cursorIndexOfTakenDoses = CursorUtil.getColumnIndexOrThrow(_cursor, "takenDoses");
          final int _cursorIndexOfMissedDoses = CursorUtil.getColumnIndexOrThrow(_cursor, "missedDoses");
          final int _cursorIndexOfIsStreakDay = CursorUtil.getColumnIndexOrThrow(_cursor, "isStreakDay");
          final DailyLog _result;
          if (_cursor.moveToFirst()) {
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final int _tmpTotalDoses;
            _tmpTotalDoses = _cursor.getInt(_cursorIndexOfTotalDoses);
            final int _tmpTakenDoses;
            _tmpTakenDoses = _cursor.getInt(_cursorIndexOfTakenDoses);
            final int _tmpMissedDoses;
            _tmpMissedDoses = _cursor.getInt(_cursorIndexOfMissedDoses);
            final boolean _tmpIsStreakDay;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsStreakDay);
            _tmpIsStreakDay = _tmp != 0;
            _result = new DailyLog(_tmpDate,_tmpTotalDoses,_tmpTakenDoses,_tmpMissedDoses,_tmpIsStreakDay);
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
}
