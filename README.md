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

The band of diamonds is a wrap, like the one carrying the baby in the photo. One diamond is woven for
each week of pregnancy, or for each vaccine given.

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
```

GitHub also builds every push. The test APK and all the screenshots are on the run page under
**Actions**, and the release build is tried on emulated phones running Android 7 and Android 15.

### Finding your way around

| Folder | What is in it |
| --- | --- |
| `content` | Every word in the app, in both languages |
| `domain` | Weeks, due dates and the vaccine schedule |
| `data` | Language and saved dates |
| `ui` | Theme, shared components and screens |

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
