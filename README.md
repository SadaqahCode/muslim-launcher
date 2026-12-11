# Muslim Launcher

**by [Sadaqah Code](https://github.com/SadaqahCode)**

> **Most launchers are built to keep you engaged.**
>
> **Muslim Launcher is built to keep you aware.**

![Muslim Launcher Screenshots](./data/images/screenshots.jpg)

Muslim Launcher is an Android launcher designed around prayer, intention, and _muhasabah_ (self-reflection).

It approaches the smartphone not merely as a device for accessing apps, but as an _amanah_ — a responsibility that deserves conscious use.

No ads. No analytics. No tracking.

[![Version](https://img.shields.io/github/v/release/SadaqahCode/muslim-launcher?label=version)](https://github.com/SadaqahCode/muslim-launcher/releases/latest)
[![License](https://img.shields.io/badge/license-GPL--3.0-green.svg)](LICENSE)
[![Platform](https://img.shields.io/badge/platform-Android%207.0%2B-brightgreen.svg)]()
[![Target SDK](https://img.shields.io/badge/targetSdk-37-orange.svg)]()

---

## Philosophy

Smartphones have become part of everyday life. We use them for communication, work, learning, entertainment, and countless other activities.

But convenience does not always mean benefit.

Muslim Launcher explores a different approach to smartphone interaction: one that encourages users to be more conscious of what they access, why they access it, and how they spend their attention.

The goal is not to eliminate technology, but to put it in its proper place.

## Features

### Home

- Prayer times and Hijri date as central elements.
- Prayer-focused home screen.
- Pinned applications and customizable dock.
- Custom wallpaper.

### App Organization

Applications are categorized according to their purpose and potential impact:

| Category            | Meaning                                                               |
| ------------------- | --------------------------------------------------------------------- |
| `Deen`              | Applications supporting religious practice and learning.              |
| `Dunya — necessary` | Applications needed for everyday responsibilities.                    |
| `Dunya — optional`  | Applications used for optional activities and entertainment.          |
| `Fitnah risk`       | Applications that may expose users to harmful or distracting content. |

These categories are intended as a framework for personal awareness and reflection, not as automatic judgments about users.

### App Drawer

- Application search.
- Category-based browsing.
- Personal and Work tabs.

### Widgets

- Add and remove widgets.
- Resize widgets.
- Reorder widgets.

## What Muslim Launcher Is Not

- **Not an Islamic-themed launcher.** Its foundation is a philosophy of intentional technology use, not visual decoration.
- **Not a screen-time tracker.** It focuses on awareness and intention rather than usage statistics.
- **Not a productivity tool.** Productivity is not its primary objective.
- **Not a parental control app.** It is designed around personal responsibility.

## Privacy

Muslim Launcher is designed to operate without unnecessary data collection.

- No advertisements.
- No analytics.
- No tracking.
- Offline-first functionality.

Your smartphone usage should not become another source of data extraction.

## Documentation

- [Roadmap](./ROADMAP.md)
- [Developer Contract](./data/docs/en/DEVELOPER_CONTRACT.md)
- [Contributor Guidelines](./data/docs/en/CONTRIBUTOR_GUIDELINES.md)
- [Changelog](./changelog/)

The Developer Contract defines the project's philosophy, values, and non-negotiable principles. The Contributor Guidelines explain the practical requirements and procedures for contributing.

Changelog uses a PT (Patch) system. Each PT represents a numbered group of development changes, recorded in a separate Markdown file under `changelog/`. The application version follows the `major.year.PT` format (e.g. PT14 = 0.26.14).

## Contributing

Contributions are welcome, provided they align with Muslim Launcher's philosophy, principles, and technical direction.

Before contributing, please read the [Developer Contract](./data/docs/en/DEVELOPER_CONTRACT.md) and [Contributor Guidelines](./data/docs/en/CONTRIBUTOR_GUIDELINES.md).

For contribution procedures and submission requirements, see [CONTRIBUTING.md](./CONTRIBUTING.md).

## License

Muslim Launcher is licensed under the **GNU General Public License v3.0**.

See [LICENSE](./LICENSE) for details.

## Contact

- **GitHub:** [SadaqahCode](https://github.com/SadaqahCode)
- **Issues:** Use [GitHub Issues](../../issues) to report bugs or propose improvements.

---

## Data Sources & Acknowledgements

Muslim Launcher draws upon prayer time services, Hijri calendar data,
and calculation methods developed by Islamic institutions and
independent developers around the world.

We sincerely thank these institutions and developers for their
contributions to making Islamic information accessible to Muslims.

### Data Providers

|                                          Logo                                           | Provider                                                              | Origin        | Prayer Times | Hijri Calendar | Permission                                                                                                |
| :-------------------------------------------------------------------------------------: | :-------------------------------------------------------------------- | :------------ | :----------: | :------------: | :-------------------------------------------------------------------------------------------------------- |
|        <img src="./data/images/providers/diyanet.png" width="48" alt="Diyanet">         | [Diyanet İşleri Başkanlığı](https://awqatsalah.diyanet.gov.tr/)       | Türkiye       |      ✅      |       —        | 🟢 Granted                                                                                                |
|         <img src="./data/images/providers/sihat.png" width="48" alt="Kemenag">          | [SIHAT — Ministry of Religious Affairs](https://sihat.kemenag.go.id/) | Indonesia     |   Planned    |    Planned     | 🟡 Pending verification                                                                                   |
| <img src="./data/images/providers/khgt-muhammadiyah.png" width="48" alt="Muhammadiyah"> | [KHGT Muhammadiyah](https://khgt.muhammadiyah.or.id/)                 | Indonesia     |      ✅      |       ✅       | 🟡 Awaiting response                                                                                      |
|     <img src="./data/images/providers/ummulqura.png" width="48" alt="Umm Al-Qura">      | [Umm Al-Qura](https://www.ummulqura.org.sa/)                          | Saudi Arabia  |      ✅      |       ✅       | 🟡 Awaiting response                                                                                      |
|        <img src="./data/images/providers/aladhan.png" width="48" alt="AlAdhan">         | [AlAdhan](https://aladhan.com/)                                       | International |      ✅      |       ✅       | 🟢 [No permission required](https://community.islamic.network/d/140-removing-repositories-from-github/14) |
|        <img src="./data/images/providers/myquran.png" width="48" alt="MyQuran">         | [MyQuran](https://api.myquran.com/)                                   | Indonesia     |      ✅      |       —        | 🟡 Awaiting response                                                                                      |
|          <img src="./data/images/providers/jakim.png" width="48" alt="JAKIM">           | [JAKIM](https://www.e-solat.gov.my/)                                  | Malaysia      |      ✅      |       —        | 🟡 Awaiting response                                                                                      |
|           <img src="./data/images/providers/muis.png" width="48" alt="MUIS">            | [MUIS](https://www.muis.gov.sg/)                                      | Singapore     |      ✅      |       —        | 🟡 Awaiting response                                                                                      |

### Permission Status

- 🟢 **Granted** — Explicit permission to use the API or data has been granted by the provider.
- 🟢 **No permission required** — The provider explicitly allows API usage without individual authorization, subject to applicable terms and usage limits.
- 🟡 **Awaiting response** — A formal permission request has been submitted and is awaiting a response.
- 🟡 **Pending verification** — Access requirements or usage terms are still being verified.
- ⚪ **Not requested** — No formal permission request has been submitted.
- 🔴 **Denied** — The provider has declined the permission request.

Permission statuses apply specifically to API and data usage, not to trademark or logo usage. All providers remain subject to their respective terms, usage policies, and rate limits.

---

### Acknowledgements

We sincerely thank all Islamic institutions, organizations, researchers,
and independent developers whose dedication has made prayer times,
Hijri calendars, and Islamic calculation methods accessible to Muslims
around the world.

Their contributions to Islamic knowledge, astronomical research,
data accessibility, and technological development play an important
role in making projects like Muslim Launcher possible.

We deeply appreciate their efforts in preserving, advancing, and
sharing Islamic knowledge for the benefit of the global Muslim community.

May Allah reward their efforts, bless their work, and make their
contributions a source of lasting benefit for the Ummah.

---

### Independence

Muslim Launcher is an independent open-source project.

The inclusion of a data provider does not imply an official partnership,
affiliation, sponsorship, or endorsement.

All institutional names, logos, and trademarks belong to their
respective owners.

---

## Contributors

<!-- ALL-CONTRIBUTORS-LIST:START - Do not remove or modify this section -->
<!-- prettier-ignore-start -->
<!-- markdownlint-disable -->
<table>
  <tbody>
    <tr>
      <td align="center" valign="top" width="14.28%"><a href="https://github.com/cas8398"><img src="https://github.com/cas8398.png?size=80" width="80px" height="80px" alt="Cahyanudien Aziz Saputra"/><br /><sub><b>Cahyanudien Aziz Saputra</b></sub></a><br /><a href="https://github.com/SadaqahCode/muslim-launcher/commits?author=cas8398" title="Code">💻</a> <a href="#maintenance-cas8398" title="Maintenance">🚧</a></td>
      <td align="center" valign="top" width="14.28%"><a href="https://github.com/sadaqahcode-dev"><img src="https://github.com/sadaqahcode-dev.png?size=80" width="80px" height="80px" alt="Sadaqah Code Dev"/><br /><sub><b>Sadaqah Code Dev</b></sub></a><br /><a href="#maintenance-sadaqahcode-dev" title="Maintenance">🚧</a></td>
    </tr>
  </tbody>
</table>

<!-- markdownlint-restore -->
<!-- prettier-ignore-end -->

<!-- ALL-CONTRIBUTORS-LIST:END -->

## About Sadaqah Code

**Sadaqah Code** is an Islamic open-source initiative building free, ad-free digital tools for Muslims.

Founded and maintained by [FlagoDNA](https://flagodna.com).

---

> **The phone is an _amanah_.**
>
> Muslim Launcher is built with that responsibility in mind.

**Bismillah.**
