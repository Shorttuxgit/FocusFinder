FocusFinder Visual Refresh v4

Extract into the Android project root, replacing matching files.

Changes:
- Moves the Progress page directly to its subject selector; removes the redundant date banner.
- Moves the timetable/person selector chevron to the right edge of the control, with a reserved text area.
- Makes the chevron use the current theme's text colour in light and dark mode.
- Uses a consistent subdued colour for unselected Progress subjects and the accent colour for the selected subject.
- Remembers the selected Progress subject by subject name across app restarts and progress refreshes.

Build:
  .\gradlew.bat :app:compileDebugKotlin --rerun-tasks --console=plain
  .\gradlew.bat assembleDebug
