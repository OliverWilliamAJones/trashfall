# Scores and background cleanup

## What is ranked

High Scores shows five individual-level boards and Infinite. Each keeps five entries, highest score first; earlier UTC timestamps win ties, with stable insertion order for identical timestamps. Dates use the computer's local timezone.

Each level starts score zero, including Continue. A legitimate clear records that attempt's score including Double Points. Failed attempts do not qualify. Retry clears the failed attempt score, HP/progress/combo/effects as before, while retaining saved bests and unlocks. Replays can add entries. No combined campaign tally, eligibility flag or carried score remains. Infinite records positive runs once on Game Over or explicit in-game exit.

The engine records scores once, together with the completion event, before animation or cards. Opening scores, Skip, View Cleanup, and repeated rendering cannot award records. The console command `scores` prints the same session boards and never waits for animation.

## Local files

Normal: `%LOCALAPPDATA%\Binfinite\TrashFall\high-scores.properties`.
Developer: `%LOCALAPPDATA%\Binfinite\TrashFall\dev-high-scores.properties`.

Without LOCALAPPDATA, both live under `user.home/.local/share/Binfinite/TrashFall`. They sit beside the corresponding progress files. Source and packaged runs share these normal locations. Progress formats are unchanged. An injected `trashfall.progressFile` redirects the containing directory for isolated launches; developer filenames stay separate. Tests inject temporary locations and clocks.

Version 1 stores `version`, `count`, and indexed `N.board`, `N.score`, `N.time`. Current boards are `level-1` through `level-5` and `infinite`: at most 30 saved rows. For compatibility the reader accepts up to 35 legacy rows, validates then ignores retired `campaign` rows, preserving all valid level/Infinite records. Future writes omit retired rows without changing the format version. Missing files start empty; malformed/oversized/incomplete/unsupported/incorrectly ordered data triggers the existing nonfatal warning. Home Settings can clear only high scores without touching progress, story or sound preferences.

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

Positive Infinite runs enter their own top-five board once at Game Over or an explicit in-game Return to Menu / Level Select action. Play Again is a fresh run. Closing the OS window does not finalize or resume a run. There is no zero-score entry. Console `menu` and `quit` are explicit exits. Version 1 remains compatible; current writes contain only the six retained boards.

Selection and gameplay read each board's best from the loaded immutable session list; they do not perform per-frame file access. Standard best means a successful level-attempt score, without any cumulative campaign tally. Empty boards show an em dash. The list updates immediately after legitimate recording, including on Infinite Game Over.
