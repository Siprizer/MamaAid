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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.mamaaid.pregnancy.content.HelpContent
import com.mamaaid.pregnancy.content.Strings
import com.mamaaid.pregnancy.data.Language
import com.mamaaid.pregnancy.data.Tr
import com.mamaaid.pregnancy.ui.beads.Glass
import com.mamaaid.pregnancy.ui.components.BandedButton
import com.mamaaid.pregnancy.ui.components.Edge
import com.mamaaid.pregnancy.ui.components.FieldPage
import com.mamaaid.pregnancy.ui.components.Heading
import com.mamaaid.pregnancy.ui.components.LocalLanguage
import com.mamaaid.pregnancy.ui.components.Section
import com.mamaaid.pregnancy.ui.components.TopRow
import com.mamaaid.pregnancy.ui.components.text
import com.mamaaid.pregnancy.ui.theme.LocalFields
import com.mamaaid.pregnancy.ui.theme.Night

/** The page that matters most, so it has no tabs and the call button never scrolls away. */
@Composable
fun DangerSignsScreen(onBack: () -> Unit) {
    val fields = LocalFields.current
    Box(Modifier.fillMaxSize()) {
        FieldPage(
            field = fields.danger,
            onField = fields.onDanger,
            bottomSpace = 82.dp,
            header = {
                Column {
                    TopRow(Strings.dangerSigns.text, onBack)
                    Column(Modifier.padding(horizontal = Edge).padding(bottom = 24.dp)) {
                        Text(
                            Strings.dangerSigns.text,
                            style = MaterialTheme.typography.displaySmall,
                            modifier = Modifier.semantics { heading() },
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(Strings.dangerAction.text, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            },
        ) {
            Section {
                HelpContent.dangerGroups.forEach { group ->
                    Heading(group.title.text)
                    group.signs.forEach { DangerRow(it) }
                }
            }
        }
        CallBar(Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
private fun DangerRow(sign: Tr) {
    Column(Modifier.fillMaxWidth().padding(horizontal = Edge)) {
        Text(
            sign.text,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(top = 10.dp),
        )
        // A mistake here could cost a life, so other languages keep the English beside them.
        if (LocalLanguage.current != Language.ENGLISH) {
            Text(
                sign.en,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        HorizontalDivider(Modifier.padding(top = 10.dp), color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@Composable
private fun CallBar(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val fields = LocalFields.current
    Column(
        modifier.fillMaxWidth().background(Night),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Section {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = Edge, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    Strings.dangerCallNote.text,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(14.dp))
                BandedButton(
                    Strings.callAmbulance.text,
                    onClick = { context.dial(HelpContent.AMBULANCE.number) },
                    container = fields.danger,
                    content = fields.onDanger,
                    bands = listOf(Night, Glass.Yellow.color),
                )
            }
        }
        Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
    }
}
