# Story, Scrap Showman and audio — implementation status

Branch: feature/story-and-audio; baseline c093c2c (1.1.0), clean at start. Protected asset and real-save hashes captured before edits; real-save hashes stay in ignored target output. Approved pack exports only were imported; all 29 frame/36 WAV hashes verified and actual frames inspected. Browser preview interaction was blocked because the browser tool could not safely identify the active Chrome URL; preview HTML and actual frames were inspected directly instead.

Stage 1 complete: immutable exact story catalog, deterministic weighted frame lookup, separate discovery/pending-ending progress, v3 validated storage with v1/v2 migration, focus-clock typewriter/defeat session and graphics-free director policy. Targeted Story/Progress/Tutorial tests: 14 passed. This is a working source milestone, not the finished revision/package.

Remaining: connect flow/Recap/input, cameos/corruption, bounded audio/preferences/Settings, relevant QA, final documentation and 1.2.0 package/ZIP.
