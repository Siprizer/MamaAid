/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy.ui.screens

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.mamaaid.pregnancy.R
import com.mamaaid.pregnancy.content.HelpContent
import com.mamaaid.pregnancy.content.PhoneLine
import com.mamaaid.pregnancy.content.PrivacyPolicy
import com.mamaaid.pregnancy.content.Strings
import com.mamaaid.pregnancy.ui.components.DangerSignsLink
import com.mamaaid.pregnancy.ui.components.Expandable
import com.mamaaid.pregnancy.ui.components.Page
import com.mamaaid.pregnancy.ui.components.PageHeader
import com.mamaaid.pregnancy.ui.components.ScreenPadding
import com.mamaaid.pregnancy.ui.components.SectionTitle
import com.mamaaid.pregnancy.ui.components.text

@Composable
fun HelpScreen(onOpenDangerSigns: () -> Unit, onOpenPrivacy: () -> Unit) {
    val context = LocalContext.current
    Page {
        PageHeader(Strings.helpTitle.text)
        DangerSignsLink(onOpenDangerSigns)

        SectionTitle(Strings.phoneNumbers.text)
        HelpContent.phoneLines.forEach { line -> PhoneRow(line) { context.dial(line.number) } }

        SectionTitle(Strings.questions.text)
        Questions()

        SectionTitle(Strings.aboutTitle.text)
        Text(
            HelpContent.about.text,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(horizontal = ScreenPadding),
        )
        TextButton(onClick = onOpenPrivacy, modifier = Modifier.padding(horizontal = 8.dp)) {
            Text(Strings.privacyPolicy.text)
        }
        TextButton(onClick = context::writeToUs, modifier = Modifier.padding(horizontal = 8.dp)) {
            Text(Strings.writeToUs.text)
        }
    }
}

@Composable
private fun PhoneRow(line: PhoneLine, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .heightIn(min = 60.dp)
            .padding(horizontal = ScreenPadding, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painterResource(R.drawable.ic_call),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(26.dp),
        )
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(line.name.text, style = MaterialTheme.typography.bodyLarge)
            Text(line.number, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun Questions() {
    var open by rememberSaveable { mutableIntStateOf(-1) }
    HelpContent.questions.forEachIndexed { index, item ->
        Expandable(
            expanded = open == index,
            onToggle = { open = if (open == index) -1 else index },
            title = { Text(item.question.text, style = MaterialTheme.typography.titleSmall) },
        ) {
            Text(
                item.answer.text,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(horizontal = ScreenPadding).padding(bottom = 16.dp),
            )
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}

/** Opens the dialler with the number filled in. The mother presses call herself. */
fun Context.dial(number: String) =
    open(Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", number.filter(Char::isDigit), null)))

private fun Context.writeToUs() =
    open(Intent(Intent.ACTION_SENDTO, Uri.fromParts("mailto", PrivacyPolicy.EMAIL, null)))

private fun Context.open(intent: Intent) {
    try {
        startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        // No dialler or mail app, for example on a tablet. The number is still on the screen.
    }
}
