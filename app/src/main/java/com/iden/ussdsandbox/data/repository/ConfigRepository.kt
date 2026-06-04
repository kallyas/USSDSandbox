package com.iden.ussdsandbox.data.repository

import com.iden.ussdsandbox.data.local.dao.MacroDao
import com.iden.ussdsandbox.data.local.dao.MockProfileDao
import com.iden.ussdsandbox.data.local.dao.TargetConfigDao
import com.iden.ussdsandbox.data.local.entity.MacroEntity
import com.iden.ussdsandbox.data.local.entity.MockProfileEntity
import com.iden.ussdsandbox.data.local.entity.TargetConfigEntity
import com.iden.ussdsandbox.domain.model.ProtocolStrategy
import kotlinx.coroutines.flow.Flow

/** CRUD facade over the persisted target URLs, mock profiles and macros. */
class ConfigRepository(
    private val targetConfigDao: TargetConfigDao,
    private val mockProfileDao: MockProfileDao,
    private val macroDao: MacroDao,
) {
    val targets: Flow<List<TargetConfigEntity>> = targetConfigDao.observeAll()
    val profiles: Flow<List<MockProfileEntity>> = mockProfileDao.observeAll()
    val macros: Flow<List<MacroEntity>> = macroDao.observeAll()

    suspend fun saveTarget(target: TargetConfigEntity) = targetConfigDao.upsert(target)
    suspend fun deleteTarget(target: TargetConfigEntity) = targetConfigDao.delete(target)

    suspend fun saveProfile(profile: MockProfileEntity) = mockProfileDao.upsert(profile)
    suspend fun deleteProfile(profile: MockProfileEntity) = mockProfileDao.delete(profile)

    suspend fun saveMacro(macro: MacroEntity) = macroDao.upsert(macro)
    suspend fun deleteMacro(macro: MacroEntity) = macroDao.delete(macro)

    /** Populates illustrative defaults the first time the app is opened. */
    suspend fun seedIfEmpty() {
        if (targetConfigDao.count() == 0) {
            targetConfigDao.upsert(
                TargetConfigEntity(
                    name = "Local Emulator Loopback",
                    url = "http://10.0.2.2:8000/ussd",
                    strategy = ProtocolStrategy.AFRICAS_TALKING.name,
                ),
            )
            targetConfigDao.upsert(
                TargetConfigEntity(
                    name = "Staging — MTN SDP",
                    url = "https://staging.example.com/mtn/ussd",
                    strategy = ProtocolStrategy.MTN_DIRECT.name,
                ),
            )
        }
        if (mockProfileDao.count() == 0) {
            mockProfileDao.upsert(
                MockProfileEntity(
                    name = "MTN UG Test SIM",
                    msisdn = "256770000000",
                    networkCode = "64110",
                    serviceCode = "*165#",
                ),
            )
            mockProfileDao.upsert(
                MockProfileEntity(
                    name = "Airtel UG Test SIM",
                    msisdn = "256750000000",
                    networkCode = "64114",
                    serviceCode = "*185#",
                ),
            )
        }
        if (macroDao.count() == 0) {
            macroDao.upsert(
                MacroEntity(
                    name = "Check MoMo Balance",
                    serviceCode = "*165#",
                    steps = listOf("1", "4", "1", "1234"),
                ),
            )
        }
    }
}
