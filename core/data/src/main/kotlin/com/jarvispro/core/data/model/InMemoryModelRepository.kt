package com.jarvispro.core.data.model

import com.jarvispro.core.common.model.ModelAssignments
import com.jarvispro.core.common.model.ProviderAccount
import com.jarvispro.core.common.repository.ModelRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/**
 * Holds provider accounts in memory. Real accounts, encrypted key storage and connection tests
 * arrive in Milestone 4. Until then no accounts exist, and this repository reflects that.
 */
class InMemoryModelRepository : ModelRepository {

    private val accounts = MutableStateFlow<List<ProviderAccount>>(emptyList())
    private val assignments = MutableStateFlow(ModelAssignments())

    override fun observeProviderAccounts(): Flow<List<ProviderAccount>> = accounts

    override fun observeAssignments(): Flow<ModelAssignments> = assignments

    override suspend fun setPrimary(accountId: String?) {
        requireKnownAccount(accountId)
        assignments.update { it.copy(primaryAccountId = accountId) }
    }

    override suspend fun setBackup(accountId: String?) {
        requireKnownAccount(accountId)
        assignments.update { it.copy(backupAccountId = accountId) }
    }

    private fun requireKnownAccount(accountId: String?) {
        require(accountId == null || accounts.value.any { it.id == accountId }) {
            "Unknown provider account"
        }
    }
}
