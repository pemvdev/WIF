package com.example.wif.data

import android.content.Context
import androidx.datastore.core.CorruptionException
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.Serializer
import com.example.wif.domain.DemoData
import com.example.wif.domain.DemoStore
import java.io.InputStream
import java.io.OutputStream
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

private object DemoSerializer : Serializer<DemoData> {
    override val defaultValue = DemoData(linkSchemaVersion = 1)
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    override suspend fun readFrom(input: InputStream): DemoData = try {
        migrateLocalAccounts(migrateNoticeAudiences(migrateLinks(json.decodeFromString<DemoData>(input.readBytes().decodeToString()))))
    } catch (error: SerializationException) {
        throw CorruptionException("Não foi possível ler os dados de demonstração.", error)
    }
    override suspend fun writeTo(t: DemoData, output: OutputStream) { output.write(json.encodeToString(t).encodeToByteArray()) }
}

class LocalDemoStore(context: Context) : DemoStore {
    private val store = DataStoreFactory.create(serializer = DemoSerializer, produceFile = { context.filesDir.resolve("demo-v1.json") })
    override val data = store.data
    override suspend fun update(transform: (DemoData) -> DemoData) { store.updateData(transform) }
}
