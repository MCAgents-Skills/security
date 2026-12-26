# Items, Money and Rewards

A duplication needs two copies of one valuable and a moment when both count. For each valuable, ask how many copies exist after every line, also when that line fails.

## Saving and loading

| Ask the code | What goes wrong | Fix that works |
| --- | --- | --- |
| What happens when a save fails? | The error is only logged. The storage still holds the old items, and the player already gave them away. | Keep the unsaved contents in memory and in a file, and try again until they are stored. Refuse to load the old row meanwhile. |
| Can a player make the save fail? | Yes, with size. A few shulker boxes of full books pass a column, packet or body limit. | Compress. Set one limit below every limit of the storage. Give items over it back **before** the save. |
| Can a load start before the last save ended? | A quick rejoin reads old items while the quit save still waits in a queue. | One queue for each account that lives longer than the session. The load waits in it. |
| Are two related inventories saved apart? | A crash between them doubles or loses the items that moved. | Save chest and player in one transaction, or in one step at close. |
| Does an autosave copy something that another path also saves? | The late autosave writes the older state. | Exactly one path writes each row. |
| Does the server's own player file also keep the items? | A start without the plugin gives a second copy. | Keep them in one place, and let nobody join while the plugin is not ready. |

## Menus

- Every way to move an item: normal click, shift click, number key, off hand key, double click, drag, drop, creative click, and hoppers. Cancel by default and allow what is needed.
- Shift click with a full inventory fires the event although nothing moves. Rewards and payments must look at what really moved.
- A container inside itself: a backpack in a backpack, in a shulker box, in a bundle.
- The item on the cursor and in the crafting grid at quit, at death, and when the menu is closed by the plugin.
- A menu recognised by its title. Players can name a chest like that. Use your own `InventoryHolder`.
- The open command sent twice, or a chest opened while the menu still loads. The server closes the first menu when the second one opens, and that close event can remove the record of the new menu, which is then never saved. Allow one open at a time, and remove a record only when it belongs to the menu that closed.
- One menu shown to several players. On Folia their clicks run on different threads.
- Distance: a changed client keeps a menu open and walks away.
- Never answer every creative packet with a full inventory update. The client answers back, items blink, and the player is kicked for too many packets.

## Blocks

- Chest contents in a database: every way a chest can go: break, explosion, piston, wither, fire, end platform, world edit.
- An explosion event is not always destruction. A wind charge lists blocks that stay. Look at the explosion result.
- Delete the row first and drop the items after it succeeded. Drop only what the row held.

## Money

- Never write a balance that was calculated somewhere else. Two servers read 1000, both write their own result, and money appears. Send the **change**, and let the storage apply it in one statement with the check for enough money.
- Give each change its own id, so that a repeat after a lost answer counts once. Never "undo" by writing the old balance.
- Pay in the order: reserve or take, confirm, then hand over. If the answer is unclear, look up the id before deciding.
- Paying yourself. When both balances are read first, the second write wins and the money doubles. Refuse it in the transfer itself, not only in the command.
- Negative, zero, `NaN`, infinite and huge amounts. A `double` also loses small change.
- The player quits, dies or changes the world while the payment runs.
- The items in the hand changed between the check and the taking.

## EXP, rewards and points

- Can the action be repeated for nothing? Place and break, pick up and put back, cancel and repeat, spawner and spawn egg mobs, a second account as victim.
- Is the reward paid before another plugin can cancel the event? Pay at `MONITOR` priority and check `isCancelled`.
- Does a mark "already rewarded" survive a restart, and does it have a size limit?
- A failed read must be an error. If it looks like "new player", the next save resets the player to level 1.
- Leaving and joining must not heal, end a cooldown or undo a death.
