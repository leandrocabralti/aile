package com.aile.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.aile.data.local.dao.AppMetadataDao
import com.aile.data.local.entity.AppMetadataEntity
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class AppDatabaseTest {

    private lateinit var context: Context
    private lateinit var database: AppDatabase
    private lateinit var appMetadataDao: AppMetadataDao

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(
            context,
            AppDatabase::class.java,
        )
            .allowMainThreadQueries()
            .build()
        appMetadataDao = database.appMetadataDao()
    }

    @After
    fun tearDown() {
        database.close()
        AppDatabase.clearInstance()
    }

    @Test
    fun getInstance_returnsSameSingletonInstance() {
        val firstInstance = AppDatabase.getInstance(context)
        val secondInstance = AppDatabase.getInstance(context)

        assertSame(firstInstance, secondInstance)
    }

    @Test
    fun clearInstance_resetsSingletonInstance() {
        val firstInstance = AppDatabase.getInstance(context)

        AppDatabase.clearInstance()
        val secondInstance = AppDatabase.getInstance(context)

        assertNotSame(firstInstance, secondInstance)
    }

    @Test
    fun exportedSchemaFile_existsForCurrentDatabaseVersion() {
        val schemaRelativePath =
            "schemas/com.aile.data.local.AppDatabase/${AppDatabase.DATABASE_VERSION}.json"
        val moduleRelative = File(schemaRelativePath)
        val schemaFile = if (moduleRelative.exists()) {
            moduleRelative
        } else {
            File("app/$schemaRelativePath")
        }

        assertTrue("Expected exported schema at ${schemaFile.path}", schemaFile.exists())
    }

    @Test
    fun upsertAndGetByKey_persistsAndRetrievesEntity() = runTest {
        val entity = AppMetadataEntity(
            key = "last_sync",
            value = "2026-12-18T19:00:00Z",
            updatedAt = 1_766_084_400_000L,
        )

        appMetadataDao.upsert(entity)
        val stored = appMetadataDao.getByKey("last_sync")

        assertEquals(entity, stored)
    }

    @Test
    fun upsert_replacesExistingEntryWithSameKey() = runTest {
        val initial = AppMetadataEntity(
            key = "theme_mode",
            value = "light",
            updatedAt = 100L,
        )
        val updated = AppMetadataEntity(
            key = "theme_mode",
            value = "dark",
            updatedAt = 200L,
        )

        appMetadataDao.upsert(initial)
        appMetadataDao.upsert(updated)

        val stored = appMetadataDao.getByKey("theme_mode")
        val all = appMetadataDao.observeAll().first()

        assertEquals(updated, stored)
        assertEquals(listOf(updated), all)
    }

    @Test
    fun getByKey_returnsNullWhenKeyDoesNotExist() = runTest {
        val result = appMetadataDao.getByKey("non_existent_key")

        assertNull(result)
    }

    @Test
    fun observeByKey_emitsStoredEntity() = runTest {
        val entity = AppMetadataEntity(
            key = "onboarding_completed",
            value = "true",
            updatedAt = 300L,
        )

        assertNull(appMetadataDao.observeByKey("onboarding_completed").first())

        appMetadataDao.upsert(entity)

        assertEquals(entity, appMetadataDao.observeByKey("onboarding_completed").first())
    }

    @Test
    fun observeAll_returnsEntriesOrderedByKey() = runTest {
        val entryB = AppMetadataEntity(key = "b_key", value = "2", updatedAt = 20L)
        val entryA = AppMetadataEntity(key = "a_key", value = "1", updatedAt = 10L)

        appMetadataDao.upsert(entryB)
        appMetadataDao.upsert(entryA)

        val all = appMetadataDao.observeAll().first()

        assertEquals(listOf(entryA, entryB), all)
    }

    @Test
    fun deleteByKey_removesOnlyTargetEntry() = runTest {
        val kept = AppMetadataEntity(key = "keep", value = "yes", updatedAt = 10L)
        val removed = AppMetadataEntity(key = "remove", value = "no", updatedAt = 20L)

        appMetadataDao.upsert(kept)
        appMetadataDao.upsert(removed)
        appMetadataDao.deleteByKey("remove")

        assertNull(appMetadataDao.getByKey("remove"))
        assertEquals(kept, appMetadataDao.getByKey("keep"))
    }

    @Test
    fun clearAll_removesAllEntries() = runTest {
        appMetadataDao.upsert(AppMetadataEntity(key = "k1", value = "v1", updatedAt = 1L))
        appMetadataDao.upsert(AppMetadataEntity(key = "k2", value = "v2", updatedAt = 2L))

        appMetadataDao.clearAll()

        assertTrue(appMetadataDao.observeAll().first().isEmpty())
    }
}
