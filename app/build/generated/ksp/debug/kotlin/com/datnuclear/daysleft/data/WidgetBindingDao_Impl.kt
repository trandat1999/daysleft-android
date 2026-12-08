package com.datnuclear.daysleft.`data`

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class WidgetBindingDao_Impl(
  __db: RoomDatabase,
) : WidgetBindingDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfWidgetBindingEntity: EntityInsertAdapter<WidgetBindingEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfWidgetBindingEntity = object : EntityInsertAdapter<WidgetBindingEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `widget_bindings` (`appWidgetId`,`eventId`) VALUES (?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: WidgetBindingEntity) {
        statement.bindLong(1, entity.appWidgetId.toLong())
        statement.bindText(2, entity.eventId)
      }
    }
  }

  public override suspend fun upsert(binding: WidgetBindingEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfWidgetBindingEntity.insert(_connection, binding)
  }

  public override suspend fun eventId(appWidgetId: Int): String? {
    val _sql: String = "SELECT eventId FROM widget_bindings WHERE appWidgetId = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, appWidgetId.toLong())
        val _result: String?
        if (_stmt.step()) {
          if (_stmt.isNull(0)) {
            _result = null
          } else {
            _result = _stmt.getText(0)
          }
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun delete(appWidgetId: Int) {
    val _sql: String = "DELETE FROM widget_bindings WHERE appWidgetId = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, appWidgetId.toLong())
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteForEvent(eventId: String) {
    val _sql: String = "DELETE FROM widget_bindings WHERE eventId = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, eventId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
