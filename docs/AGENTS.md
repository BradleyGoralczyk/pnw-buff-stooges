# Agent and Team Collaboration Notes

This file is shared guidance for AI agents working with the Buff Stooges team. The human teammates remain responsible for decisions, code review, testing, and explaining the submitted work.

## Collaboration rules

- Work in small, reviewable increments tied to a requirement or a focused fix. Follow the implementation procedure in [`implementation-plan.md`](implementation-plan.md).
- Do not autonomously push changes to the repository origin, open/merge pull requests, publish releases, or rewrite Git history. The team owns those actions and must preserve the required author/reviewer process.
- Do not commit secrets, credentials, access tokens, or private user data. Never paste them into AI prompts.
- Read existing project guidance and inspect current changes before editing. Keep edits focused; do not overwrite a teammate's work.
- Keep tests scoped to real behavior in the requirement being implemented. Do not create placeholder or speculative tests for a feature another teammate is implementing in parallel, and do not edit their tests just to anticipate their changes. When a necessary integration change touches a shared test, preserve the real behavior each requirement's test covers and use the actual domain models.
- Explain what changed and why, and identify any behavior or design decisions the human team must understand. Do not claim generated code is correct without review and verification.
- For each implemented requirement with user-visible behavior, create or update a concise manual acceptance checklist in `docs/testing-strategy.md`. Make the steps concrete and reviewable: cover the primary user flow, important validation or boundary behavior, and saved/reloaded state when relevant. Keep checklist items unchecked until a human performs them; automated tests do not substitute for UI acceptance.
- Document significant AI prompts and project-direction communications (including planning, requirements, technology decisions, and implementation requests), output summaries, and corrections in `docs/ai-prompt-log.md` as the work happens, per the course handout. If asked, backfill significant communications from before the log existed.
- Keep requirements, implementation, tests, and documentation aligned. If an approved requirement/design change is made, update the relevant docs and the final report trail.

## Self-documenting project context

Treat the Markdown documents in `docs/` as the shared, evolving project summary prompt. Read relevant docs before starting a task and update them when project decisions or status materially change.

- [`implementation-plan.md`](implementation-plan.md): version roadmap and Phase 3.2 engineering, GitHub, AI, and submission procedure.
- [`requirements.md`](requirements.md): SRS summary, FR/NFR baseline, user stories, priorities, and known ambiguities.
- [`SRS-reference.md`](SRS-reference.md): unabridged Markdown transcription of the SRS product perspective, product functions, constraints, assumptions, apportionment, functional and non-functional requirements, and user stories. For these sections, reading the PDF is unnecessary; consult this Markdown edition instead. The PDF remains the source for diagrams and sections not transcribed here.
- [`testing-strategy.md`](testing-strategy.md): isolated testing layers and a test plan for each functional requirement.
- [`future-work.md`](future-work.md): approved changes and follow-up work that needs a separate implementation slice.
- [`ai-prompt-log.md`](ai-prompt-log.md) (required by the assignment): significant AI prompts and how their output was reviewed or changed.
- Future design, testing, and report documents should be linked here as they are added, with a sentence describing their role. The README should remain the quick-start and FR/version traceability entry point.

## Working conventions

### Persisted profile schema changes

- Treat profile JSON as a public, versioned storage contract. Never assume that adding a field is backward-compatible just because the current reader supplies a default. Older application binaries may reject unknown fields, and a newer binary may interpret old files differently.
- Any change to persisted fields, types, defaults, meaning, or required invariants must include an explicit compatibility decision before implementation. Increment `Profile.CURRENT_STORAGE_VERSION` for a schema change unless the team documents why the on-disk contract is unchanged; do not use a version bump as a substitute for testing compatibility.
- Define the supported directions: whether the current app reads prior files, whether older app versions may read files written by the current app, and what happens on downgrade. If older binaries cannot read new files, document that limitation and preserve a recoverable backup/export path before writing the new format. Never silently overwrite or discard an unsupported profile.
- Check the stored version before binding JSON to the current `Profile` class, so unsupported versions can be reported/skipped without Jackson failing first on unknown fields. Keep migration explicit, ordered, and safe to rerun or atomic.
- Persistence tests for every schema change must use representative JSON fixtures from the previous released version and verify the chosen upgrade/downgrade behavior, preservation of user data, and that unsupported files remain unchanged. Include round-trip coverage for the new version and an unknown future version.
- Review the matching version policy and test cases in `docs/testing-strategy.md`, and update `requirements.md` or the implementation record when the compatibility contract changes.

- Project stack decision: Java implementation, JavaFX GUI, and Maven proposed for build/dependency management. Keep UI and business logic separable and maintain a clean-clone run path in the README.
- Prefer the documented requirement ID and version in branch names, commits, tests, and notes when useful.
- Create a dedicated feature branch for each functional requirement or focused feature before editing; include the requirement ID in the branch name when practical (for example, `feature/FR8-food-logging`). Keep concurrent requirement work in separate branches/worktrees so agents do not overwrite one another's in-progress changes. Request human review through the team's normal process; never commit directly to `main` unless the team explicitly directs you to.
- Keep the README's Requirement Coverage table expanded to one row for every FR1-FR16, including requirements that are still planned. Update the relevant row when a requirement changes; do not collapse unimplemented requirements into grouped ranges or replace the whole table in a feature PR.
- Before creating a feature branch from `master`, update the local base from the repository origin. First inspect `git status` and preserve any existing changes; do not switch branches with another contributor's uncommitted work in the same worktree. Then run `git fetch origin`, `git switch master`, and `git pull --ff-only origin master`. Verify `git rev-parse master` and `git rev-parse origin/master` report the same commit before creating the feature branch with `git switch -c feature/FR<ID>-short-name`. This ensures the new branch starts from the latest fetched `origin/master` and prevents accidental divergence caused by branching from a stale local `master`. If `master` is checked out in another worktree, coordinate its update there or create the new worktree directly from the verified `origin/master` commit; never base new work on an unverified local `master`.
- Before handing work back, summarize edited files, decisions/assumptions, and the checks performed. If the course requires a human decision (for example, interpreting an ambiguous requirement), make the ambiguity visible instead of hiding it in code.
