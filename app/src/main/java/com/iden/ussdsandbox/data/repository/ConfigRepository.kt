package com.iden.ussdsandbox.data.repository

import com.iden.ussdsandbox.data.local.dao.MacroDao
import com.iden.ussdsandbox.data.local.entity.MacroEntity
import kotlinx.coroutines.flow.Flow

/** CRUD facade over the saved flows (macros). */
class ConfigRepository(private val macroDao: MacroDao) {
    val macros: Flow<List<MacroEntity>> = macroDao.observeAll()

    suspend fun saveMacro(macro: MacroEntity) = macroDao.upsert(macro)
    suspend fun deleteMacro(macro: MacroEntity) = macroDao.delete(macro)
}
