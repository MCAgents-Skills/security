---
name: Plugin Security Audit Skill
description: First skill of the repository, for security audits of Minecraft plugins, with two test cases.
tags:
  - agents/history
date: 2026-12-26
---

# Plugin Security Audit Skill

- Added `mcplugin-security-audit`: the work order from map to report, and references for duplication, servers and worlds, encryption, AI tools, storage and network.
- Added two test cases, one for duplicated items and money and one for encryption.
- After the test runs, added two bugs that the runs found and the skill did not name: paying yourself, and a menu that is opened twice and never saved. Two graders check them. The runs were not repeated after this.
- Added the agent docs of the repository.

## Verification

- Both cases ran with and without the skill, see [[project-status]].
- The skill passes the validator of skill-creator.
