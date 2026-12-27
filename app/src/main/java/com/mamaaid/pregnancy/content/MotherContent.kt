/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy.content

import com.mamaaid.pregnancy.data.Tr
import com.mamaaid.pregnancy.domain.Trimester

enum class TipKind { FOOD, WATER, REST, MEDICINE, BODY, PLAN, CLINIC, BABY }

data class Tip(val kind: TipKind, val text: Tr)

object MotherContent {
    val everyDay = Tr(
        "Eat leafy greens, fruit, beans and nuts, with milk, meat or fish. Drink safe water.",
        "Lya enva endiirwa, ebibala, ebijanjaalo n'ebinyeebwa, n'amata, ennyama oba ebyennyanja. Nnywa amazzi amayonjo.",
    )

    val clinicIntro = Tr(
        "Go as soon as you miss a period. Plan for 8 visits before the birth. The health worker checks you and your baby, and gives iron and folic acid tablets, medicine to prevent malaria, and the tetanus vaccine.",
        "Genda amangu ddala nga waakosa okugenda mu nsonga. Teekateeka okugenda emirundi 8 nga tonnazaala. Omusawo akebera ggwe n'omwana, era akuwa empeke za iron ne folic acid, eddagala eritangira omusujja gw'ensiri, n'okugema tetenasi.",
    )

    val tips: Map<Trimester, List<Tip>> = mapOf(
        Trimester.FIRST to listOf(
            Tip(
                TipKind.BODY,
                Tr(
                    "Morning sickness is common in early pregnancy.",
                    "Okusinduukirirwa emmeeme n'okusesema bitera okubaawo mu myezi egisooka.",
                ),
            ),
            Tip(
                TipKind.FOOD,
                Tr(
                    "Eat small, plain snacks like porridge or toast. Ginger, lemon or orange can ease nausea.",
                    "Lya emmere entonotono ng'obuugi oba omugaati. Entangawuuzi, enniimu oba omucungwa biyinza okukendeeza okusinduukirirwa emmeeme.",
                ),
            ),
            Tip(TipKind.FOOD, Tr("Do not skip meals.", "Toyosa kulya.")),
            Tip(
                TipKind.FOOD,
                Tr(
                    "Eat foods rich in folate: spinach, pumpkin leaves, beans and peas.",
                    "Lya emmere erimu folate: dodo, essunsa, ebijanjaalo ne kawo.",
                ),
            ),
            Tip(
                TipKind.MEDICINE,
                Tr(
                    "Take the iron and folic acid tablets the clinic gives you.",
                    "Mira empeke za iron ne folic acid eddwaliro ze likuwa.",
                ),
            ),
            Tip(TipKind.WATER, Tr("Drink plenty of water.", "Nnywa amazzi mangi.")),
        ),
        Trimester.SECOND to listOf(
            Tip(
                TipKind.FOOD,
                Tr(
                    "Your body needs more food now. Add one extra snack each day.",
                    "Omubiri gwo gwetaaga emmere esingawo kati. Yongerako okulya omulundi gumu buli lunaku.",
                ),
            ),
            Tip(
                TipKind.FOOD,
                Tr(
                    "For protein, eat beans, eggs, fish such as tilapia, lean meat or groundnuts.",
                    "Okufuna ebizimba omubiri, lya ebijanjaalo, amagi, ebyennyanja, ennyama oba ebinyeebwa.",
                ),
            ),
            Tip(
                TipKind.FOOD,
                Tr(
                    "For iron, eat meat, beans and dark leafy greens together with mango, pawpaw or tomato. They help your body take in the iron.",
                    "Okwongera omusaayi, lya ennyama, ebijanjaalo n'enva endiirwa wamu n'omuyembe, eppaapaali oba ennyaanya.",
                ),
            ),
            Tip(
                TipKind.FOOD,
                Tr(
                    "Keep eating maize, millet, rice, cassava and bananas for energy.",
                    "Weeyongere okulya ebiwa amaanyi: kasooli, obulo, omuceere, muwogo n'amatooke.",
                ),
            ),
            Tip(
                TipKind.WATER,
                Tr(
                    "Drink safe water and wash your hands often to prevent illness.",
                    "Nnywa amazzi amayonjo era onaabe engalo emirundi mingi okwewala endwadde.",
                ),
            ),
            Tip(
                TipKind.REST,
                Tr(
                    "Sleep under a mosquito net every night.",
                    "Sula mu katimba k'ensiri buli kiro.",
                ),
            ),
        ),
        Trimester.THIRD to listOf(
            Tip(
                TipKind.PLAN,
                Tr(
                    "Plan now: where you will give birth, how you will get there, and who will go with you.",
                    "Teekateeka kati: gy'onoozaalira, entambula, n'anaakuwerekerako.",
                ),
            ),
            Tip(
                TipKind.FOOD,
                Tr(
                    "Keep having the extra meal or snack each day.",
                    "Weeyongere okulya omulundi ogw'okwongerako buli lunaku.",
                ),
            ),
            Tip(
                TipKind.FOOD,
                Tr(
                    "Your baby's bones need calcium. Eat milk, eggs, beans, or small fish such as mukene with the bones.",
                    "Amagumba g'omwana geetaaga calcium. Lya amata, amagi, ebijanjaalo oba mukene n'amagumba ge.",
                ),
            ),
            Tip(
                TipKind.BODY,
                Tr(
                    "Spicy or fatty food can cause heartburn. Eat slowly.",
                    "Emmere erimu kaamulali oba amasavu amangi eyinza okukwokya mu kifuba. Lya mpola.",
                ),
            ),
            Tip(
                TipKind.FOOD,
                Tr(
                    "Whole grains, fruit and vegetables help prevent constipation.",
                    "Emmere y'empeke, ebibala n'enva endiirwa biyamba olubuto obuteesiba.",
                ),
            ),
            Tip(
                TipKind.REST,
                Tr(
                    "Rest often. Prop yourself up with pillows if lying down is uncomfortable.",
                    "Wummula emirundi mingi. Kozesa emitto okwewanirira bw'oba togalamira bulungi.",
                ),
            ),
        ),
    )

