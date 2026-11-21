# Story, Scrap Showman and audio — implementation status

Branch: feature/story-and-audio; baseline c093c2c (1.1.0), clean at start. Protected asset and real-save hashes captured before edits; real-save hashes stay in ignored target output. Approved pack exports only were imported; all 29 frame/36 WAV hashes verified and actual frames inspected. Browser preview interaction was blocked because the browser tool could not safely identify the active Chrome URL; preview HTML and actual frames were inspected directly instead.

Stage 1 complete: immutable exact story catalog, deterministic weighted frame lookup, separate discovery/pending-ending progress, v3 validated storage with v1/v2 migration, focus-clock typewriter/defeat session and graphics-free director policy. Targeted Story/Progress/Tutorial tests: 14 passed. This is a working source milestone, not the finished revision/package.

Remaining: connect flow/Recap/input, cameos/corruption, bounded audio/preferences/Settings, relevant QA, final documentation and 1.2.0 package/ZIP.

Stage 2 integrated: pre-start story gates, retry/Continue order, pending ending after cleanup, Recap, fresh story key barriers, authored full-cell cameos and shared ground patches. StoryGuiTest passed, including a first L5 clear, one-shot defeat, tutorial preservation, held-Space simulation, partial replay and min/normal/wide captures. Actual frames were inspected; free-space cameo placement fixes narrow-window bin overlap without changing geometry. Audio/preferences groundwork compiles and 25 targeted Audio/Story/reset tests passed, including all 36 decoded PCM cues and intentional no-mixer fallback. Audio UI and older GUI regressions still need final checks; package is not current yet.
