package com.taha.cinescout.ui.components

import androidx.compose.material3.*
import androidx.compose.runtime.*

@Composable
fun RateDialog(
    initial: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var rating by remember { mutableStateOf(initial) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { onConfirm(rating) }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        title = {
            Text("Rate this movie")
        },
        text = {
            StarRating(
                rating = rating,
                onRatingChange = { newValue ->
                    rating = newValue
                }
            )
        }
    )
}
