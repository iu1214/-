package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface NodeDao {
    @Query("SELECT * FROM nodes ORDER BY score DESC, lastSeenAt DESC")
    fun getAllNodes(): Flow<List<NodeEntity>>

    @Query("SELECT * FROM nodes WHERE status = :status ORDER BY score DESC")
    fun getNodesByStatus(status: String): Flow<List<NodeEntity>>

    @Query("SELECT * FROM nodes WHERE status = :status ORDER BY score DESC")
    suspend fun getNodesByStatusList(status: String): List<NodeEntity>

    @Query("SELECT * FROM nodes WHERE isHoneypot = 1")
    suspend fun getHoneypotNodes(): List<NodeEntity>

    @Query("SELECT * FROM nodes WHERE status = 'ACTIVE' ORDER BY score DESC LIMIT :limit")
    suspend fun getTopActiveNodes(limit: Int): List<NodeEntity>

    @Query("SELECT * FROM nodes WHERE fingerprintMd5 = :md5 LIMIT 1")
    suspend fun findByFingerprint(md5: String): NodeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNode(node: NodeEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNodes(nodes: List<NodeEntity>): List<Long>

    @Update
    suspend fun updateNode(node: NodeEntity)

    @Query("DELETE FROM nodes WHERE id = :id")
    suspend fun deleteNodeById(id: Long)

    @Query("DELETE FROM nodes WHERE status = 'EXPIRED' OR lastSeenAt < :cutoffTime")
    suspend fun purgeExpiredNodes(cutoffTime: Long): Int

    @Query("SELECT COUNT(*) FROM nodes")
    fun getNodeCountFlow(): Flow<Int>

    @Query("SELECT COUNT(*) FROM nodes WHERE status = 'ACTIVE'")
    fun getActiveCountFlow(): Flow<Int>

    @Query("SELECT COUNT(*) FROM nodes WHERE status = 'TESTING' OR status = 'PENDING'")
    fun getTestingQueueCountFlow(): Flow<Int>

    @Query("SELECT COUNT(*) FROM nodes WHERE status = 'DEAD_LETTER'")
    fun getDeadLetterCountFlow(): Flow<Int>

    // Crawl Sources
    @Query("SELECT * FROM crawl_sources")
    fun getAllCrawlSources(): Flow<List<CrawlSourceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCrawlSource(source: CrawlSourceEntity)

    @Update
    suspend fun updateCrawlSource(source: CrawlSourceEntity)

    @Query("DELETE FROM crawl_sources WHERE id = :id")
    suspend fun deleteCrawlSourceById(id: Long)

    // Logs
    @Query("SELECT * FROM system_logs ORDER BY timestamp DESC LIMIT 100")
    fun getRecentLogs(): Flow<List<SystemLogEntity>>

    @Insert
    suspend fun insertLog(log: SystemLogEntity)

    @Query("DELETE FROM system_logs")
    suspend fun clearLogs()
}
