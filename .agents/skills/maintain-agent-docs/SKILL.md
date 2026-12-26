---
name: maintain-agent-docs
description: How the agent docs of MCAgents-Skills/security are organized and kept current. Use at the start and end of every task that changes this repository.
metadata:
  tags: agents/skill area/agent-docs
  updated: "2026-12-26"
---

# Maintain Agent Docs

Outcome: `AGENTS.md`, `.agents/**` and `README.md` stay accurate after every change to this repository.

1. Read `AGENTS.md` and the files in `.agents/state/`.
2. When a published skill is added, renamed or removed, change the table in `README.md` and the capabilities in `project-status.md` in the same commit.
3. Write a history entry `.agents/history/{YYYY}/{MM}/{YYYY-MM-DD}-{slug}.md`, add it on top of `history-index.md`, and update "Last Change" in `project-status.md`.
4. Put limitations into `known-issues.md` and unfinished work into `open-work.md`. Remove what is done.
5. Every agent file starts with frontmatter: `name`, `description`, one type tag, `updated`. File names are unique, except `SKILL.md`. Inside `.agents/` link with `[[file-name]]`, in `AGENTS.md` with relative links.
