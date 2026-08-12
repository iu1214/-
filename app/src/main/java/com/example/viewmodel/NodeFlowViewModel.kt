package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CrawlSourceEntity
import com.example.data.NodeEntity
import com.example.data.NodeFlowDatabase
import com.example.data.NodeRepository
import com.example.engine.FingerprintUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NodeFlowViewModel(application: Application) : AndroidViewModel(application) {

    private val database = NodeFlowDatabase.getDatabase(application)
    val repository = NodeRepository(database.nodeDao())

    // Filters
    val selectedStatusFilter = MutableStateFlow("ALL") // ALL, ACTIVE, PENDING, TESTING, REJECTED, DEAD_LETTER, HONEYPOT
    val searchQuery = MutableStateFlow("")
    val selectedProtocol = MutableStateFlow("ALL")
    val filterOnlyLowLatency = MutableStateFlow(false) // Filter <= 200ms nodes
    val sortOption = MutableStateFlow("LATENCY_ASC") // LATENCY_ASC, LATENCY_DESC, SCORE_DESC, DEFAULT

    // Engine settings
    val maxThreads = MutableStateFlow(50)
    val maxLatencyMs = MutableStateFlow(200)
    val w1Latency = MutableStateFlow(0.4)
    val w2Bandwidth = MutableStateFlow(0.4)
    val w3Loss = MutableStateFlow(0.2)
    val honeypotCount = MutableStateFlow(3)
    val exportFormat = MutableStateFlow("BASE64") // BASE64, RAW_URI, CLASH_YAML, SING_BOX, V2RAY_JSON
    val exportOnlyLowLatency = MutableStateFlow(false)

    // Engine busy flags
    val isCrawling = MutableStateFlow(false)
    val isTesting = MutableStateFlow(false)
    val isGeneratingSub = MutableStateFlow(false)
    val generatedSubscription = MutableStateFlow("")

    // Modals & Selections
    val selectedNode = MutableStateFlow<NodeEntity?>(null)
    val showAddNodeDialog = MutableStateFlow(false)
    val showAddSourceDialog = MutableStateFlow(false)
    val showExportModal = MutableStateFlow(false)

    init {
        viewModelScope.launch {
            repository.seedInitialDataIfEmpty()
        }
    }

    val activeCount: StateFlow<Int> = repository.activeCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val testingQueueCount: StateFlow<Int> = repository.testingQueueCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val deadLetterCount: StateFlow<Int> = repository.deadLetterCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val crawlSources: StateFlow<List<CrawlSourceEntity>> = repository.crawlSources
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val systemLogs = repository.recentLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private data class FilterState(
        val status: String,
        val query: String,
        val protocol: String,
        val lowLatencyOnly: Boolean,
        val sortOption: String
    )

    private val filterState = combine(
        selectedStatusFilter,
        searchQuery,
        selectedProtocol,
        filterOnlyLowLatency,
        sortOption
    ) { status, query, proto, lowLatency, sortOpt ->
        FilterState(status, query, proto, lowLatency, sortOpt)
    }

    val filteredNodes: StateFlow<List<NodeEntity>> = combine(
        repository.allNodes,
        filterState
    ) { nodes, filter ->
        val filteredList = nodes.filter { node ->
            val matchesStatus = when (filter.status) {
                "ALL" -> true
                "ACTIVE" -> node.status == "ACTIVE"
                "PENDING" -> node.status == "PENDING"
                "TESTING" -> node.status == "TESTING"
                "REJECTED" -> node.status == "REJECTED"
                "DEAD_LETTER" -> node.status == "DEAD_LETTER"
                "HONEYPOT" -> node.isHoneypot || node.status == "HONEYPOT"
                else -> true
            }

            val matchesProtocol = if (filter.protocol == "ALL") true else node.protocol.equals(filter.protocol, ignoreCase = true)

            val matchesQuery = if (filter.query.isBlank()) true else {
                node.alias.contains(filter.query, ignoreCase = true) ||
                node.address.contains(filter.query, ignoreCase = true) ||
                node.protocol.contains(filter.query, ignoreCase = true) ||
                node.fingerprintMd5.contains(filter.query, ignoreCase = true)
            }

            val matchesLowLatency = if (filter.lowLatencyOnly) {
                node.latencyMs in 1..200
            } else true

            matchesStatus && matchesProtocol && matchesQuery && matchesLowLatency
        }

        when (filter.sortOption) {
            "LATENCY_ASC" -> filteredList.sortedWith(
                compareBy<NodeEntity> { if (it.latencyMs <= 0) Int.MAX_VALUE else it.latencyMs }
                    .thenByDescending { it.score }
            )
            "LATENCY_DESC" -> filteredList.sortedByDescending { it.latencyMs }
            "SCORE_DESC" -> filteredList.sortedByDescending { it.score }
            "DEFAULT" -> filteredList.sortedByDescending { it.id }
            else -> filteredList
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Actions ---
    fun triggerCrawl(sourceId: Long? = null) {
        viewModelScope.launch {
            isCrawling.value = true
            try {
                repository.executeCrawl(sourceId)
            } finally {
                isCrawling.value = false
            }
        }
    }

    fun purgeHighLatencyNodes(thresholdMs: Int = 200) {
        viewModelScope.launch {
            repository.purgeHighLatencyNodes(thresholdMs)
        }
    }

    fun triggerQualityControl() {
        viewModelScope.launch {
            isTesting.value = true
            try {
                repository.executeQualityControl(
                    maxThreads = maxThreads.value,
                    maxLatencyMs = maxLatencyMs.value,
                    w1Latency = w1Latency.value,
                    w2Bandwidth = w2Bandwidth.value,
                    w3Loss = w3Loss.value
                )
            } finally {
                isTesting.value = false
            }
        }
    }

    fun generateSubscriptionLink(targetFormat: String? = null) {
        if (targetFormat != null) {
            exportFormat.value = targetFormat
        }
        viewModelScope.launch {
            isGeneratingSub.value = true
            try {
                val sub = repository.generateSubscription(
                    honeypotCount = honeypotCount.value,
                    format = exportFormat.value,
                    onlyLowLatency = exportOnlyLowLatency.value
                )
                generatedSubscription.value = sub
                showExportModal.value = true
            } finally {
                isGeneratingSub.value = false
            }
        }
    }

    fun trigger7DayCleanup() {
        viewModelScope.launch {
            repository.execute7DayCleanup()
        }
    }

    fun retryDeadLetterNodes() {
        viewModelScope.launch {
            repository.retryDeadLetterNodes()
        }
    }

    fun addNewNode(uri: String, alias: String) {
        if (uri.isBlank()) return
        viewModelScope.launch {
            val parsed = com.example.engine.NodeParserUtils.parseProxyUri(uri)
            val finalAlias = if (alias.isNotBlank()) alias else (parsed?.alias ?: "Manual-Node")
            val node = NodeEntity(
                uri = uri,
                protocol = parsed?.protocol ?: FingerprintUtils.parseUriProtocol(uri),
                address = parsed?.address ?: "127.0.0.1",
                port = parsed?.port ?: 443,
                alias = finalAlias,
                fingerprintMd5 = parsed?.fingerprintMd5 ?: FingerprintUtils.generateMd5(uri),
                status = "PENDING"
            )
            repository.insertNode(node)
            repository.logEvent("INFO", "CRAWLER", "手动新增代理节点 [$finalAlias]. 已入队等待并发质检。")
            showAddNodeDialog.value = false
        }
    }

    fun addCrawlSource(name: String, type: String, url: String, intervalMinutes: Int) {
        if (name.isBlank() || url.isBlank()) return
        viewModelScope.launch {
            val source = CrawlSourceEntity(
                name = name,
                type = type,
                url = url,
                intervalMinutes = intervalMinutes
            )
            repository.addCrawlSource(source)
            repository.logEvent("INFO", "CRAWLER", "Added new crawl source [$name] ($type).")
            showAddSourceDialog.value = false
        }
    }

    fun deleteCrawlSource(id: Long) {
        viewModelScope.launch {
            repository.deleteCrawlSource(id)
        }
    }

    fun deleteNode(id: Long) {
        viewModelScope.launch {
            repository.deleteNode(id)
            if (selectedNode.value?.id == id) {
                selectedNode.value = null
            }
        }
    }

    fun updateNodeStatus(node: NodeEntity, newStatus: String) {
        viewModelScope.launch {
            repository.updateNode(node.copy(status = newStatus))
        }
    }

    fun clearLogs() {
        viewModelScope.launch {
            repository.clearLogs()
        }
    }
}
