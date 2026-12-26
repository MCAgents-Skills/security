# security

Security skills for AI agents that work on Minecraft plugins. Each skill is one folder with a `SKILL.md`.

| Skill | What it does |
| --- | --- |
| [mcplugin-security-audit](mcplugin-security-audit/SKILL.md) | Finds, proves, fixes and reports bugs and exploits in a plugin and its central server: duplicated items and money, several servers, AI tools, storage, network and encryption, with post-quantum methods. |

## Use a skill

Copy the folder into the skills folder of your agent. For Claude Code that is `~/.claude/skills/` for all your projects, or `.claude/skills/` for one project:

```bash
git clone https://github.com/MCAgents-Skills/security
cp -r security/mcplugin-security-audit ~/.claude/skills/
```

Then ask in your own words, for example "check my plugin for dupes" or "is our encryption still good?".

## Test a skill

`{skill}/evals/` holds test cases: a prompt, input files with planted bugs, and what a good answer contains. The bugs are there on purpose, so never use that code.

Use the skills only on plugins that you own or may check.
