package com.animeExplorer.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.animeExplorer.R
import com.animeExplorer.ui.animations.BounceAnimation
import com.animeExplorer.ui.animations.FadeInAnimation
import com.animeExplorer.ui.viewmodel.AnimeListError
import com.animeExplorer.util.AppConstants

@Composable
fun ListErrorContent(
    error: AnimeListError,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val offline = error == AnimeListError.OFFLINE
    ErrorContent(
        title = stringResource(if (offline) R.string.list_offline_title else R.string.list_failed_title),
        error = stringResource(if (offline) R.string.list_offline_message else R.string.list_failed_message),
        icon = painterResource(if (offline) R.drawable.ic_wifi_off else R.drawable.ic_list_error),
        retryText = stringResource(R.string.list_retry),
        onRetry = onRetry,
        modifier = modifier
    )
}

@Composable
fun ErrorContent(
    error: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = AppConstants.OOPS_MESSAGE,
    icon: Painter = rememberVectorPainter(Icons.Default.Warning),
    retryText: String = AppConstants.RETRY_TEXT
) {
    BounceAnimation(visible = true) {
        Column(
            modifier = modifier,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            FadeInAnimation(visible = true) {
                Icon(
                    painter = icon,
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            FadeInAnimation(visible = true) {
                Text(
                    text = title,
                    textAlign = TextAlign.Center,
                    lineHeight = 30.sp,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            FadeInAnimation(visible = true) {
                Text(
                    text = error,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    lineHeight = 24.sp
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            FadeInAnimation(visible = true) {
                Button(
                    onClick = onRetry,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = retryText,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ErrorContentPreview() {
    MaterialTheme {
        ErrorContent(
            error = AppConstants.NETWORK_ERROR_MESSAGE,
            onRetry = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ErrorContentShortMessagePreview() {
    MaterialTheme {
        ErrorContent(
            error = AppConstants.ERROR_TEXT,
            onRetry = {}
        )
    }
}
