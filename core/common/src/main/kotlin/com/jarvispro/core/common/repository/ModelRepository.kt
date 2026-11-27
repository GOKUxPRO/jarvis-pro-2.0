package com.jarvispro.core.common.repository

import com.jarvispro.core.common.model.ModelAssignments
import com.jarvispro.core.common.model.ProviderAccount
import kotlinx.coroutines.flow.Flow

interface ModelRepository {
    fun observeProviderAccounts(): Flow<List<ProviderAccount>>

    fun observeAssignments(): Flow<ModelAssignments>

    /** Sets the primary account. Passing null clears it. Unknown ids are rejected. */
    suspend fun setPrimary(accountId: String?)

    /** Sets the backup account. Passing null clears it. Unknown ids are rejected. */
    suspend fun setBackup(accountId: String?)
}
