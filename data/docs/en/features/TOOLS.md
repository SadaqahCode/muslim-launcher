# Tools

Muslim Launcher provides tools for practical needs, worship, and access to Islamic references. This document lists available features, incomplete features, and development ideas and considerations that are open to community discussion.

This list is not a release schedule. Ideas may be proposed, discussed, integrated into other features, deferred, or declined based on their usefulness, scope, source reliability, privacy, and the project's ability to maintain them.

## Status

| Status        | Description                                                                          |
| ------------- | ------------------------------------------------------------------------------------ |
| ✅ Done       | Implemented.                                                                         |
| 🚧 Incomplete | Included in the registry, but implementation is incomplete or remains a placeholder. |
| 📋 Planned    | Identified as a development candidate, but not necessarily under active development. |
| 💡 Idea       | A proposal that has not entered development.                                         |
| 🔍 Review     | Requires further consideration before an implementation decision is made.            |
| 🔗 Integrate  | Intended to become part of another feature rather than a standalone tool.            |
| ⏸️ Deferred   | Not a current priority; may be reconsidered.                                         |

## Tools in the registry

| Tool               | Group     | Status        | Data            | Notes / development direction                                                                                                                 |
| ------------------ | --------- | ------------- | --------------- | --------------------------------------------------------------------------------------------------------------------------------------------- |
| Qibla              | Worship   | ✅ Done       | Local           | Determines the Qibla direction. Sensor accuracy and location permissions should be considered.                                                |
| Tasbih             | Worship   | ✅ Done       | Local           | A counting utility for recitations, without assessing the quality of worship.                                                                 |
| Islamic Countdown  | Seasonal  | ✅ Done       | API             | Information and countdowns for Islamic events; consider data sources and possible differences in Hijri dates.                                 |
| Dua Collection     | Worship   | ✅ Done       | API             | A collection of supplications for different needs and situations.                                                                             |
| Salawat            | Worship   | ✅ Done       | API             | A collection of Salawat recitations and their sources.                                                                                        |
| Adhkar             | Worship   | ✅ Done       | API             | A collection of remembrances organized by context, with references.                                                                           |
| Asmaul Husna       | Knowledge | 🚧 Incomplete | TBD             | Placeholder implementation. Direction: the names of Allah, their meanings, and reliable references.                                           |
| Islamic Calculator | Finance   | 🚧 Incomplete | TBD             | Placeholder implementation. Direction: a unified tool for calculating various Islamic obligations. Modules and methods are not yet finalized. |
| Prayer Focus       | Worship   | 📋 Planned    | Local / Android | Included in the registry as a proposed focus mode that changes the launcher interface and reduces interruptions through DND.                  |

The Done status indicates that a tool has been implemented according to current development information. It does not mean that all testing or offline support is complete. An API-backed implementation does not necessarily provide offline caching.

## Tool candidates and ideas

The following tools are not currently enabled in the registry. Their statuses and the reasoning behind them may change through community discussion.

| Tool                | Group                   | Status       | Considerations / provisional decisions                                                                                                                           |
| ------------------- | ----------------------- | ------------ | ---------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Masjid Finder       | Journey                 | 📋 Planned   | Candidate for the next MVP. Helps users find mosques, particularly in unfamiliar places. Location data sources, coverage, and privacy require consideration.     |
| Travel Prayer Guide | Journey                 | 📋 Planned   | Candidate for the next MVP. A practical reference for prayer while traveling, with sources and explanations of relevant differences of opinion.                  |
| Worship Guide       | Worship (proposed)      | 💡 Idea      | A single tool with three categories: Wudu, Salah, and Janazah. The project already has the data; development is intended to follow completion of the main tools. |
| Islamic Knowledge   | Knowledge               | 🔍 Review    | The scope would be too broad if developed into a general content portal. Practical references with specific purposes may still be proposed.                      |
| Hijri               | Seasonal                | 🔍 Review    | The Hijri date is already displayed on the home screen. An interactive calendar or date converter could provide additional value.                                |
| Prayer Times        | Worship                 | 🔗 Integrate | Avoid duplicating the prayer times already available on the home screen. A detailed view could be accessed from the existing feature.                            |
| Remind Me           | Worship (current group) | 🔍 Review    | Local reminders may be useful, but it is unclear whether they need to be classified as an Islamic tool or belong in the Worship group.                           |
| Fasting             | Tracking                | 🔍 Review    | Private fasting records may serve practical needs. Avoid scores, streaks, and performance pressure.                                                              |
| Qadha Tracker       | Tracking                | 🔍 Review    | Private records of obligations based on user input, without automatically determining religious obligations.                                                     |
| Quran Tracker       | Tracking                | 🔍 Review    | Bookmarks or the last reading position are more relevant than reading performance statistics.                                                                    |
| Ramadan Planner     | Seasonal                | ⏸️ Deferred  | Ramadan planning may be useful, but its scope and additional benefits need clarification.                                                                        |
| Hadith Reference    | Knowledge               | ⏸️ Deferred  | Requires a dataset, attribution, reliable narration metadata, and a dependable search mechanism.                                                                 |
| Jumuah              | Worship                 | 🔍 Review    | Consider contextual Friday information rather than a permanent standalone tool.                                                                                  |
| Faraid Calculator   | Finance                 | ⏸️ Deferred  | Inheritance calculations are complex and require thorough validation. May be considered as a module within Islamic Calculator.                                   |
| Wasiat Notes        | Finance                 | ⏸️ Deferred  | Involves sensitive personal data and legal implications. Notes stored in the application do not automatically constitute a legally valid will.                   |
| Manzil              | Worship                 | 🔍 Review    | Consider integrating it as a recitation collection within an existing reader, with clear references.                                                             |
| Halal Food Finder   | Journey                 | ⏸️ Deferred  | Not a current priority. Requires reliable halal status information, geographical coverage, and data updates.                                                     |

