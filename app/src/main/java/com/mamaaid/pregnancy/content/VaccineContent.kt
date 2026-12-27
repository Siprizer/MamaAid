/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy.content

import com.mamaaid.pregnancy.data.Tr
import com.mamaaid.pregnancy.domain.Dose
import com.mamaaid.pregnancy.domain.VaccineKind
import com.mamaaid.pregnancy.domain.VaccineVisit

data class VaccineInfo(
    val name: Tr,
    /** What health workers write on the card, so the mother can match it. */
    val code: String,
    val protects: Tr,
    val expect: Tr,
)

object VaccineContent {
    val visits: Map<VaccineVisit, Tr> = mapOf(
        VaccineVisit.BIRTH to Tr("At birth", "Ng'azaalibwa"),
        VaccineVisit.WEEK_6 to Tr("6 weeks", "Wiiki 6"),
        VaccineVisit.WEEK_10 to Tr("10 weeks", "Wiiki 10"),
        VaccineVisit.WEEK_14 to Tr("14 weeks", "Wiiki 14"),
        VaccineVisit.MONTH_6 to Tr("6 months", "Emyezi 6"),
        VaccineVisit.MONTH_7 to Tr("7 months", "Emyezi 7"),
        VaccineVisit.MONTH_8 to Tr("8 months", "Emyezi 8"),
        VaccineVisit.MONTH_9 to Tr("9 months", "Emyezi 9"),
        VaccineVisit.MONTH_18 to Tr("18 months", "Emyezi 18"),
    )

    val kinds: Map<VaccineKind, VaccineInfo> = mapOf(
        VaccineKind.BCG to VaccineInfo(
            name = Tr("Tuberculosis vaccine", "Eddagala ly'akafuba"),
            code = "BCG",
            protects = Tr("Severe tuberculosis (TB)", "Akafuba (TB) ak'amaanyi"),
            expect = Tr(
                "A small injection in the right upper arm. It may leave a small scar.",
                "Empiso entono ku mukono ogwa ddyo waggulu. Eyinza okuleka enkovu entono.",
            ),
        ),
        VaccineKind.POLIO_DROPS to VaccineInfo(
            name = Tr("Polio drops", "Amatondo ga poliyo"),
            code = "OPV",
            protects = Tr("Polio, which can paralyse a child", "Poliyo, asobola okulemaza omwana"),
            expect = Tr("Two drops in the mouth.", "Amatondo abiri mu kamwa."),
        ),
        VaccineKind.HEP_B to VaccineInfo(
            name = Tr("Hepatitis B vaccine", "Eddagala lya hepatitis B"),
            code = "HepB",
            protects = Tr(
                "Hepatitis B, a liver disease a baby can catch at birth",
                "Hepatitis B, endwadde y'ekibumba omwana gy'asobola okufuna ng'azaalibwa",
            ),
            expect = Tr("An injection in the left thigh.", "Empiso mu kisambi ekya kkono."),
        ),
        VaccineKind.POLIO_INJECTION to VaccineInfo(
            name = Tr("Polio injection", "Empiso ya poliyo"),
            code = "IPV",
            protects = Tr("Polio, together with the drops", "Poliyo, ng'eyambako amatondo"),
            expect = Tr(
                "An injection in the right thigh. It may be a little sore.",
                "Empiso mu kisambi ekya ddyo. Wayinza okulumamu katono.",
            ),
        ),
        VaccineKind.FIVE_IN_ONE to VaccineInfo(
            name = Tr("Five-in-one vaccine", "Eddagala lya 5 mu 1"),
            code = "DPT-HepB-Hib",
            protects = Tr(
                "Diphtheria, tetanus, whooping cough, hepatitis B and Hib",
                "Diphtheria, tetenasi, okukolola okw'amaanyi (pertussis), hepatitis B ne Hib",
            ),
            expect = Tr(
                "An injection in the left thigh. Mild fever or soreness can follow.",
                "Empiso mu kisambi ekya kkono. Omubiri guyinza okwokya katono oba okulumamu awakubiddwa.",
            ),
        ),
        VaccineKind.PNEUMONIA to VaccineInfo(
            name = Tr("Pneumonia vaccine", "Eddagala lya lubyamira"),
            code = "PCV",
            protects = Tr(
                "Pneumonia, meningitis and ear infections",
                "Lubyamira, meningitis n'obulwadde bw'amatu",
            ),
            expect = Tr(
                "An injection in the right thigh. Mild fever or swelling can follow.",
                "Empiso mu kisambi ekya ddyo. Omubiri guyinza okwokya katono oba okuzimbamu.",
            ),
        ),
        VaccineKind.ROTAVIRUS to VaccineInfo(
            name = Tr("Diarrhoea drops", "Amatondo g'ekiddukano"),
            code = "Rota",
            protects = Tr("Severe diarrhoea from rotavirus", "Ekiddukano eky'amaanyi ekiva ku rotavirus"),
            expect = Tr(
                "Drops given slowly in the mouth. Loose stools can follow for a short time.",
                "Amatondo agateekebwa mpola mu kamwa. Omwana ayinza okuddukana katono.",
            ),
        ),
        VaccineKind.MALARIA to VaccineInfo(
            name = Tr("Malaria vaccine", "Eddagala ly'omusujja gw'ensiri"),
            code = "R21",
            protects = Tr("Severe malaria", "Omusujja gw'ensiri ogw'amaanyi"),
            expect = Tr(
                "An injection in the right upper arm. Fever can follow.",
                "Empiso ku mukono ogwa ddyo waggulu. Omubiri guyinza okwokya.",
            ),
        ),
        VaccineKind.MEASLES_RUBELLA to VaccineInfo(
            name = Tr("Measles and rubella vaccine", "Eddagala ly'olukusense ne rubella"),
            code = "MR",
            protects = Tr("Measles and rubella", "Olukusense ne rubella"),
            expect = Tr(
                "An injection in the left upper arm. Mild fever or a rash can follow.",
                "Empiso ku mukono ogwa kkono waggulu. Omubiri guyinza okwokya katono oba okubutuka.",
            ),
        ),
        VaccineKind.YELLOW_FEVER to VaccineInfo(
            name = Tr("Yellow fever vaccine", "Eddagala ly'omusujja gw'enkaka"),
            code = "YF",
            protects = Tr("Yellow fever", "Omusujja gw'enkaka"),
            expect = Tr(
                "An injection in the right upper arm. Mild fever can follow.",
                "Empiso ku mukono ogwa ddyo waggulu. Omubiri guyinza okwokya katono.",
            ),
        ),
    )

