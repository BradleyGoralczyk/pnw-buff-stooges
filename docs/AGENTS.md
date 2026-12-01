# Agent and Team Collaboration Notes

This file is shared guidance for AI agents working with the Buff Stooges team. The human teammates remain responsible for decisions, code review, testing, and explaining the submitted work.

## Collaboration rules

- Work in small, reviewable increments tied to a requirement or a focused fix. Follow the implementation procedure in [`implementation-plan.md`](implementation-plan.md).
- Do not autonomously push changes to the repository origin, open/merge pull requests, publish releases, or rewrite Git history. The team owns those actions and must preserve the required author/reviewer process.
- Do not commit secrets, credentials, access tokens, or private user data. Never paste them into AI prompts.
- Read existing project guidance and inspect current changes before editing. Keep edits focused; do not overwrite a teammate's work.
- Explain what changed and why, and identify any behavior or design decisions the human team must understand. Do not claim generated code is correct without review and verification.
- Document significant AI prompts and project-direction communications (including planning, requirements, technology decisions, and implementation requests), output summaries, and corrections in `docs/ai-prompt-log.md` as the work happens, per the course handout. If asked, backfill significant communications from before the log existed.
- Keep requirements, implementation, tests, and documentation aligned. If an approved requirement/design change is made, update the relevant docs and the final report trail.

## Self-documenting project context

Treat the Markdown documents in `docs/` as the shared, evolving project summary prompt. Read relevant docs before starting a task and update them when project decisions or status materially change.

- [`implementation-plan.md`](implementation-plan.md): version roadmap and Phase 3.2 engineering, GitHub, AI, and submission procedure.
- [`requirements.md`](requirements.md): SRS summary, FR/NFR baseline, user stories, priorities, and known ambiguities.
- [`testing-strategy.md`](testing-strategy.md): isolated testing layers and a test plan for each functional requirement.
- [`ai-prompt-log.md`](ai-prompt-log.md) (required by the assignment): significant AI prompts and how their output was reviewed or changed.
- Future design, testing, and report documents should be linked here as they are added, with a sentence describing their role. The README should remain the quick-start and FR/version traceability entry point.

## Working conventions

- Project stack decision: Java implementation, JavaFX GUI, and Maven proposed for build/dependency management. Keep UI and business logic separable and maintain a clean-clone run path in the README.
- Prefer the documented requirement ID and version in branch names, commits, tests, and notes when useful.
- Create a dedicated feature branch for each functional requirement or focused feature before editing; include the requirement ID in the branch name when practical (for example, `feature/FR8-food-logging`). Keep concurrent requirement work in separate branches/worktrees so agents do not overwrite one another's in-progress changes. Request human review through the team's normal process; never commit directly to `main` unless the team explicitly directs you to.
- Before handing work back, summarize edited files, decisions/assumptions, and the checks performed. If the course requires a human decision (for example, interpreting an ambiguous requirement), make the ambiguity visible instead of hiding it in code.
