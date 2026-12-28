/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy.content

data class CreditLink(val label: String, val url: String)

data class Credit(val title: String, val body: String, val links: List<CreditLink>)

/** English only, because these are the names and licences as their owners give them. */
object Credits {
    val photo = Credit(
        title = "Mothers and babies in Karamoja, Uganda",
        body = "Photo: Tine Frank, USAID, 2017.\n" +
            "Licence: public domain, as a work of the United States government.\n" +
            "Changes: cropped to a circle. In dark mode it is shown less bright.",
        links = listOf(
            CreditLink(
                "See it on Wikimedia Commons",
                "https://commons.wikimedia.org/wiki/File:Empowering_women_to_build_resilience_in_Karamoja,_Uganda_(24768122127).jpg",
            ),
            CreditLink("See the original on Flickr", "https://www.flickr.com/photos/57424551@N06/24768122127"),
        ),
    )

    const val NO_ENDORSEMENT =
        "USAID, the photographer and the people in the photo have no part in MamaAid and do not endorse it."

    val others = listOf(
        Credit(
            title = "Letters",
            body = "Paytone One by the Paytone Project Authors, and Atkinson Hyperlegible Next by its project authors. " +
                "Licence: SIL Open Font License 1.1. Some characters that the app does not use were removed.",
            links = listOf(CreditLink("Read the font licence", "https://openfontlicense.org")),
        ),
        Credit(
            title = "Icons",
            body = "Material Symbols by Google. Licence: Apache License 2.0.",
            links = listOf(CreditLink("Read the icon licence", "https://www.apache.org/licenses/LICENSE-2.0")),
        ),
    )
}
