package com.example.equalizer.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.equalizer.R

// Variable used to check correctness version read on github by external agent such as AI agents
val gitHubDebug = "20/08/2025 10:48:00"

enum class VersionOptions {
    FULL,
    SHORT,
    DATE,
    TAG
}

/**
 * A small text label showing the current version and/or build date.
 *
 * @param modifier Modifier to position/pad this label
 * @param option Controls what to display: FULL, SHORT (just branch),
 *               DATE (just build time), or TAG (just git tag which displays savepoints also)
 */
@Composable
fun VersionLabel(
    modifier: Modifier = Modifier,
    option: VersionOptions = VersionOptions.FULL
) {
    val branchName = stringResource(R.string.branch_name)
    val buildTime = stringResource(R.string.build_time)
    val gitTag = stringResource(R.string.git_tag)

    val schemaVersion = com.example.equalizer.data.MigrationManager.CURRENT_SCHEMA_VERSION
    val suffix = "-$schemaVersion"

    val label = when (option) {
        VersionOptions.FULL -> "$branchName$suffix ($buildTime)"
        VersionOptions.SHORT -> "$branchName$suffix"
        VersionOptions.DATE -> buildTime // Date stays purely date
        VersionOptions.TAG -> "$gitTag$suffix"
    }

    Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        modifier = modifier
    )
}
