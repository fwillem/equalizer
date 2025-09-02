
package com.example.equalizer.ui.dialogs

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.equalizer.R
import com.example.equalizer.ui.LocalGameManager
import com.example.equalizer.ui.preview.EqualizerPreview
import com.example.equalizer.ui.theme.NidoTheme


@Composable
fun QuitGameDialog(
    onConfirm: () -> Unit,
    onCancel: () -> Unit
) {
    val gameManager = LocalGameManager.current  // ✅ Retrieve injected GameManager

    AlertDialog(
        onDismissRequest = {
            gameManager.clearGameDialogEvent()
            onCancel()
        },
        title = { Text(stringResource(R.string.quit_game)) },
        text = { Text(stringResource(R.string.do_you_really_want_to_quit)) },
        confirmButton = {
            TextButton(onClick = {
                gameManager.clearGameDialogEvent()
                onConfirm()
            }) {
                Text(stringResource(R.string.yes))
            }
        },
        dismissButton = {
            TextButton(onClick = {
                gameManager.clearGameDialogEvent()
                onCancel()
            }) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

// @Preview(showBackground = true)
@EqualizerPreview(name = "QuitGameDialog")
@Composable
fun QuitGameDialogPreview() {
    NidoTheme {
        QuitGameDialog(
            onConfirm = {},
            onCancel = {})
    }
}