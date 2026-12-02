package com.example.wif.data

import android.content.Context
import androidx.room.withTransaction
import com.example.wif.data.room.WifRoomDatabase
import com.example.wif.data.room.readData
import com.example.wif.data.room.writeData
import com.example.wif.domain.DemoData
import com.example.wif.domain.DemoStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class RoomDemoStore internal constructor(
    private val database: WifRoomDatabase,
    private val loadLegacy: () -> DemoData? = { null }
) : DemoStore {
    constructor(context: Context) : this(
        WifRoomDatabase.open(context.applicationContext),
        LegacyDataImporter(context.applicationContext.filesDir.resolve("demo-v1.json"))::read
    )

    private val dao = database.storageDao()
    override val data: Flow<DemoData> = flow {
        initialize()
        emitAll(dao.observeRevision().map { database.withTransaction { database.readData() } }
            .distinctUntilChanged())
    }.flowOn(Dispatchers.IO)

    private suspend fun initialize() {
        database.withTransaction {
            if (dao.state() == null) database.writeData(
                loadLegacy() ?: DemoData(linkSchemaVersion = 1), revision = 1
            )
        }
    }

    override suspend fun update(transform: (DemoData) -> DemoData) = withContext(Dispatchers.IO) {
        initialize()
        database.withTransaction {
            val before = database.readData()
            val after = transform(before)
            if (after != before) database.writeData(
                after,
                revision = checkNotNull(dao.state()).revision + 1
            )
        }
    }
}