    /** Extra advice that belongs to one dose, not to the vaccine as a whole. */
    private val notes: Map<String, Tr> = mapOf(
        "bcg_birth" to Tr(
            "Best given as soon as possible after birth.",
            "Kirungi okumugema amangu ddala nga yaakazaalibwa.",
        ),
        "opv0_birth" to Tr(
            "Given in the first 14 days. It is safe with a mild illness.",
            "Aweebwa mu nnaku 14 ezisooka. Tewali bulabe omwana ne bw'aba mulwaddemuko katono.",
        ),
        "hepb0_birth" to Tr(
            "Works best within 24 hours of birth.",
            "Likola bulungi nnyo mu ssaawa 24 ezisooka.",
        ),
        "malaria1_6mo" to Tr(
            "A child needs all 4 doses. It started in districts with the most malaria, so ask your health centre. Keep using a mosquito net.",
            "Omwana yeetaaga empiso zonna 4. Lyatandikira mu disitulikiti ezisinga omusujja, n'olwekyo buuza eddwaliro lyo. Weeyongere okumusuza mu katimba k'ensiri.",
        ),
        "malaria2_7mo" to Tr("Keep using a mosquito net.", "Weeyongere okumusuza mu katimba k'ensiri."),
        "malaria3_8mo" to Tr("Keep using a mosquito net.", "Weeyongere okumusuza mu katimba k'ensiri."),
        "malaria4_18mo" to Tr("The last of 4 doses.", "Empiso esembayo ku 4."),
        "mr1_9mo" to Tr(
            "Your child needs a second dose at 18 months.",
            "Omwana yeetaaga empiso eyokubiri ku myezi 18.",
        ),
        "mr2_18mo" to Tr("This dose completes the protection.", "Empiso eno emaliriza okumukuuma."),
        "yf_9mo" to Tr(
            "One dose protects for life.",
            "Empiso emu emukuuma obulamu bwe bwonna.",
        ),
    )

    val girlsAtTen = Tr(
        "When she is 10, a girl also gets the HPV vaccine, which protects against cervical cancer.",
        "Omwana omuwala bw'aweza emyaka 10, agemebwa ne HPV okumukuuma ku kookolo wa nnabaana.",
    )

    fun info(dose: Dose): VaccineInfo = kinds.getValue(dose.kind)
    fun note(dose: Dose): Tr? = notes[dose.id]

    /** The label on the vaccine card, such as "OPV 1". */
    fun cardLabel(dose: Dose): String =
        listOfNotNull(info(dose).code, dose.number?.toString()).joinToString(" ")
}
