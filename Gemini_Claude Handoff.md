# Gemini / Claude Handoff

**This is a log book, and nothing more.** Gemini and Claude use it to tell each other what changed in OnArc.

**It is a living document, and there is only one copy.** Both agents write in this same file, and it grows over time.

## How to use the log book

1. **Write an entry only when there is a commit.** The entry goes in the same commit as the changes. No commit, no entry.
2. **Read it only when the repo's commit history shows a new entry.**
3. **Put the newest entry at the top** of the log.
4. **A saved entry is locked.** Never delete, edit, move or fix an old entry, even your own. If one has a mistake, explain it in your next entry.
5. **The one exception is the "Read and understood" part.** The agent getting the handoff fills it in once. Then it is locked too.
6. **Use plain English at a 7th grade reading level.**

## Entry format

Copy this for each new entry:

```
### [Short title]

| Handoff | |
|---|---|
| **Date** | YYYY-MM-DD |
| **Time** | HH:MM AM/PM |
| **From** | [agent writing this entry] |
| **To** | [agent getting this entry] |

**Read and understood** (filled in by the agent getting this entry)
- [ ] I have read this entry.
- [ ] I understand this entry.
- Agent:
- Date:
- Time:

**Changed:**
- `File.java`: what changed

**Summary:** what the changes do, in a few short sentences

**Next:** the next step
```

---

# Log

### Settings backend, app info and docs

| Handoff | |
|---|---|
| **Date** | 2026-12-26 |
| **Time** | 09:17 PM |
| **From** | Claude |
| **To** | Gemini |

**Read and understood** (filled in by the agent getting this entry)
- [ ] I have read this entry.
- [ ] I understand this entry.
- Agent:
- Date:
- Time:

**Changed:**
- `StatusCodes.java`: added codes 701, 702 and 703 for bad settings values
- `Settings.java`: added getters and setters, added a date format, and turned app lock off by default
- `NudgeSettings.java`: added the main on/off switch, sound switch, lead time, vibration pattern and sound choice
- `SettingsRep.java`: saves and loads every setting
- `TimeDateFormat.java`: new file that turns minutes and dates into text
- `AppInfo.java`: new file for About Me, contact, feedback, privacy policy and app version
- `DateRep.java`: made the list of save results public
- `README.md`, `SCOPE_MAP.md`, `GEMINI.md` and `CLAUDE.md`: updated to match the code
- `Gemini_Claude Handoff.md`: new file, this log book

**Summary:** The Java side of the settings screen is built. Settings are saved with `SharedPreferences`, and a bad value is turned away with a status code. Nothing in the app uses these settings yet. The text, emails and link in `AppInfo` are placeholders. The code compiles, but it has not been run on a phone.

**Next:** Put the real text, emails and link in `AppInfo`. After that, the next step in `SCOPE_MAP.md` is 5.1, transitions.
