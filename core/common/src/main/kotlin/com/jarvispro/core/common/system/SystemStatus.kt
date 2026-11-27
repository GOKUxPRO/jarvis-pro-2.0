package com.jarvispro.core.common.system

import com.jarvispro.core.common.model.AppPermission
import kotlinx.coroutines.flow.Flow

/** Emits whether the device currently has validated internet access. */
interface ConnectivityObserver {
    fun observeOnline(): Flow<Boolean>
}

/** Reports the current grant state of a permission. Requesting permissions is done by the UI layer. */
interface PermissionChecker {
    fun isGranted(permission: AppPermission): Boolean
}
