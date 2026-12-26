---
name: Agent Entry File
description: Entry point for AI agents working in MCAgents-Skills/security. Summarizes the repository and links to its rules, state and history.
tags:
  - agents/entry
updated: 2026-12-26
---

# Agent Entry File

> [!info] Audience
> This file and everything under `.agents/` are written for AI agents working in this repository. Human-facing documentation lives in `README.md`.

`MCAgents-Skills/security` publishes security skills for AI agents that work on Minecraft plugins. The skills are the product. There is no build, package or version.

## Repository Map

| Path | Purpose |
|------|---------|
| `{skill-name}/SKILL.md` | One published skill per folder at the root. The folder name equals `name`. |
| `{skill-name}/references/` | Detail that `SKILL.md` tells the agent when to read. |
| `{skill-name}/evals/{case}/` | Test cases: `prompt.md`, `case.yaml`, `graders/`, `files/`. The code in `files/` has planted bugs. |
| `README.md` | Human docs: list of skills and how to use them. |

## Key Boundaries

- A skill is read in many repositories, so it names no plugin of one owner, no private finding and no unfixed hole.
- A skill explains a weakness to fix it. It never holds a working exploit.
- `SKILL.md` stays below 500 lines, its description below 1024 characters and without angle brackets.
- State a platform fact only when it was checked, and tell the reader how to check it.
- Never fix the planted bugs in `evals/*/files/`.

## Skills

- [Maintain Agent Docs](.agents/skills/maintain-agent-docs/SKILL.md): keep these docs current

## State and History

- [Project Status](.agents/state/project-status.md): current state of the repository
- [Open Work](.agents/state/open-work.md): in-progress and planned work
- [Known Issues](.agents/state/known-issues.md): known limitations
- [History Index](.agents/history/history-index.md): chronological record of changes

## Working Rules

- Before starting a task, read Project Status and Open Work.
- After changing the repository, update the affected `.agents/` files and add a history entry, as described in [Maintain Agent Docs](.agents/skills/maintain-agent-docs/SKILL.md).
