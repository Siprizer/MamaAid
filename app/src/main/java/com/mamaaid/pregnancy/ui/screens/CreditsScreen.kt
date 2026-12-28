/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.mamaaid.pregnancy.R
import com.mamaaid.pregnancy.content.Credit
import com.mamaaid.pregnancy.content.Credits
import com.mamaaid.pregnancy.content.Strings
import com.mamaaid.pregnancy.ui.components.Edge
import com.mamaaid.pregnancy.ui.components.FieldPage
import com.mamaaid.pregnancy.ui.components.Section
import com.mamaaid.pregnancy.ui.components.TextLink
import com.mamaaid.pregnancy.ui.components.TopRow
import com.mamaaid.pregnancy.ui.components.text
import com.mamaaid.pregnancy.ui.theme.LocalFields

/** Who made the photo, the letters and the icons, and what allows the app to use them. */
@Composable
fun CreditsScreen(onBack: () -> Unit) {
    FieldPage(
        field = LocalFields.current.help,
        bottomSpace = 0.dp,
        header = {
            Column {
                TopRow(Strings.photoCredits.text, onBack)
                Text(
                    Strings.photoCredits.text,
                    style = MaterialTheme.typography.headlineLarge,
                    modifier = Modifier
                        .padding(horizontal = Edge)
                        .padding(bottom = 22.dp)
                        .semantics { heading() },
                )
            }
        },
    ) {
        Section(Modifier.padding(horizontal = Edge).padding(top = 24.dp)) {
            Image(
                painterResource(R.drawable.mother_and_baby),
                contentDescription = null,
                modifier = Modifier.size(168.dp).clip(CircleShape),
            )
            CreditText(Credits.photo)
            Text(Credits.NO_ENDORSEMENT, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(8.dp))
            Credits.others.forEach { CreditText(it) }
        }
    }
}

@Composable
private fun CreditText(credit: Credit) {
    val context = LocalContext.current
    Text(
        credit.title,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(top = 18.dp, bottom = 4.dp).semantics { heading() },
    )
    Text(credit.body, style = MaterialTheme.typography.bodyMedium)
    credit.links.forEach { link -> TextLink(link.label, onClick = { context.openPage(link.url) }) }
}