    val afterBirth: List<Tip> = listOf(
        Tip(
            TipKind.BABY,
            Tr(
                "Give your baby only breast milk for the first 6 months.",
                "Yonsa omwana mabeere gokka okumala emyezi 6 egisooka.",
            ),
        ),
        Tip(
            TipKind.CLINIC,
            Tr(
                "Get a check-up for you and your baby within 24 hours, on day 3, between days 7 and 14, and at 6 weeks.",
                "Mugende mukeberebwe ggwe n'omwana mu ssaawa 24 ezisooka, ku lunaku olw'okusatu, wakati w'ennaku 7 ne 14, ne ku wiiki 6.",
            ),
        ),
        Tip(
            TipKind.FOOD,
            Tr(
                "While breastfeeding, eat about two extra meals or snacks each day.",
                "Ng'oyonsa, yongerako okulya emirundi nga ebiri buli lunaku.",
            ),
        ),
        Tip(
            TipKind.MEDICINE,
            Tr(
                "Keep taking iron tablets for as long as the health worker says, usually up to 3 months.",
                "Weeyongere okumira empeke za iron okumala ekiseera omusawo ky'akugamba, ekitera okuba emyezi 3.",
            ),
        ),
        Tip(
            TipKind.FOOD,
            Tr(
                "Eat foods with vitamin A: pawpaw, mango, orange sweet potato and dark leafy greens.",
                "Lya emmere erimu vitamin A: eppaapaali, omuyembe, lumonde owa kyenvu n'enva endiirwa.",
            ),
        ),
        Tip(
            TipKind.WATER,
            Tr(
                "Drink plenty of water, soup and milk to help you make milk.",
                "Nnywa nnyo amazzi, ssupu n'amata kikuyambe okufuna amabeere.",
            ),
        ),
        Tip(
            TipKind.REST,
            Tr(
                "Rest and eat well to get your strength back.",
                "Wummula era olye bulungi oddemu amaanyi.",
            ),
        ),
    )
}
