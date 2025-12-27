package com.example.quiztime.presentation.quiz.component

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.quiztime.presentation.dashboard.component.NameEditDialog

@Composable
fun ExitQuizDialog(
    modifier: Modifier = Modifier,
    isOpen: Boolean,
    title: String = "Exit Quiz?",
    confirmButtonText: String = "Exit",
    dismissButtonText: String = "No",
    onDialogDismiss: () -> Unit,
    onConfirmButtonClick: () -> Unit
) {

    if (isOpen){
        AlertDialog(
            modifier = modifier,
            onDismissRequest = onDialogDismiss,
            confirmButton = {
                TextButton(onClick = onConfirmButtonClick) {
                    Text(text = confirmButtonText)
                }
            },
            dismissButton = {
                TextButton(onClick = onDialogDismiss) {
                    Text(text = dismissButtonText)
                }
            },
            title = { Text(text = title) },
            text = {
               Text(text = "Are you sure, you want to exit?")
            }
        )
    }
}

@Preview
@Composable
private fun PreviewExitQuizDialog() {
    ExitQuizDialog(
        isOpen = true,
        onDialogDismiss = {},
        onConfirmButtonClick = {}
    )
}