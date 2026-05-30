package com.example.foxtune.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.foxtune.R
import com.example.foxtune.model.MusicService
import com.example.foxtune.ui.components.ServiceCard
import com.example.foxtune.ui.theme.FoxOrange
import com.example.foxtune.ui.theme.TextSecondary

@Composable
fun HomeScreen(
    onServiceClick: (MusicService) -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.app_brand),
            style = MaterialTheme.typography.headlineMedium,
            color = FoxOrange,
        )
        Text(
            text = stringResource(R.string.app_tagline),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp, bottom = 28.dp),
        )

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            MusicService.defaults.forEach { service ->
                ServiceCard(
                    service = service,
                    onClick = { onServiceClick(service) },
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedButton(
            onClick = { /* P2: custom services */ },
            modifier = Modifier.fillMaxWidth(),
            enabled = false,
        ) {
            Text(stringResource(R.string.add_service))
        }

        Spacer(modifier = Modifier.height(12.dp))

        TextButton(
            onClick = onSettingsClick,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.settings))
        }
    }
}
