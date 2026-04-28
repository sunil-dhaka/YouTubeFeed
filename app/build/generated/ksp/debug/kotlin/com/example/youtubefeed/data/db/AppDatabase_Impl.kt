package com.example.youtubefeed.`data`.db

import androidx.room.InvalidationTracker
import androidx.room.RoomOpenDelegate
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.room.util.TableInfo
import androidx.room.util.TableInfo.Companion.read
import androidx.room.util.dropFtsSyncTriggers
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import com.example.youtubefeed.`data`.dao.ChannelDao
import com.example.youtubefeed.`data`.dao.ChannelDao_Impl
import com.example.youtubefeed.`data`.dao.VideoDao
import com.example.youtubefeed.`data`.dao.VideoDao_Impl
import javax.`annotation`.processing.Generated
import kotlin.Lazy
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.MutableSet
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class AppDatabase_Impl : AppDatabase() {
  private val _channelDao: Lazy<ChannelDao> = lazy {
    ChannelDao_Impl(this)
  }

  private val _videoDao: Lazy<VideoDao> = lazy {
    VideoDao_Impl(this)
  }

  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(1,
        "9db34c77e4654599c06866e117e2db4e", "12f9e689df2a2770474bb429af5431c4") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `channels` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `author` TEXT NOT NULL, `feedUrl` TEXT NOT NULL, `avatarUrl` TEXT, `addedAt` INTEGER NOT NULL, `lastFetchedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `videos` (`videoId` TEXT NOT NULL, `channelId` TEXT NOT NULL, `channelTitle` TEXT NOT NULL, `title` TEXT NOT NULL, `author` TEXT NOT NULL, `thumbnailUrl` TEXT NOT NULL, `publishedAt` INTEGER NOT NULL, `description` TEXT, `watched` INTEGER NOT NULL, `saved` INTEGER NOT NULL, PRIMARY KEY(`videoId`), FOREIGN KEY(`channelId`) REFERENCES `channels`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_videos_channelId` ON `videos` (`channelId`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_videos_publishedAt` ON `videos` (`publishedAt`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '9db34c77e4654599c06866e117e2db4e')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `channels`")
        connection.execSQL("DROP TABLE IF EXISTS `videos`")
      }

      public override fun onCreate(connection: SQLiteConnection) {
      }

      public override fun onOpen(connection: SQLiteConnection) {
        connection.execSQL("PRAGMA foreign_keys = ON")
        internalInitInvalidationTracker(connection)
      }

      public override fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override fun onPostMigrate(connection: SQLiteConnection) {
      }

      public override fun onValidateSchema(connection: SQLiteConnection):
          RoomOpenDelegate.ValidationResult {
        val _columnsChannels: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsChannels.put("id", TableInfo.Column("id", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsChannels.put("title", TableInfo.Column("title", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsChannels.put("author", TableInfo.Column("author", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsChannels.put("feedUrl", TableInfo.Column("feedUrl", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsChannels.put("avatarUrl", TableInfo.Column("avatarUrl", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsChannels.put("addedAt", TableInfo.Column("addedAt", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsChannels.put("lastFetchedAt", TableInfo.Column("lastFetchedAt", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysChannels: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesChannels: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoChannels: TableInfo = TableInfo("channels", _columnsChannels, _foreignKeysChannels,
            _indicesChannels)
        val _existingChannels: TableInfo = read(connection, "channels")
        if (!_infoChannels.equals(_existingChannels)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |channels(com.example.youtubefeed.data.entity.ChannelEntity).
              | Expected:
              |""".trimMargin() + _infoChannels + """
              |
              | Found:
              |""".trimMargin() + _existingChannels)
        }
        val _columnsVideos: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsVideos.put("videoId", TableInfo.Column("videoId", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsVideos.put("channelId", TableInfo.Column("channelId", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsVideos.put("channelTitle", TableInfo.Column("channelTitle", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsVideos.put("title", TableInfo.Column("title", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsVideos.put("author", TableInfo.Column("author", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsVideos.put("thumbnailUrl", TableInfo.Column("thumbnailUrl", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsVideos.put("publishedAt", TableInfo.Column("publishedAt", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsVideos.put("description", TableInfo.Column("description", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsVideos.put("watched", TableInfo.Column("watched", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsVideos.put("saved", TableInfo.Column("saved", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysVideos: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysVideos.add(TableInfo.ForeignKey("channels", "CASCADE", "NO ACTION",
            listOf("channelId"), listOf("id")))
        val _indicesVideos: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesVideos.add(TableInfo.Index("index_videos_channelId", false, listOf("channelId"),
            listOf("ASC")))
        _indicesVideos.add(TableInfo.Index("index_videos_publishedAt", false, listOf("publishedAt"),
            listOf("ASC")))
        val _infoVideos: TableInfo = TableInfo("videos", _columnsVideos, _foreignKeysVideos,
            _indicesVideos)
        val _existingVideos: TableInfo = read(connection, "videos")
        if (!_infoVideos.equals(_existingVideos)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |videos(com.example.youtubefeed.data.entity.VideoEntity).
              | Expected:
              |""".trimMargin() + _infoVideos + """
              |
              | Found:
              |""".trimMargin() + _existingVideos)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "channels", "videos")
  }

  public override fun clearAllTables() {
    super.performClear(true, "channels", "videos")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(ChannelDao::class, ChannelDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(VideoDao::class, VideoDao_Impl.getRequiredConverters())
    return _typeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecClasses(): Set<KClass<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: MutableSet<KClass<out AutoMigrationSpec>> = mutableSetOf()
    return _autoMigrationSpecsSet
  }

  public override
      fun createAutoMigrations(autoMigrationSpecs: Map<KClass<out AutoMigrationSpec>, AutoMigrationSpec>):
      List<Migration> {
    val _autoMigrations: MutableList<Migration> = mutableListOf()
    return _autoMigrations
  }

  public override fun channelDao(): ChannelDao = _channelDao.value

  public override fun videoDao(): VideoDao = _videoDao.value
}
