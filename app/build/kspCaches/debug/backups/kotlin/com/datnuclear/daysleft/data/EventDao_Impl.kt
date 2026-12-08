package com.datnuclear.daysleft.`data`

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Boolean
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class EventDao_Impl(
  __db: RoomDatabase,
) : EventDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfEventEntity: EntityInsertAdapter<EventEntity>

  private val __converters: Converters = Converters()
  init {
    this.__db = __db
    this.__insertAdapterOfEventEntity = object : EntityInsertAdapter<EventEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `events` (`id`,`title`,`targetDateEpochMillis`,`zoneId`,`includesTime`,`mode`,`category`,`emoji`,`themeId`,`backgroundImagePath`,`repeatRule`,`notifyOffsets`,`isPinned`,`sortOrder`,`createdAtEpochMillis`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: EventEntity) {
        statement.bindText(1, entity.id)
        statement.bindText(2, entity.title)
        statement.bindLong(3, entity.targetDateEpochMillis)
        statement.bindText(4, entity.zoneId)
        val _tmp: Int = if (entity.includesTime) 1 else 0
        statement.bindLong(5, _tmp.toLong())
        statement.bindText(6, entity.mode)
        statement.bindText(7, entity.category)
        val _tmpEmoji: String? = entity.emoji
        if (_tmpEmoji == null) {
          statement.bindNull(8)
        } else {
          statement.bindText(8, _tmpEmoji)
        }
        statement.bindText(9, entity.themeId)
        val _tmpBackgroundImagePath: String? = entity.backgroundImagePath
        if (_tmpBackgroundImagePath == null) {
          statement.bindNull(10)
        } else {
          statement.bindText(10, _tmpBackgroundImagePath)
        }
        statement.bindText(11, entity.repeatRule)
        val _tmp_1: String = __converters.fromOffsets(entity.notifyOffsets)
        statement.bindText(12, _tmp_1)
        val _tmp_2: Int = if (entity.isPinned) 1 else 0
        statement.bindLong(13, _tmp_2.toLong())
        statement.bindLong(14, entity.sortOrder.toLong())
        statement.bindLong(15, entity.createdAtEpochMillis)
      }
    }
  }

  public override suspend fun upsert(entity: EventEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfEventEntity.insert(_connection, entity)
  }

  public override fun observeAll(): Flow<List<EventEntity>> {
    val _sql: String = "SELECT * FROM events"
    return createFlow(__db, false, arrayOf("events")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfTargetDateEpochMillis: Int = getColumnIndexOrThrow(_stmt, "targetDateEpochMillis")
        val _columnIndexOfZoneId: Int = getColumnIndexOrThrow(_stmt, "zoneId")
        val _columnIndexOfIncludesTime: Int = getColumnIndexOrThrow(_stmt, "includesTime")
        val _columnIndexOfMode: Int = getColumnIndexOrThrow(_stmt, "mode")
        val _columnIndexOfCategory: Int = getColumnIndexOrThrow(_stmt, "category")
        val _columnIndexOfEmoji: Int = getColumnIndexOrThrow(_stmt, "emoji")
        val _columnIndexOfThemeId: Int = getColumnIndexOrThrow(_stmt, "themeId")
        val _columnIndexOfBackgroundImagePath: Int = getColumnIndexOrThrow(_stmt, "backgroundImagePath")
        val _columnIndexOfRepeatRule: Int = getColumnIndexOrThrow(_stmt, "repeatRule")
        val _columnIndexOfNotifyOffsets: Int = getColumnIndexOrThrow(_stmt, "notifyOffsets")
        val _columnIndexOfIsPinned: Int = getColumnIndexOrThrow(_stmt, "isPinned")
        val _columnIndexOfSortOrder: Int = getColumnIndexOrThrow(_stmt, "sortOrder")
        val _columnIndexOfCreatedAtEpochMillis: Int = getColumnIndexOrThrow(_stmt, "createdAtEpochMillis")
        val _result: MutableList<EventEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: EventEntity
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpTargetDateEpochMillis: Long
          _tmpTargetDateEpochMillis = _stmt.getLong(_columnIndexOfTargetDateEpochMillis)
          val _tmpZoneId: String
          _tmpZoneId = _stmt.getText(_columnIndexOfZoneId)
          val _tmpIncludesTime: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIncludesTime).toInt()
          _tmpIncludesTime = _tmp != 0
          val _tmpMode: String
          _tmpMode = _stmt.getText(_columnIndexOfMode)
          val _tmpCategory: String
          _tmpCategory = _stmt.getText(_columnIndexOfCategory)
          val _tmpEmoji: String?
          if (_stmt.isNull(_columnIndexOfEmoji)) {
            _tmpEmoji = null
          } else {
            _tmpEmoji = _stmt.getText(_columnIndexOfEmoji)
          }
          val _tmpThemeId: String
          _tmpThemeId = _stmt.getText(_columnIndexOfThemeId)
          val _tmpBackgroundImagePath: String?
          if (_stmt.isNull(_columnIndexOfBackgroundImagePath)) {
            _tmpBackgroundImagePath = null
          } else {
            _tmpBackgroundImagePath = _stmt.getText(_columnIndexOfBackgroundImagePath)
          }
          val _tmpRepeatRule: String
          _tmpRepeatRule = _stmt.getText(_columnIndexOfRepeatRule)
          val _tmpNotifyOffsets: List<Int>
          val _tmp_1: String
          _tmp_1 = _stmt.getText(_columnIndexOfNotifyOffsets)
          _tmpNotifyOffsets = __converters.toOffsets(_tmp_1)
          val _tmpIsPinned: Boolean
          val _tmp_2: Int
          _tmp_2 = _stmt.getLong(_columnIndexOfIsPinned).toInt()
          _tmpIsPinned = _tmp_2 != 0
          val _tmpSortOrder: Int
          _tmpSortOrder = _stmt.getLong(_columnIndexOfSortOrder).toInt()
          val _tmpCreatedAtEpochMillis: Long
          _tmpCreatedAtEpochMillis = _stmt.getLong(_columnIndexOfCreatedAtEpochMillis)
          _item = EventEntity(_tmpId,_tmpTitle,_tmpTargetDateEpochMillis,_tmpZoneId,_tmpIncludesTime,_tmpMode,_tmpCategory,_tmpEmoji,_tmpThemeId,_tmpBackgroundImagePath,_tmpRepeatRule,_tmpNotifyOffsets,_tmpIsPinned,_tmpSortOrder,_tmpCreatedAtEpochMillis)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAll(): List<EventEntity> {
    val _sql: String = "SELECT * FROM events"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfTargetDateEpochMillis: Int = getColumnIndexOrThrow(_stmt, "targetDateEpochMillis")
        val _columnIndexOfZoneId: Int = getColumnIndexOrThrow(_stmt, "zoneId")
        val _columnIndexOfIncludesTime: Int = getColumnIndexOrThrow(_stmt, "includesTime")
        val _columnIndexOfMode: Int = getColumnIndexOrThrow(_stmt, "mode")
        val _columnIndexOfCategory: Int = getColumnIndexOrThrow(_stmt, "category")
        val _columnIndexOfEmoji: Int = getColumnIndexOrThrow(_stmt, "emoji")
        val _columnIndexOfThemeId: Int = getColumnIndexOrThrow(_stmt, "themeId")
        val _columnIndexOfBackgroundImagePath: Int = getColumnIndexOrThrow(_stmt, "backgroundImagePath")
        val _columnIndexOfRepeatRule: Int = getColumnIndexOrThrow(_stmt, "repeatRule")
        val _columnIndexOfNotifyOffsets: Int = getColumnIndexOrThrow(_stmt, "notifyOffsets")
        val _columnIndexOfIsPinned: Int = getColumnIndexOrThrow(_stmt, "isPinned")
        val _columnIndexOfSortOrder: Int = getColumnIndexOrThrow(_stmt, "sortOrder")
        val _columnIndexOfCreatedAtEpochMillis: Int = getColumnIndexOrThrow(_stmt, "createdAtEpochMillis")
        val _result: MutableList<EventEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: EventEntity
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpTargetDateEpochMillis: Long
          _tmpTargetDateEpochMillis = _stmt.getLong(_columnIndexOfTargetDateEpochMillis)
          val _tmpZoneId: String
          _tmpZoneId = _stmt.getText(_columnIndexOfZoneId)
          val _tmpIncludesTime: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIncludesTime).toInt()
          _tmpIncludesTime = _tmp != 0
          val _tmpMode: String
          _tmpMode = _stmt.getText(_columnIndexOfMode)
          val _tmpCategory: String
          _tmpCategory = _stmt.getText(_columnIndexOfCategory)
          val _tmpEmoji: String?
          if (_stmt.isNull(_columnIndexOfEmoji)) {
            _tmpEmoji = null
          } else {
            _tmpEmoji = _stmt.getText(_columnIndexOfEmoji)
          }
          val _tmpThemeId: String
          _tmpThemeId = _stmt.getText(_columnIndexOfThemeId)
          val _tmpBackgroundImagePath: String?
          if (_stmt.isNull(_columnIndexOfBackgroundImagePath)) {
            _tmpBackgroundImagePath = null
          } else {
            _tmpBackgroundImagePath = _stmt.getText(_columnIndexOfBackgroundImagePath)
          }
          val _tmpRepeatRule: String
          _tmpRepeatRule = _stmt.getText(_columnIndexOfRepeatRule)
          val _tmpNotifyOffsets: List<Int>
          val _tmp_1: String
          _tmp_1 = _stmt.getText(_columnIndexOfNotifyOffsets)
          _tmpNotifyOffsets = __converters.toOffsets(_tmp_1)
          val _tmpIsPinned: Boolean
          val _tmp_2: Int
          _tmp_2 = _stmt.getLong(_columnIndexOfIsPinned).toInt()
          _tmpIsPinned = _tmp_2 != 0
          val _tmpSortOrder: Int
          _tmpSortOrder = _stmt.getLong(_columnIndexOfSortOrder).toInt()
          val _tmpCreatedAtEpochMillis: Long
          _tmpCreatedAtEpochMillis = _stmt.getLong(_columnIndexOfCreatedAtEpochMillis)
          _item = EventEntity(_tmpId,_tmpTitle,_tmpTargetDateEpochMillis,_tmpZoneId,_tmpIncludesTime,_tmpMode,_tmpCategory,_tmpEmoji,_tmpThemeId,_tmpBackgroundImagePath,_tmpRepeatRule,_tmpNotifyOffsets,_tmpIsPinned,_tmpSortOrder,_tmpCreatedAtEpochMillis)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun `get`(id: String): EventEntity? {
    val _sql: String = "SELECT * FROM events WHERE id = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, id)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfTargetDateEpochMillis: Int = getColumnIndexOrThrow(_stmt, "targetDateEpochMillis")
        val _columnIndexOfZoneId: Int = getColumnIndexOrThrow(_stmt, "zoneId")
        val _columnIndexOfIncludesTime: Int = getColumnIndexOrThrow(_stmt, "includesTime")
        val _columnIndexOfMode: Int = getColumnIndexOrThrow(_stmt, "mode")
        val _columnIndexOfCategory: Int = getColumnIndexOrThrow(_stmt, "category")
        val _columnIndexOfEmoji: Int = getColumnIndexOrThrow(_stmt, "emoji")
        val _columnIndexOfThemeId: Int = getColumnIndexOrThrow(_stmt, "themeId")
        val _columnIndexOfBackgroundImagePath: Int = getColumnIndexOrThrow(_stmt, "backgroundImagePath")
        val _columnIndexOfRepeatRule: Int = getColumnIndexOrThrow(_stmt, "repeatRule")
        val _columnIndexOfNotifyOffsets: Int = getColumnIndexOrThrow(_stmt, "notifyOffsets")
        val _columnIndexOfIsPinned: Int = getColumnIndexOrThrow(_stmt, "isPinned")
        val _columnIndexOfSortOrder: Int = getColumnIndexOrThrow(_stmt, "sortOrder")
        val _columnIndexOfCreatedAtEpochMillis: Int = getColumnIndexOrThrow(_stmt, "createdAtEpochMillis")
        val _result: EventEntity?
        if (_stmt.step()) {
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpTargetDateEpochMillis: Long
          _tmpTargetDateEpochMillis = _stmt.getLong(_columnIndexOfTargetDateEpochMillis)
          val _tmpZoneId: String
          _tmpZoneId = _stmt.getText(_columnIndexOfZoneId)
          val _tmpIncludesTime: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIncludesTime).toInt()
          _tmpIncludesTime = _tmp != 0
          val _tmpMode: String
          _tmpMode = _stmt.getText(_columnIndexOfMode)
          val _tmpCategory: String
          _tmpCategory = _stmt.getText(_columnIndexOfCategory)
          val _tmpEmoji: String?
          if (_stmt.isNull(_columnIndexOfEmoji)) {
            _tmpEmoji = null
          } else {
            _tmpEmoji = _stmt.getText(_columnIndexOfEmoji)
          }
          val _tmpThemeId: String
          _tmpThemeId = _stmt.getText(_columnIndexOfThemeId)
          val _tmpBackgroundImagePath: String?
          if (_stmt.isNull(_columnIndexOfBackgroundImagePath)) {
            _tmpBackgroundImagePath = null
          } else {
            _tmpBackgroundImagePath = _stmt.getText(_columnIndexOfBackgroundImagePath)
          }
          val _tmpRepeatRule: String
          _tmpRepeatRule = _stmt.getText(_columnIndexOfRepeatRule)
          val _tmpNotifyOffsets: List<Int>
          val _tmp_1: String
          _tmp_1 = _stmt.getText(_columnIndexOfNotifyOffsets)
          _tmpNotifyOffsets = __converters.toOffsets(_tmp_1)
          val _tmpIsPinned: Boolean
          val _tmp_2: Int
          _tmp_2 = _stmt.getLong(_columnIndexOfIsPinned).toInt()
          _tmpIsPinned = _tmp_2 != 0
          val _tmpSortOrder: Int
          _tmpSortOrder = _stmt.getLong(_columnIndexOfSortOrder).toInt()
          val _tmpCreatedAtEpochMillis: Long
          _tmpCreatedAtEpochMillis = _stmt.getLong(_columnIndexOfCreatedAtEpochMillis)
          _result = EventEntity(_tmpId,_tmpTitle,_tmpTargetDateEpochMillis,_tmpZoneId,_tmpIncludesTime,_tmpMode,_tmpCategory,_tmpEmoji,_tmpThemeId,_tmpBackgroundImagePath,_tmpRepeatRule,_tmpNotifyOffsets,_tmpIsPinned,_tmpSortOrder,_tmpCreatedAtEpochMillis)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun count(): Int {
    val _sql: String = "SELECT COUNT(*) FROM events"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _result: Int
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp
        } else {
          _result = 0
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun delete(id: String) {
    val _sql: String = "DELETE FROM events WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, id)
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
