/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.mamaaid.pregnancy.content.PrivacyPolicy
import com.mamaaid.pregnancy.content.Strings
import com.mamaaid.pregnancy.ui.components.Edge
import com.mamaaid.pregnancy.ui.components.FieldPage
import com.mamaaid.pregnancy.ui.components.Section
import com.mamaaid.pregnancy.ui.components.TopRow
import com.mamaaid.pregnancy.ui.components.text
import com.mamaaid.pregnancy.ui.theme.LocalFields

@Composable
fun PrivacyScreen(onBack: () -> Unit) {
    FieldPage(
        field = LocalFields.current.help,
        bottomSpace = 0.dp,
        header = {
            Column {
                TopRow(Strings.privacyPolicy.text, onBack)
                Column(Modifier.padding(horizontal = Edge).padding(bottom = 22.dp)) {
                    Text(
                        Strings.privacyPolicy.text,
                        style = MaterialTheme.typography.headlineLarge,
                        modifier = Modifier.semantics { heading() },
                    )
                    Text(PrivacyPolicy.UPDATED, style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
    ) {
        Section(Modifier.padding(horizontal = Edge)) {
            PrivacyPolicy.sections.forEach { section ->
                Text(
                    section.title,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 22.dp, bottom = 4.dp),
                )
                Text(section.body, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
