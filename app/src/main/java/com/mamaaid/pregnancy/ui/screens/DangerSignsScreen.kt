/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mamaaid.pregnancy.R
import com.mamaaid.pregnancy.content.HelpContent
import com.mamaaid.pregnancy.content.Strings
import com.mamaaid.pregnancy.data.Language
import com.mamaaid.pregnancy.data.Tr
import com.mamaaid.pregnancy.ui.components.LocalLanguage
import com.mamaaid.pregnancy.ui.components.Page
import com.mamaaid.pregnancy.ui.components.PageHeader
import com.mamaaid.pregnancy.ui.components.ScreenPadding
import com.mamaaid.pregnancy.ui.components.SectionTitle
import com.mamaaid.pregnancy.ui.components.text

/** The page that matters most, so it has no tabs and the call button never scrolls away. */
@Composable
fun DangerSignsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    Column(Modifier.fillMaxSize()) {
        Page(Modifier.weight(1f)) {
            PageHeader(Strings.dangerSigns.text, onBack)
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.error)
                    .padding(horizontal = ScreenPadding, vertical = 18.dp),
            ) {
                Text(
                    Strings.dangerAction.text,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onError,
                )
            }
            HelpContent.dangerGroups.forEach { group ->
                SectionTitle(group.title.text)
                group.signs.forEach { DangerRow(it) }
            }
        }

        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ScreenPadding, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Button(
                    onClick = { context.dial(HelpContent.AMBULANCE.number) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                ) {
                    Icon(painterResource(R.drawable.ic_call), null, Modifier.size(22.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(Strings.callAmbulance.text, style = MaterialTheme.typography.titleMedium)
                }
                Text(
                    Strings.dangerCallNote.text,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun DangerRow(sign: Tr) {
    Row(Modifier.fillMaxWidth().padding(horizontal = ScreenPadding, vertical = 9.dp)) {
        Icon(
            painterResource(R.drawable.ic_warning),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(24.dp),
        )
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(sign.text, style = MaterialTheme.typography.bodyLarge)
            // A mistake here could cost a life, so other languages keep the English beside them.
            if (LocalLanguage.current != Language.ENGLISH) {
                Text(
                    sign.en,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
