# MamaAid

MamaAid is a lightweight Android app that gives mothers and caregivers in Uganda clear maternal and
child health information. It works without internet, in English and Luganda, on phones from
Android 7 up.

| Home | Vaccines | Danger signs | Luganda, dark mode |
| --- | --- | --- | --- |
| ![Home screen showing 24 weeks pregnant](docs/screenshots/home.png) | ![Vaccine checklist with dates](docs/screenshots/child.png) | ![Danger signs with a call button](docs/screenshots/danger.png) | ![Mother's health in Luganda in dark mode](docs/screenshots/mother-luganda-dark.png) |

## What it does

- **Follows the pregnancy.** Add a due date or the first day of the last period and the app shows the
  week, what to know now, and the 8 clinic visits with their dates.
- **Keeps the vaccine list.** Add a birth date and it works out the day for each visit on Uganda's
  schedule, with all 24 doses to tick off.
- **Shows the danger signs** for mother and newborn, with a button that opens the dialler at the
  ambulance number.
- **Answers common questions** about food, clinic visits and vaccines.

## The look

<img src="docs/screenshots/motion.gif" width="300" alt="A due date is saved and beads slide onto a string around the photo. A clinic visit is ticked, then the red band opens into the danger signs.">

The design comes from the photo, and the beads that the mothers and babies in it are wearing. The home
page puts a string of beads around them: one bead for each week of pregnancy, or for each vaccine given.
Lists are beads on a string too, and buttons have coloured bands like the long bead in the middle of
the baby's necklace.

Movement shows what changed, and nothing else moves. Beads slide onto the string until they meet, a tick
rolls in from the edge, pages pass side by side, and the red band opens into the danger signs. Another tap
can interrupt any of it. If animations are switched off in the phone's settings, everything appears at once.

### Photo

Mothers and babies in Karamoja, Uganda. Photo: Tine Frank, USAID, 2017. It is in the public domain as a
work of the United States government, and comes from
[Wikimedia Commons](https://commons.wikimedia.org/wiki/File:Empowering_women_to_build_resilience_in_Karamoja,_Uganda_(24768122127).jpg).
The app shows two round crops of it. USAID, the photographer and the people in the photo have no part in
MamaAid and do not endorse it. The app gives the same credit under **Help**, **Photo credits**.

## Privacy

The app has no internet permission, accounts, adverts or analytics. Dates and ticks are saved only on
the phone and are left out of cloud backups.

## Where the health information comes from

| Topic | Source |
| --- | --- |
| Vaccine schedule | Uganda Ministry of Health, [National Immunisation Strategy 2024-2028](https://library.health.go.ug/sites/default/files/resources/NATIONAL%20IMMUNISATION%20STRATEGY%20(NIS)%202024-2028.pdf), figure 1 |
| 8 clinic visits, danger signs in pregnancy | [UNICEF Uganda](https://www.unicef.org/uganda/maternal-and-newborn-care) and the WHO antenatal care recommendations (2016) |
| Danger signs after birth and in newborns | WHO, [Essential Newborn Care](https://cdn.who.int/media/docs/default-source/mca-documents/nbh/enc-course/parent-guide/parent-guide-editable-african-13-2019.pdf) |
| Nutrition | Adapted from WHO (CC BY-NC-SA 3.0 IGO) and the Uganda Ministry of Health |

Schedules change. Check them against the Ministry of Health before each release.

The Luganda still needs a fluent speaker to review it. See the
[review sheet](docs/luganda-review.md).

## Building

Open the project in Android Studio, or run:

```
./gradlew assembleDebug        # test build, installs beside the Play Store version
./gradlew testDebugUnitTest    # tests, and a picture of every screen in app/build/screens
                               # and every frame of the animations in app/build/film
```

GitHub also builds every push. The test APK and all the screenshots are on the run page under
**Actions**, with short films of the animations, and the release build is tried on emulated phones
running Android 7 and Android 15.

### Finding your way around

| Folder | What is in it |
| --- | --- |
| `content` | Every word in the app, in both languages |
| `domain` | Weeks, due dates and the vaccine schedule |
| `data` | Language and saved dates |
| `ui/beads` | The beads, the necklace on the home page, and the bead that is ticked |
| `ui/components`, `ui/screens`, `ui/theme` | Everything else on the screen |

To add a language, add it to `Language` and `Tr` in `data/Language.kt`. The compiler then points to
every line that still needs translating.

## Disclaimer

MamaAid is provided for informational and educational purposes only and does not provide medical
diagnoses, treatment, or prescriptions.

This application is not affiliated with, endorsed by, or sponsored by the World Health Organization
(WHO) or the Uganda Ministry of Health.

## License

This project is licensed under the Apache 2.0 License. The fonts and icons have their own licences in
the `licenses` folder.
