# Scores and background cleanup

## What is ranked

High Scores on the main menu shows five level boards, one full-campaign board, and a separate Infinite board. Each keeps five entries, highest score first. Equal scores use earlier UTC timestamps first; identical timestamps keep insertion order. Dates are displayed in the computer's local timezone.

A level entry is recorded only at a legitimate clear. It is the successful attempt's final total minus the score at the start of that level, including Double Points. Failed attempts do not qualify. Replays can add new entries. A campaign entry requires all five clears in one continuous run started at Level 1. Retries are allowed and retain eligibility, with the existing score rollback. Selecting a later level cannot qualify. Returning to menu or selection abandons the session. No unfinished run is saved.

The engine records scores once, together with the completion event, before animation or cards. Opening scores, Skip, View Cleanup, and repeated rendering cannot award records. The console command `scores` prints the same session boards and never waits for animation.

## Local files

Normal: `%LOCALAPPDATA%\Binfinite\TrashFall\high-scores.properties`.
Developer: `%LOCALAPPDATA%\Binfinite\TrashFall\dev-high-scores.properties`.

Without LOCALAPPDATA, both live under `user.home/.local/share/Binfinite/TrashFall`. They sit beside the corresponding progress files. Source and packaged runs share these normal locations. Progress formats are unchanged. An injected `trashfall.progressFile` redirects the containing directory for isolated launches; developer filenames stay separate. Tests inject temporary locations and clocks.

Version 1 stores `version`, `count`, and indexed `N.board`, `N.score`, `N.time` fields. Board IDs are `level-1` through `level-5` `campaign`, and `infinite`. Scores are nonnegative integers; timestamps run from the Unix epoch through year 9999. At most 35 entries and five per board are accepted. Missing files start empty. Malformed, oversized, incomplete, unsupported or incorrectly ordered files produce empty session boards and a concise warning. No reset controls are provided.

Writes use a temporary sibling and atomic replacement, falling back to ordinary replacement if atomic moves are unsupported. Save failures retain session data; the existing warning channel displays at most one storage warning per session. Files are loaded once, saved on standard clears or positive Infinite finalization, never per frame. Use one running session at a time; concurrent sessions do not merge their in-memory data.

## Four cleanup steps

`CleanupProgress.stage` is `floor(correctProgress * 4 / target)`. For target 15, stages advance at 4, 8, 12, and 15 correct sorts. Each stage removes four of sixteen deterministic pixel litter shapes. Mistakes cannot reverse it. Starting or retrying resets scenery to dirty. The view animates toward the derived stage in 0.24 seconds per quarter. Pausing or losing focus freezes this clock. Resizing redraws the same positions and current stage rather than choosing new litter.

`SceneScenery` draws base scenery and removable litter. The gameplay canvas adds lanes; bins, item tiles and HUD remain above it. The same scenery component supplies Before/After and celebration frames. All scenery is original code-based placeholder artwork.

## First clear and review

The engine captures first-clear status from the profile before saving. Existing completed profiles and replays skip the automatic presentation. Completion and scores are already saved when the 4.8-second presentation starts, so closing or skipping cannot lose a legitimate clear.

The presentation briefly holds the final board, dissolves it in square blocks, reveals the framed dirty scene, wipes to clean, then gently steps upward with square sparkles. Skip stays visible and opens the learning cards. The sequence never replaces their explicit Continue. Focus loss freezes presentation time; focus return resumes safely without applying elapsed inactive time. Background gameplay remains stopped in LEVEL_COMPLETE.

View Cleanup on the learning interface opens Before/After controls with a short pixel wipe. Back returns to those same cards. Neither review nor preview writes records.

## Developer preview

Run `powershell -ExecutionPolicy Bypass -File .\scripts\run-dev.ps1`, or the packaged `dist\TrashFall\run-packaged-dev.ps1`. On level selection choose a number beside **Preview cleanup (no records)**. This opens only that setting's sequence; Skip or completion returns to selection. The preview label identifies it clearly, awards no scores/unlocks, and touches no normal progress. Developer gameplay still records its own legitimate clears and scores.

Infinite Mode is now unlockable; see [Infinite rules](infinite-mode.md). Standard difficulty, controls, power-up rules, item categories and final-art status are unchanged. Hardware and physical-input checks are listed in [verification](verification.md).


## Infinite recording and best labels

Positive Infinite runs enter their own top-five board once at Game Over or an explicit in-game Return to Menu / Level Select action. Play Again is a fresh run. Closing the OS window does not finalize or resume a run. There is no zero-score entry. Console `menu` and `quit` are explicit exits. Version 1 score files remain compatible; the accepted board list now includes `infinite`, raising the bounded total to 35 without changing existing entries or progress files.

Selection and gameplay read each board's best from the loaded immutable session list; they do not perform per-frame file access. Standard best means a successful level-attempt score, never a carried campaign total. Empty boards show an em dash. The list updates immediately after legitimate recording, including on Infinite Game Over.
