package com.datnuclear.daysleft.data

import com.datnuclear.daysleft.domain.EventSnapshot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

interface EventChangeSink {
    suspend fun onEventsChanged()
}

@Singleton
class EventRepository @Inject constructor(
    private val dao: EventDao,
    private val changes: EventChangeSink,
) {
    fun observeAll(): Flow<List<EventSnapshot>> = dao.observeAll().map { rows -> rows.map { it.toSnapshot() } }

    suspend fun get(id: String): EventSnapshot? = dao.get(id)?.toSnapshot()

    suspend fun count(): Int = dao.count()

    suspend fun upsert(snapshot: EventSnapshot) {
        dao.upsert(snapshot.toEntity())
        changes.onEventsChanged()
    }

    suspend fun delete(id: String) {
        dao.delete(id)
        changes.onEventsChanged()
    }
}
