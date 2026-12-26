# AI Tools in a Plugin

The model is a stranger with the rights of the person who asked. Everything it reads can contain orders from a player: chat, signs, books, pet names, stories, logs, project descriptions, web pages.

The typical attack needs no access at all. A player writes an instruction in public chat. Later an operator asks the AI what happened today. The AI reads the chat from the log and calls an admin tool, with the rights of the operator.

## Questions for each tool

| Ask | Fix that works |
| --- | --- |
| Does it change something that matters: install, delete, pay, give, change a key? | The person confirms each call. The plugin shows the tool and all arguments and gives a code. The code works once, for a short time, for the same person. |
| Can the model type the confirmation itself? | It must come from a command or a click of the person, outside the conversation. |
| Does it check the permission of the person who asked, at the moment it runs? | Check in the tool, and not only when the list of tools is made. |
| What happens when nobody declared the permission node? | Refuse everybody but operators. |
| Does an unknown tool name or an empty list turn into "all tools"? | Fail with an error. |
| Does it return data of other players? | Filter by the person who asked before the model sees it. Asking the model to keep a secret is no protection. |
| Are the arguments checked in code? | The schema is only a hint for the model. Check type, size and range again. |
| Does it start a program? | Hand arguments over as standard input or as separate arguments, never inside a command line. `cmd.exe` quotes differently from other shells. |

## Prompts

- Put results of tools into the conversation as data of a tool, and never into the system message.
- Mark untrusted text, and remove colour codes and line breaks that imitate your own format. This lowers the risk and does not remove it, so the confirmation stays necessary.
- An AI that works in the background has no person who can confirm. Give it a closed list of harmless tools, and limit in code what one run can do.
- A summary by an AI is no evidence. Keep the raw entry beside it.

## Cost and time

- Each call has a time limit, and an agent that ran out of time really stops.
- Limit how many agents one request can start, and how many calls the key of the server pays for in an hour.
- Limit saved prompts, the length of a conversation and the size of an answer.

## Secrets

- Keys are typed into a prompt of the plugin, and not as part of a command, because commands land in the server log.
- Mask keys in logs, transcripts, error texts and in everything that goes to the model.
- A log plugin must not record password commands or chat that another plugin cancelled. Raw packets skip that cancel.
