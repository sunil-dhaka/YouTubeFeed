package com.example.youtubefeed.`data`.dao

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.example.youtubefeed.`data`.entity.VideoEntity
import javax.`annotation`.processing.Generated
import kotlin.Boolean
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class VideoDao_Impl(
  __db: RoomDatabase,
) : VideoDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfVideoEntity: EntityInsertAdapter<VideoEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfVideoEntity = object : EntityInsertAdapter<VideoEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR IGNORE INTO `videos` (`videoId`,`channelId`,`channelTitle`,`title`,`author`,`thumbnailUrl`,`publishedAt`,`description`,`watched`,`saved`) VALUES (?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: VideoEntity) {
        statement.bindText(1, entity.videoId)
        statement.bindText(2, entity.channelId)
        statement.bindText(3, entity.channelTitle)
        statement.bindText(4, entity.title)
        statement.bindText(5, entity.author)
        statement.bindText(6, entity.thumbnailUrl)
        statement.bindLong(7, entity.publishedAt)
        val _tmpDescription: String? = entity.description
        if (_tmpDescription == null) {
          statement.bindNull(8)
        } else {
          statement.bindText(8, _tmpDescription)
        }
        val _tmp: Int = if (entity.watched) 1 else 0
        statement.bindLong(9, _tmp.toLong())
        val _tmp_1: Int = if (entity.saved) 1 else 0
        statement.bindLong(10, _tmp_1.toLong())
      }
    }
  }

  public override suspend fun insertNew(videos: List<VideoEntity>): List<Long> =
      performSuspending(__db, false, true) { _connection ->
    val _result: List<Long> = __insertAdapterOfVideoEntity.insertAndReturnIdsList(_connection,
        videos)
    _result
  }

  public override fun observeAll(): Flow<List<VideoEntity>> {
    val _sql: String = "SELECT * FROM videos ORDER BY publishedAt DESC LIMIT 500"
    return createFlow(__db, false, arrayOf("videos")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfVideoId: Int = getColumnIndexOrThrow(_stmt, "videoId")
        val _columnIndexOfChannelId: Int = getColumnIndexOrThrow(_stmt, "channelId")
        val _columnIndexOfChannelTitle: Int = getColumnIndexOrThrow(_stmt, "channelTitle")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfAuthor: Int = getColumnIndexOrThrow(_stmt, "author")
        val _columnIndexOfThumbnailUrl: Int = getColumnIndexOrThrow(_stmt, "thumbnailUrl")
        val _columnIndexOfPublishedAt: Int = getColumnIndexOrThrow(_stmt, "publishedAt")
        val _columnIndexOfDescription: Int = getColumnIndexOrThrow(_stmt, "description")
        val _columnIndexOfWatched: Int = getColumnIndexOrThrow(_stmt, "watched")
        val _columnIndexOfSaved: Int = getColumnIndexOrThrow(_stmt, "saved")
        val _result: MutableList<VideoEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: VideoEntity
          val _tmpVideoId: String
          _tmpVideoId = _stmt.getText(_columnIndexOfVideoId)
          val _tmpChannelId: String
          _tmpChannelId = _stmt.getText(_columnIndexOfChannelId)
          val _tmpChannelTitle: String
          _tmpChannelTitle = _stmt.getText(_columnIndexOfChannelTitle)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpAuthor: String
          _tmpAuthor = _stmt.getText(_columnIndexOfAuthor)
          val _tmpThumbnailUrl: String
          _tmpThumbnailUrl = _stmt.getText(_columnIndexOfThumbnailUrl)
          val _tmpPublishedAt: Long
          _tmpPublishedAt = _stmt.getLong(_columnIndexOfPublishedAt)
          val _tmpDescription: String?
          if (_stmt.isNull(_columnIndexOfDescription)) {
            _tmpDescription = null
          } else {
            _tmpDescription = _stmt.getText(_columnIndexOfDescription)
          }
          val _tmpWatched: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfWatched).toInt()
          _tmpWatched = _tmp != 0
          val _tmpSaved: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfSaved).toInt()
          _tmpSaved = _tmp_1 != 0
          _item =
              VideoEntity(_tmpVideoId,_tmpChannelId,_tmpChannelTitle,_tmpTitle,_tmpAuthor,_tmpThumbnailUrl,_tmpPublishedAt,_tmpDescription,_tmpWatched,_tmpSaved)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeByChannel(channelId: String): Flow<List<VideoEntity>> {
    val _sql: String = "SELECT * FROM videos WHERE channelId = ? ORDER BY publishedAt DESC"
    return createFlow(__db, false, arrayOf("videos")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, channelId)
        val _columnIndexOfVideoId: Int = getColumnIndexOrThrow(_stmt, "videoId")
        val _columnIndexOfChannelId: Int = getColumnIndexOrThrow(_stmt, "channelId")
        val _columnIndexOfChannelTitle: Int = getColumnIndexOrThrow(_stmt, "channelTitle")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfAuthor: Int = getColumnIndexOrThrow(_stmt, "author")
        val _columnIndexOfThumbnailUrl: Int = getColumnIndexOrThrow(_stmt, "thumbnailUrl")
        val _columnIndexOfPublishedAt: Int = getColumnIndexOrThrow(_stmt, "publishedAt")
        val _columnIndexOfDescription: Int = getColumnIndexOrThrow(_stmt, "description")
        val _columnIndexOfWatched: Int = getColumnIndexOrThrow(_stmt, "watched")
        val _columnIndexOfSaved: Int = getColumnIndexOrThrow(_stmt, "saved")
        val _result: MutableList<VideoEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: VideoEntity
          val _tmpVideoId: String
          _tmpVideoId = _stmt.getText(_columnIndexOfVideoId)
          val _tmpChannelId: String
          _tmpChannelId = _stmt.getText(_columnIndexOfChannelId)
          val _tmpChannelTitle: String
          _tmpChannelTitle = _stmt.getText(_columnIndexOfChannelTitle)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpAuthor: String
          _tmpAuthor = _stmt.getText(_columnIndexOfAuthor)
          val _tmpThumbnailUrl: String
          _tmpThumbnailUrl = _stmt.getText(_columnIndexOfThumbnailUrl)
          val _tmpPublishedAt: Long
          _tmpPublishedAt = _stmt.getLong(_columnIndexOfPublishedAt)
          val _tmpDescription: String?
          if (_stmt.isNull(_columnIndexOfDescription)) {
            _tmpDescription = null
          } else {
            _tmpDescription = _stmt.getText(_columnIndexOfDescription)
          }
          val _tmpWatched: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfWatched).toInt()
          _tmpWatched = _tmp != 0
          val _tmpSaved: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfSaved).toInt()
          _tmpSaved = _tmp_1 != 0
          _item =
              VideoEntity(_tmpVideoId,_tmpChannelId,_tmpChannelTitle,_tmpTitle,_tmpAuthor,_tmpThumbnailUrl,_tmpPublishedAt,_tmpDescription,_tmpWatched,_tmpSaved)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeSaved(): Flow<List<VideoEntity>> {
    val _sql: String = "SELECT * FROM videos WHERE saved = 1 ORDER BY publishedAt DESC"
    return createFlow(__db, false, arrayOf("videos")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfVideoId: Int = getColumnIndexOrThrow(_stmt, "videoId")
        val _columnIndexOfChannelId: Int = getColumnIndexOrThrow(_stmt, "channelId")
        val _columnIndexOfChannelTitle: Int = getColumnIndexOrThrow(_stmt, "channelTitle")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfAuthor: Int = getColumnIndexOrThrow(_stmt, "author")
        val _columnIndexOfThumbnailUrl: Int = getColumnIndexOrThrow(_stmt, "thumbnailUrl")
        val _columnIndexOfPublishedAt: Int = getColumnIndexOrThrow(_stmt, "publishedAt")
        val _columnIndexOfDescription: Int = getColumnIndexOrThrow(_stmt, "description")
        val _columnIndexOfWatched: Int = getColumnIndexOrThrow(_stmt, "watched")
        val _columnIndexOfSaved: Int = getColumnIndexOrThrow(_stmt, "saved")
        val _result: MutableList<VideoEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: VideoEntity
          val _tmpVideoId: String
          _tmpVideoId = _stmt.getText(_columnIndexOfVideoId)
          val _tmpChannelId: String
          _tmpChannelId = _stmt.getText(_columnIndexOfChannelId)
          val _tmpChannelTitle: String
          _tmpChannelTitle = _stmt.getText(_columnIndexOfChannelTitle)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpAuthor: String
          _tmpAuthor = _stmt.getText(_columnIndexOfAuthor)
          val _tmpThumbnailUrl: String
          _tmpThumbnailUrl = _stmt.getText(_columnIndexOfThumbnailUrl)
          val _tmpPublishedAt: Long
          _tmpPublishedAt = _stmt.getLong(_columnIndexOfPublishedAt)
          val _tmpDescription: String?
          if (_stmt.isNull(_columnIndexOfDescription)) {
            _tmpDescription = null
          } else {
            _tmpDescription = _stmt.getText(_columnIndexOfDescription)
          }
          val _tmpWatched: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfWatched).toInt()
          _tmpWatched = _tmp != 0
          val _tmpSaved: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfSaved).toInt()
          _tmpSaved = _tmp_1 != 0
          _item =
              VideoEntity(_tmpVideoId,_tmpChannelId,_tmpChannelTitle,_tmpTitle,_tmpAuthor,_tmpThumbnailUrl,_tmpPublishedAt,_tmpDescription,_tmpWatched,_tmpSaved)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeUnwatched(): Flow<List<VideoEntity>> {
    val _sql: String = "SELECT * FROM videos WHERE watched = 0 ORDER BY publishedAt DESC"
    return createFlow(__db, false, arrayOf("videos")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfVideoId: Int = getColumnIndexOrThrow(_stmt, "videoId")
        val _columnIndexOfChannelId: Int = getColumnIndexOrThrow(_stmt, "channelId")
        val _columnIndexOfChannelTitle: Int = getColumnIndexOrThrow(_stmt, "channelTitle")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfAuthor: Int = getColumnIndexOrThrow(_stmt, "author")
        val _columnIndexOfThumbnailUrl: Int = getColumnIndexOrThrow(_stmt, "thumbnailUrl")
        val _columnIndexOfPublishedAt: Int = getColumnIndexOrThrow(_stmt, "publishedAt")
        val _columnIndexOfDescription: Int = getColumnIndexOrThrow(_stmt, "description")
        val _columnIndexOfWatched: Int = getColumnIndexOrThrow(_stmt, "watched")
        val _columnIndexOfSaved: Int = getColumnIndexOrThrow(_stmt, "saved")
        val _result: MutableList<VideoEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: VideoEntity
          val _tmpVideoId: String
          _tmpVideoId = _stmt.getText(_columnIndexOfVideoId)
          val _tmpChannelId: String
          _tmpChannelId = _stmt.getText(_columnIndexOfChannelId)
          val _tmpChannelTitle: String
          _tmpChannelTitle = _stmt.getText(_columnIndexOfChannelTitle)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpAuthor: String
          _tmpAuthor = _stmt.getText(_columnIndexOfAuthor)
          val _tmpThumbnailUrl: String
          _tmpThumbnailUrl = _stmt.getText(_columnIndexOfThumbnailUrl)
          val _tmpPublishedAt: Long
          _tmpPublishedAt = _stmt.getLong(_columnIndexOfPublishedAt)
          val _tmpDescription: String?
          if (_stmt.isNull(_columnIndexOfDescription)) {
            _tmpDescription = null
          } else {
            _tmpDescription = _stmt.getText(_columnIndexOfDescription)
          }
          val _tmpWatched: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfWatched).toInt()
          _tmpWatched = _tmp != 0
          val _tmpSaved: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfSaved).toInt()
          _tmpSaved = _tmp_1 != 0
          _item =
              VideoEntity(_tmpVideoId,_tmpChannelId,_tmpChannelTitle,_tmpTitle,_tmpAuthor,_tmpThumbnailUrl,_tmpPublishedAt,_tmpDescription,_tmpWatched,_tmpSaved)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun search(query: String): Flow<List<VideoEntity>> {
    val _sql: String =
        "SELECT * FROM videos WHERE title LIKE '%' || ? || '%' OR channelTitle LIKE '%' || ? || '%' ORDER BY publishedAt DESC"
    return createFlow(__db, false, arrayOf("videos")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, query)
        _argIndex = 2
        _stmt.bindText(_argIndex, query)
        val _columnIndexOfVideoId: Int = getColumnIndexOrThrow(_stmt, "videoId")
        val _columnIndexOfChannelId: Int = getColumnIndexOrThrow(_stmt, "channelId")
        val _columnIndexOfChannelTitle: Int = getColumnIndexOrThrow(_stmt, "channelTitle")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfAuthor: Int = getColumnIndexOrThrow(_stmt, "author")
        val _columnIndexOfThumbnailUrl: Int = getColumnIndexOrThrow(_stmt, "thumbnailUrl")
        val _columnIndexOfPublishedAt: Int = getColumnIndexOrThrow(_stmt, "publishedAt")
        val _columnIndexOfDescription: Int = getColumnIndexOrThrow(_stmt, "description")
        val _columnIndexOfWatched: Int = getColumnIndexOrThrow(_stmt, "watched")
        val _columnIndexOfSaved: Int = getColumnIndexOrThrow(_stmt, "saved")
        val _result: MutableList<VideoEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: VideoEntity
          val _tmpVideoId: String
          _tmpVideoId = _stmt.getText(_columnIndexOfVideoId)
          val _tmpChannelId: String
          _tmpChannelId = _stmt.getText(_columnIndexOfChannelId)
          val _tmpChannelTitle: String
          _tmpChannelTitle = _stmt.getText(_columnIndexOfChannelTitle)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpAuthor: String
          _tmpAuthor = _stmt.getText(_columnIndexOfAuthor)
          val _tmpThumbnailUrl: String
          _tmpThumbnailUrl = _stmt.getText(_columnIndexOfThumbnailUrl)
          val _tmpPublishedAt: Long
          _tmpPublishedAt = _stmt.getLong(_columnIndexOfPublishedAt)
          val _tmpDescription: String?
          if (_stmt.isNull(_columnIndexOfDescription)) {
            _tmpDescription = null
          } else {
            _tmpDescription = _stmt.getText(_columnIndexOfDescription)
          }
          val _tmpWatched: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfWatched).toInt()
          _tmpWatched = _tmp != 0
          val _tmpSaved: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfSaved).toInt()
          _tmpSaved = _tmp_1 != 0
          _item =
              VideoEntity(_tmpVideoId,_tmpChannelId,_tmpChannelTitle,_tmpTitle,_tmpAuthor,_tmpThumbnailUrl,_tmpPublishedAt,_tmpDescription,_tmpWatched,_tmpSaved)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun unwatchedCount(channelId: String): Flow<Int> {
    val _sql: String = "SELECT COUNT(*) FROM videos WHERE channelId = ? AND watched = 0"
    return createFlow(__db, false, arrayOf("videos")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, channelId)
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

  public override suspend fun setWatched(videoId: String, watched: Boolean) {
    val _sql: String = "UPDATE videos SET watched = ? WHERE videoId = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        val _tmp: Int = if (watched) 1 else 0
        _stmt.bindLong(_argIndex, _tmp.toLong())
        _argIndex = 2
        _stmt.bindText(_argIndex, videoId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun setSaved(videoId: String, saved: Boolean) {
    val _sql: String = "UPDATE videos SET saved = ? WHERE videoId = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        val _tmp: Int = if (saved) 1 else 0
        _stmt.bindLong(_argIndex, _tmp.toLong())
        _argIndex = 2
        _stmt.bindText(_argIndex, videoId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteByChannel(channelId: String) {
    val _sql: String = "DELETE FROM videos WHERE channelId = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, channelId)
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
