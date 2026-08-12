package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "nodes")
data class NodeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val uri: String,
    val protocol: String, // VMESS, VLESS, SS, TROJAN, HYSTERIA2
    val address: String,
    val port: Int,
    val alias: String,
    val fingerprintMd5: String,
    val status: String, // PENDING, TESTING, ACTIVE, REJECTED, DEAD_LETTER, HONEYPOT, EXPIRED
    val latencyMs: Int = 0,
    val bandwidthMbps: Double = 0.0,
    val packetLossPercent: Double = 0.0,
    val score: Double = 0.0,
    val lastSeenAt: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis(),
    val isHoneypot: Boolean = false,
    val failCount: Int = 0
)
