# TrashFall 1.2.4

- High Scores now keeps only five individual-level boards and Infinite. Each level starts its own score, including Continue; Retry discards failed-attempt points. Valid old level/Infinite records remain readable; retired campaign rows are ignored and never written.
- Infinite Mutation samples every catalog item equally, including the original item, once per falling item. Standard Mutation rules remain unchanged.
- Infinite accelerates with total correct sorts: 3.5 seconds initially, Level 5's 2.7 seconds at 40, then capped at 2.25 seconds from 55. This cap is 20% faster in velocity than Level 5. Bonuses do not advance speed.
- Removed the all-bin gold Shuffle expiry frame. Selected-lane cues, challenge countdowns, animations and real Double Points visuals remain.

Environmental corruption remains removed. Artwork, sound, lessons, challenge timing, cleanup quotas and profile isolation are preserved. Copy/extract the whole TrashFall folder including app/runtime/licenses; run TrashFall.exe. Developer launcher: run-packaged-dev.ps1. Check build-info.txt and final-balance-release-verification.txt for exact build and checks. Nothing pushed, merged, tagged or published; the user playtests and handles VS Code push/PR and GitHub release.
