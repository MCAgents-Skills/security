---
name: Known Issues
description: Known limitations of the skills in this repository.
tags:
  - agents/state
updated: 2026-12-26
---

# Known Issues

## Description not optimized ^description-not-optimized

- **Where:** `mcplugin-security-audit/SKILL.md`, `description`
- **Symptom:** How often agents choose the skill on their own was not measured.

## Encryption case does not separate ^encryption-case-too-easy

- **Where:** `mcplugin-security-audit/evals/encryption-check/`
- **Symptom:** An agent without the skill passes every grader too, so the case only guards against a skill that makes answers worse.
