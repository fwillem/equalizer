package com.example.equalizer.data

import android.content.Context
import com.example.equalizer.utils.TRACE
import com.example.equalizer.utils.TraceLogLevel.*
import kotlinx.coroutines.flow.first

object MigrationManager {

    // Current Schema Version (Start at 2 since we just added 'starter' field)
    // Any data without version (implied 0/1) will be wiped based on strict policy.
    const val CURRENT_SCHEMA_VERSION = 2

    suspend fun checkAndMigrate(context: Context) {
        val storedVersion = EqualizerPreferences.schemaVersionFlow(context).first()
        
        TRACE(INFO) { "🔍 Schema Version Check: Stored=$storedVersion, Current=$CURRENT_SCHEMA_VERSION" }

        if (storedVersion == CURRENT_SCHEMA_VERSION) {
            TRACE(DEBUG) { "✅ Schema Checked. Version matches." }
            return
        }

        if (storedVersion == 0) {
            // Missing version -> Wipe (Strict Rule)
            TRACE(WARNING) { "⚠️ Schema Version MISSING (0). Wiping data." }
            performWipe(context)
            return
        }

        if (storedVersion < CURRENT_SCHEMA_VERSION) {
            // Old version -> Check if migratable
            // For now, strict rule: "If < Current -> Wipe" (since we have no K-window logic yet and accept wipe)
             TRACE(WARNING) { "⚠️ Schema Version OUTDATED ($storedVersion < $CURRENT_SCHEMA_VERSION). Wiping data." }
             performWipe(context)
             return
        }

        if (storedVersion > CURRENT_SCHEMA_VERSION) {
             // Future version -> Forward capability not supported -> Wipe
             TRACE(WARNING) { "⚠️ Schema Version FUTURE ($storedVersion > $CURRENT_SCHEMA_VERSION). Wiping data." }
             performWipe(context)
             return
        }
    }

    private suspend fun performWipe(context: Context) {
        TRACE(WARNING) { "🧨 WIPING ALL DATA due to schema mismatch." }
        EqualizerPreferences.debugClearAll(context)
        
        // After wipe, set the current version so we are clean
        EqualizerPreferences.setSchemaVersion(context, CURRENT_SCHEMA_VERSION)
        TRACE(INFO) { "✅ Data wiped. Schema initialized to v$CURRENT_SCHEMA_VERSION." }
    }
}