## Related launcher features

Not every Muslim Launcher feature needs to be a standalone tool.

| Feature         | Status / decision     | Notes                                                                                                                                   |
| --------------- | --------------------- | --------------------------------------------------------------------------------------------------------------------------------------- |
| Intention Pause | Core feature          | A confirmation dialog shown before opening apps categorized outside Deen, based on core category data. Not a standalone entry in Tools. |
| Prayer Focus    | Planned launcher mode | Accessible through Tools, but affects the overall launcher experience.                                                                  |

## Ideas and open decisions

### Prayer Focus

- Idea: a focus mode that changes the launcher interface and reduces notification interruptions through Android Do Not Disturb (DND).
- Considerations: manual or prayer-time-based activation, duration, access to essential apps, exiting the mode, and restoring launcher and DND states.
- DND depends on Android permissions and policies; it does not guarantee that every notification will be blocked.
- UX details, automation, and implementation remain open to discussion.

### Worship Guide

The guide data is already available. The current proposal is to provide one tool with three main categories rather than three separate tools:

| Category | Content                                                               |
| -------- | --------------------------------------------------------------------- |
| Wudu     | Guide to ablution.                                                    |
| Salah    | Guide to prayer.                                                      |
| Janazah  | Guidance related to the deceased, according to the available dataset. |

The data strategy has not been decided: bundled local data, an API with persistent caching, or a combination of both. Consider offline availability from installation, application size, content updates, sources, and licensing.

### Islamic Calculator

Zakat and fidyah are proposed initial modules, not the final scope. Faraid may be considered later. Methods, assumptions, sources, and differences of opinion in Islamic jurisprudence need to be clarified and validated before modules are released. The tool assists with calculations; it does not replace qualified religious guidance.

### API-backed content

Dua Collection, Salawat, and Adhkar retain their individual entry points. A shared reader UI, content model, search functionality, and cache may be considered without merging the three collections. Offline availability and content update strategies remain open areas for improvement.

## Community proposals

Contributors are welcome to propose new tools, improvements to existing tools, or changes to the decisions in this document through [GitHub Issues](https://github.com/SadaqahCode/muslim-launcher/issues). Documentation changes may also be proposed through pull requests.

To help facilitate discussion, proposals may include:

- The name and description of the proposed tool or feature change.
- The user need it addresses and why it is relevant to Muslim Launcher.
- Potential integration with existing features.
- Data sources or references, permission requirements, network dependencies, and offline considerations, where relevant.
- Risks, limitations, or alternatives worth considering.

Proposals do not need to include an implementation or complete technical answers. Early-stage ideas are welcome for discussion. A Planned or Idea status is not a release commitment, and a Deferred status is not a permanent rejection.

## Scope

Tools follow the core values of Muslim Launcher: practical benefit, privacy, accessibility, accuracy in religious content, and respect for users' attention. Keeping private records is not the same as evaluating worship; the launcher is not designed to measure a user's faith or piety. Not every need must become a built-in feature if it can be served well by a separate application.
