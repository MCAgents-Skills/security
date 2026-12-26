---
name: mcplugin-security-audit
description: Find, prove, fix and report bugs and exploits in a Minecraft server plugin (Spigot, Paper, Folia) and in a central server behind it. Covers item, money and EXP duplication, races between servers and saves, missing permission checks, unsafe stored items, plugin AI tools and prompt injection, database and HTTP security, and old or quantum-breakable encryption. Use this skill whenever somebody asks to audit, harden or security check a plugin, asks about dupes, exploits, cheating or stolen items, wants a plugin ready for production, asks if its encryption is still good or post-quantum, or asks for a review of code that saves inventories, balances, passwords or API keys, even if they never say the word security.
---

# Minecraft Plugin Security Audit

The most expensive plugin bugs are rarely classic web holes. They are items or money that exist twice because a save failed, came late, or was written by a server that no longer owned the player. So follow every valuable thing from the player to the storage and back first, and look at the rest after that.

Work in this order: map, find, prove, plan, fix, check, report. Look only at code the user owns or may audit. Explain a weakness well enough to fix it, and do not write a tool that uses it.

## Who is trusted

| Who | Trust |
| --- | --- |
| Player | None. A changed client sends any packet, at any speed, from any place, and players work together with several accounts. |
| Chat, signs, books, names, item text | None, also when they come back later from a log or a database. |
| AI model | None. It follows text that a player wrote. |
| Another game server of the network | Honest, but it can be frozen, late, crashed or started from a copied folder. |
| Internet client of the central server | None. |
| Server owner, other plugins on the server | Trusted. |

A finding needs a path that starts at something untrusted. A server owner who breaks their own server is not a finding.

## 1. Map

Before looking for bugs, write down for yourself:

- **Valuables:** items, balances, EXP, levels, points, memberships, keys, passwords, private text.
- **Copies:** every place where one valuable can exist at the same time: live inventory, open menu, memory cache, queue, database row, player file of the server, file on disk, another server.
- **Owners:** what decides which copy is the true one, and in which step ownership moves.
- **Doors:** commands, tab completion, menus, listeners, packets, AI tools, HTTP routes, public API for other plugins.
- **Known issues** of the repository. A documented limitation can still be an exploit. Check whether a player can cause it on purpose.

## 2. Find

Read the reference file for each part the code has. Each one is a list of questions to ask the code, with the fix that works.

| The code has | Read |
| --- | --- |
| Inventories, menus, chests, backpacks, money, EXP, rewards | [duplication.md](references/duplication.md) |
| Worlds, joins, deaths, teleports, more than one server, Folia | [servers-and-worlds.md](references/servers-and-worlds.md) |
| Passwords, keys, signatures, tokens, TLS, any encryption question | [encryption.md](references/encryption.md) |
| Tools for an AI agent, prompts, logs that an AI reads | [ai-tools.md](references/ai-tools.md) |
| Database access, HTTP server or client, downloads, build and release | [storage-and-network.md](references/storage-and-network.md) |

Also read the plain logic. Wrong bounds, a swallowed error, an off by one in a page number or a wrong thread do as much harm as an attack.

## 3. Prove

For each candidate, trace the real code from the untrusted input to the harm, through callers, listeners, the storage and the other side of the network. Most first ideas die here, because a guard sits one call higher.

- **CONFIRMED:** every step is in code you opened.
- **PLAUSIBLE:** one step rests on something you did not see, such as how the game server fires an event. Name that step.
- Dead: a guard stops it. Drop it, or list it under "checked and fine" when somebody else would suspect it too.

Check facts about the platform instead of remembering them. Open the API jar for the exact server version, or run a few lines. An audit that says "this Java has no post-quantum TLS" from memory sends people to fix nothing.

Rate by what a normal player can get:

| Level | Meaning |
| --- | --- |
| CRITICAL | A player can repeat it for free items or money, read secrets of everybody, or destroy a world or the data. |
| HIGH | The same harm with a special condition, or a player can stop the server, take over a feature, or lose others their data. |
| MEDIUM | Limited gain, needs luck or an admin mistake, or weakens a defence. |
| LOW | Small harm, but a real defect. |

## 4. Plan

Group the fixes by root cause. Ten duplication bugs usually have two or three causes, such as "a failed save is forgotten" and "nobody checks who may write". Fix those once, in shared code.

Order: what others build on first (shared library, server routes), then the plugins that call it. State what breaks for the owner: old data that cannot be read, new config keys, changed permissions, versions that must be updated together.

Ask for the owner's approval before changing code, unless it was already given.

## 5. Fix

- Fix the root cause in the smallest complete way. Look at every caller of what you change.
- Never forget items or money before the storage confirmed them. On a failure keep them, tell the player, and try again.
- When it is unclear whether something is allowed, refuse. When it is unclear whether something was saved, keep it.
- Put the decision into a plain class that a test can call without a server, and leave one small test for each fix. A test that fails without the fix proves the finding too.
- A limit left in place on purpose goes into the known issues of the repository, with the reason and what a player could do with it.

## 6. Check

- Build, and run the tests.
- Run the storage code against each real database the plugin supports. SQLite accepts things that MySQL and PostgreSQL refuse, and locks behave differently in each.
- Check new API calls against the server version the owner runs, not only against the newest API.
- Read your own diff as an attacker. A fix for a duplication often becomes a loss, and the other way round. Ask what happens at a crash after each line.
- Say plainly what was not run. A live test with two accounts is worth more than another review.

## 7. Report

The reader owns a server and may not read Java. Use this shape and simple words:

```
# Security report: {plugin}

{How many problems, by level. Whether they are fixed. The one thing to do first.}

## Problems
| Level | How a player could exploit it | How it is fixed |

## Encryption
| Used for | Method | Safe against quantum computers |

## What you must do
{Numbered steps only the owner can do: delete old data, new keys, updates.}

## Still open
{What is left, and what a player could do with it.}

## Not tested
```

For the developer, give each finding its own block:

```
### [LEVEL] {title that says the harm}
- Where: {file:line}
- Status: CONFIRMED or PLAUSIBLE, with the uncertain step
- How it happens: {numbered steps of the player}
- Harm: {what the player gets, or others lose}
- Fix: {smallest correct change, with file and function}
```

End with a short "Checked and fine" list, so the next audit does not repeat that work. Do not publish details of a hole that is not fixed yet.
