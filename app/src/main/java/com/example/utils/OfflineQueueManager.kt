package com.example.utils

import android.content.Context
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

data class QueuedAction(
    val id: String,
    val type: String,
    val payloadJson: String,
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * Enterprise Offline Action Queue Manager for ZeroWait Customer App.
 * Queues user operations performed offline and executes them upon network reconnection.
 */
class OfflineQueueManager(context: Context) {

    private val prefs = context.getSharedPreferences("zerowait_offline_queue", Context.MODE_PRIVATE)

    private val _pendingCount = MutableStateFlow(0)
    val pendingCount: StateFlow<Int> = _pendingCount.asStateFlow()

    private val scope = CoroutineScope(Dispatchers.IO)

    init {
        updatePendingCount()
    }

    @Synchronized
    fun enqueueAction(type: String, payloadMap: Map<String, Any>) {
        try {
            val currentQueue = getQueue()
            val id = "action_${System.currentTimeMillis()}_${(100..999).random()}"
            val payloadJson = JSONObject(payloadMap).toString()

            val action = QueuedAction(id, type, payloadJson)
            currentQueue.add(action)

            saveQueue(currentQueue)
            updatePendingCount()
            Log.d("OfflineQueueManager", "Enqueued offline action: $type ($id)")
        } catch (e: Exception) {
            Log.e("OfflineQueueManager", "Failed to enqueue action: ${e.message}")
        }
    }

    fun processQueue(onExecuteAction: suspend (QueuedAction) -> Boolean) {
        scope.launch {
            val queue = getQueue()
            if (queue.isEmpty()) return@launch

            Log.d("OfflineQueueManager", "Processing ${queue.size} queued offline actions...")
            val remainingQueue = mutableListOf<QueuedAction>()

            for (action in queue) {
                try {
                    val success = onExecuteAction(action)
                    if (!success) {
                        remainingQueue.add(action)
                    } else {
                        Log.d("OfflineQueueManager", "Successfully executed queued action: ${action.type}")
                    }
                } catch (e: Exception) {
                    Log.e("OfflineQueueManager", "Error processing action ${action.id}: ${e.message}")
                    remainingQueue.add(action)
                }
            }

            saveQueue(remainingQueue)
            updatePendingCount()
        }
    }

    @Synchronized
    private fun getQueue(): MutableList<QueuedAction> {
        val list = mutableListOf<QueuedAction>()
        val rawJson = prefs.getString("queue_data", null) ?: return list
        try {
            val array = JSONArray(rawJson)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    QueuedAction(
                        id = obj.getString("id"),
                        type = obj.getString("type"),
                        payloadJson = obj.getString("payloadJson"),
                        timestamp = obj.optLong("timestamp", System.currentTimeMillis())
                    )
                )
            }
        } catch (e: Exception) {
            Log.e("OfflineQueueManager", "Failed to parse queue JSON: ${e.message}")
        }
        return list
    }

    @Synchronized
    private fun saveQueue(queue: List<QueuedAction>) {
        try {
            val array = JSONArray()
            for (action in queue) {
                val obj = JSONObject().apply {
                    put("id", action.id)
                    put("type", action.type)
                    put("payloadJson", action.payloadJson)
                    put("timestamp", action.timestamp)
                }
                array.put(obj)
            }
            prefs.edit().putString("queue_data", array.toString()).apply()
        } catch (e: Exception) {
            Log.e("OfflineQueueManager", "Failed to save queue: ${e.message}")
        }
    }

    private fun updatePendingCount() {
        _pendingCount.value = getQueue().size
    }
}
