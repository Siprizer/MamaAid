/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy.content

import com.mamaaid.pregnancy.data.Tr

data class Question(val question: Tr, val answer: Tr)

data class DangerGroup(val title: Tr, val signs: List<Tr>)

data class PhoneLine(val name: Tr, val number: String)

object HelpContent {
    val AMBULANCE = PhoneLine(Tr("Ambulance, free", "Ambulensi, ya bwereere"), "912")

    val phoneLines = listOf(
        AMBULANCE,
        PhoneLine(Tr("Ministry of Health, free", "Minisitule y'Ebyobulamu, ya bwereere"), "0800 100 066"),
    )

    /** Sources: UNICEF Uganda key family care practices, and WHO Essential Newborn Care. */
    val dangerGroups = listOf(
        DangerGroup(
            Tr("While you are pregnant", "Ng'oli lubuto"),
            listOf(
                Tr("Bleeding from the vagina", "Okuvaamu omusaayi mu bukyala"),
                Tr("Water breaks before labour pains start", "Amazzi okuyiika ng'ebisa tebinnatandika"),
                Tr("Very bad headache, or blurred vision", "Omutwe okuluma ennyo, oba obutalaba bulungi"),
                Tr("Swelling of the face, hands or feet", "Okuzimba mu maaso, engalo oba ebigere"),
                Tr("Fits", "Okwesika oba okugwa ensimbu"),
                Tr("High fever, or too weak to get up", "Omubiri okwokya ennyo, oba okulemererwa okuyimuka olw'obunafu"),
                Tr("Bad pain in the belly or chest", "Olubuto oba ekifuba okuluma ennyo"),
                Tr("Fast breathing, or trouble breathing", "Okussa amangu, oba okuzibuwalirwa okussa"),
                Tr("The baby moves less, or stops moving", "Omwana ali mu lubuto okuzannya ekitono, oba okulekera awo okuzannya"),
            ),
        ),
        DangerGroup(
            Tr("After the birth", "Ng'omaze okuzaala"),
            listOf(
                Tr("Heavy bleeding", "Okuvaamu omusaayi omungi"),
                Tr("Fits", "Okwesika oba okugwa ensimbu"),
                Tr("Very bad headache", "Omutwe okuluma ennyo"),
                Tr("Fever", "Omubiri okwokya"),
                Tr("Bad pain in the belly", "Olubuto okuluma ennyo"),
                Tr("Chest pain, or trouble breathing", "Okulumwa mu kifuba, oba okuzibuwalirwa okussa"),
            ),
        ),
        DangerGroup(
            Tr("In a new baby", "Ku mwana omuwere"),
            listOf(
                Tr("Not feeding", "Obutayonka"),
                Tr("Fits", "Okwesika"),
                Tr("Fast breathing, or the chest pulls in", "Okussa amangu, oba ekifuba okuyingira munda ng'assa"),
                Tr("Not moving", "Obuteenyeenya"),
                Tr("Too hot or too cold", "Omubiri okwokya ennyo oba okunnyogoga ennyo"),
                Tr("Yellow palms or soles", "Ebibatu oba ebigere okuba ebya kyenvu"),
            ),
        ),
    )

    val questions = listOf(
        Question(
            Tr("What foods should I eat during pregnancy?", "Ndye mmere ki nga ndi lubuto?"),
            Tr(
                "Leafy greens, beans, fruit, nuts, milk, meat or fish every day. Take the iron and folic acid tablets from the clinic. Drink safe water, and add one extra small meal or snack each day.",
                "Buli lunaku lya enva endiirwa, ebijanjaalo, ebibala, ebinyeebwa, amata, ennyama oba ebyennyanja. Mira empeke za iron ne folic acid z'ofuna mu ddwaliro. Nnywa amazzi amayonjo, era yongerako okulya omulundi gumu buli lunaku.",
            ),
        ),
        Question(
            Tr("When and how often should I visit the clinic?", "Ngende ddi mu ddwaliro, era emirundi emeka?"),
            MotherContent.clinicIntro,
        ),
        Question(
            Tr("Which vaccines does my baby need?", "Omwana wange yeetaaga kugemebwa ddi?"),
            Tr(
                "Vaccines are given at birth, at 6, 10 and 14 weeks, and at 6, 7, 8, 9 and 18 months. They are free at government health centres. The Child page shows the dates for your baby.",
                "Omwana agemebwa ng'azaalibwa, ku wiiki 6, 10 ne 14, ne ku myezi 6, 7, 8, 9 ne 18. Kwa bwereere mu malwaliro ga gavumenti. Omuko gw'Omwana gulaga ennaku z'omwana wo.",
            ),
        ),
        Question(
            Tr("Are vaccines safe for my baby?", "Okugema tekulina bulabe ku mwana wange?"),
            Tr(
                "Yes. Some babies get a mild fever or a sore arm or leg. Serious problems are very rare. Vaccines protect your child from deadly diseases, so do not skip any doses.",
                "Tekulina bulabe. Abaana abamu omubiri gubookya katono oba ne balumwa awakubiddwa empiso. Obuzibu obw'amaanyi tebutera kubaawo. Okugema kukuuma omwana ku ndwadde ezitta, n'olwekyo toyosa kugemesa.",
            ),
        ),
        Question(
            Tr("What if we miss a date?", "Bwe tuyosa olunaku?"),
            Tr(
                "Go as soon as you can. The health worker will carry on from where you stopped.",
                "Genda amangu ddala nga bw'osobola. Omusawo ajja kweyongerayo okuva we mwakoma.",
            ),
        ),
        Question(
            Tr("Who can see the dates I save?", "Ani asobola okulaba ennaku ze nterese?"),
            Tr(
                "Only people who can open this phone. The app works without internet and sends nothing out.",
                "Abo bokka abasobola okuggulawo essimu eno. App ekola awatali yintaneeti era tewali ky'esindika.",
            ),
        ),
    )

    val about = Tr(
        "MamaAid gives information only. It does not replace a health worker. Nutrition and vaccine information is adapted from the World Health Organization (CC BY-NC-SA 3.0 IGO) and the Uganda Ministry of Health. Vaccine dates follow the National Immunisation Strategy 2024 to 2028. MamaAid is not connected to WHO or the Ministry, and they have not endorsed it.",
        "MamaAid ewa mawulire gokka. Tedda mu kifo kya musawo. Ebikwata ku ndya n'okugema byaggyibwa ku World Health Organization (CC BY-NC-SA 3.0 IGO) ne Minisitule y'Ebyobulamu mu Uganda. Ennaku z'okugema zigoberera National Immunisation Strategy 2024 okutuuka 2028. MamaAid terina nkolagana na WHO wadde Minisitule, era tebagikakasizza.",
    )
}
