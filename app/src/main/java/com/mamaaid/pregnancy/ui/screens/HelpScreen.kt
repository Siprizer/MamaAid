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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.mamaaid.pregnancy.content.HelpContent
import com.mamaaid.pregnancy.content.PhoneLine
import com.mamaaid.pregnancy.content.PrivacyPolicy
import com.mamaaid.pregnancy.content.Strings
import com.mamaaid.pregnancy.ui.components.BigNumber
import com.mamaaid.pregnancy.ui.components.CapFontScale
import com.mamaaid.pregnancy.ui.components.DangerBand
import com.mamaaid.pregnancy.ui.components.Edge
import com.mamaaid.pregnancy.ui.components.FieldPage
import com.mamaaid.pregnancy.ui.components.Heading
import com.mamaaid.pregnancy.ui.components.PlusMinus
import com.mamaaid.pregnancy.ui.components.Section
import com.mamaaid.pregnancy.ui.components.TextLink
import com.mamaaid.pregnancy.ui.components.TopRow
import com.mamaaid.pregnancy.ui.components.Unfold
import com.mamaaid.pregnancy.ui.components.text
import com.mamaaid.pregnancy.ui.theme.LocalFields

@Composable
fun HelpScreen(onOpenDangerSigns: () -> Unit, onOpenPrivacy: () -> Unit, onOpenCredits: () -> Unit) {
    val context = LocalContext.current
    FieldPage(
        field = LocalFields.current.help,
        header = {
            Column(Modifier.padding(bottom = 14.dp)) {
                TopRow(Strings.helpTitle.text)
                HelpContent.phoneLines.forEach { line -> PhoneNumber(line) { context.dial(line.number) } }
            }
        },
    ) {
        DangerBand("help", onOpenDangerSigns)
        Section {
            Heading(Strings.questions.text)
            Questions()
            Heading(Strings.aboutTitle.text)
            Text(
                HelpContent.about.text,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = Edge),
            )
            Spacer(Modifier.height(8.dp))
            TextLink(Strings.privacyPolicy.text, onOpenPrivacy, Modifier.padding(horizontal = Edge))
            TextLink(Strings.photoCredits.text, onOpenCredits, Modifier.padding(horizontal = Edge))
            TextLink(Strings.writeToUs.text, context::writeToUs, Modifier.padding(horizontal = Edge))
        }
    }
}

/** The number itself is the button. Short emergency numbers are set as large as they will go. */
@Composable
private fun PhoneNumber(line: PhoneLine, onClick: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = Edge, vertical = 10.dp),
    ) {
        CapFontScale(1.2f) {
            BigNumber(
                line.number,
                if (line.number.length <= 3) {
                    MaterialTheme.typography.displayMedium
                } else {
                    MaterialTheme.typography.headlineLarge
                },
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(line.name.text, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun Questions() {
    var open by rememberSaveable { mutableIntStateOf(-1) }
    HelpContent.questions.forEachIndexed { index, item ->
        val isOpen = open == index
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(onClickLabel = (if (isOpen) Strings.showLess else Strings.showMore).text) {
                    open = if (isOpen) -1 else index
                }
                .heightIn(min = 56.dp)
                .padding(horizontal = Edge, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(item.question.text, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(16.dp))
            PlusMinus(isOpen)
        }
        Unfold(isOpen) {
            Text(
                item.answer.text,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(start = Edge, end = 54.dp, bottom = 16.dp),
            )
        }
    }
}

/** Opens the dialler with the number filled in. The mother presses call herself. */
fun Context.dial(number: String) =
    open(Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", number.filter(Char::isDigit), null)))

private fun Context.writeToUs() =
    open(Intent(Intent.ACTION_SENDTO, Uri.fromParts("mailto", PrivacyPolicy.EMAIL, null)))

/** Opens a web page in the browser. MamaAid itself has no internet permission. */
fun Context.openPage(url: String) = open(Intent(Intent.ACTION_VIEW, Uri.parse(url)))

private fun Context.open(intent: Intent) {
    try {
        startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        // No dialler, mail app or browser, for example on a tablet. The number is still on the screen.
    }
}
