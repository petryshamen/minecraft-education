# Bounded preparation gate — not connected to gameplay

## Release decision

**Incomplete imported chunks remain rejected by Core 0.20.3.**
The lab does not install or enable a new preparation handler.
No CARVERS completion is approved on the user's Earth save or production server.

## Why loading-only proof cannot be reused

The exact native GENERATION_PYRAMID FULL accumulated requirements are:

| Chebyshev chunk radius | Required status |
| --- | --- |
| 0 | SPAWN |
| 1 | INITIALIZE_LIGHT |
| 2 | CARVERS |
| 3 | BIOMES |
| 4–11 | STRUCTURE_STARTS |

Thus one isolated target may require a 23×23 footprint.
FEATURES has a block-state write radius of 1; its direct requirements include CARVERS
within radius 1 and STRUCTURE_STARTS within radius 8.
Already-existing imported CARVERS records satisfy early dependencies; this does **not**
prevent FEATURES from adding or changing blocks.

At the literal seam, this native footprint can extend outside canonical X.
Current Earth Protection must continue to reject unauthorized work there.
Do not treat an empty padding chunk, an absent chunk, a wrapped alias and imported
terrain as interchangeable. A future constrained scheduler needs a separately tested
dependency policy at the seam. This lab's preflight rejects outside-Earth dependencies.

## Candidate future integration, gated on actual Earth comparisons

1. Keep a separately approved preparation policy OFF by default.
2. Approaching players submit canonical opposite-side footprints to one shared queue.
3. Deduplicate canonical coordinates across players and retain reference counts.
4. Read persisted status and validate the full native dependency closure before tickets.
5. FULL records use the existing loading-only path.
6. Incomplete records need an approved, reproducible block-preservation policy and exact
   runtime/worldgen compatibility evidence. Missing/corrupt/outside records always reject.
7. Begin with one active completion job per server and at most four pending target jobs.
   Bound each job to one validated target closure, 64 MiB of compressed input, a separately
   measured resident-memory allowance, and a deadline. These are conservative pilot
   limits, not benchmark claims for the production Earth.
8. Cancellation stops new stages/jobs and removes unstarted work. Native in-flight
   generation is not presumed transactional or immediately cancellable; keep its lease
   until it settles, then clean tickets deterministically.
9. Revalidate persisted FULL status and all loading-only dependencies before alias delivery.
10. Preserve the current preview snapshot while a replacement is prepared; no new alias
    is visible until completion and packet validation finish.
11. Persist no alias coordinates, never generate a missing neighbour, and never weaken
    Earth Protection to satisfy a preparation request.

Do not perform terrain-changing work followed by a speculative rollback on a live world.
A disposable-clone success must precede any writable pilot. A direct live block snapshot
is not a general rollback mechanism for structures, entities, tickets or mod callbacks.

## Required evidence before enabling

- Real ocean, land, biome/vegetation-boundary and mixed-status Earth clone comparisons.
- Every affected neighbour compared, including structures and block entities.
- Separate accounting for DFU/codec normalization and actual placement.
- FULL post-processing, pending fluids/leaf/shape updates and later simulation assessed.
- Separate entity/POI storage and the pinned complete mod stack assessed.
- Existing-only guards exercised with absent/corrupt dependencies.
- Restart/reload and actual seam dependency coverage tested.
- Measured native timings, memory, I/O and ticket cleanup on Earth data.
- Explicit approval of any policy that suppresses decoration or changes generation semantics.

## Immediate next task

Repair the confined Windows Forge runtime's JAR path-resolution access without
granting it access to original saves, then rerun the retained four-target clone.
If ordinary completion changes blocks, compare the explicit no-decoration cohort.
Only a verified result may justify a subsequent narrow Seam View integration task.
