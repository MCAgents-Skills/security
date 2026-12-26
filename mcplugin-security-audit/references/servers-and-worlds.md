# Several Servers, Worlds and Threads

## One player, two servers

A game server can freeze for a minute and then go on as if nothing happened. That is the case every lock has to survive.

- **The writer proves that it still owns the player.** Check the lock in the same transaction as the save. "Refresh the lock, then save" has a gap.
- **A refresh never takes a lock.** If the row is gone or belongs to somebody else, the server lost the player. Stop saving and remove the player.
- **Each lock has a random id for each start.** A server id in a file gets copied together with the folder, and then two servers think they are one.
- **Renew by the clock and not by ticks.** A slow server runs fewer ticks, and its healthy locks run out.
- A lock that is too old can be taken, else a crash locks people out for ever. Say in the docs how long that takes.
- The same rules hold for everything shared: backpacks, guild chests, ender chest pages of another account, worlds.
- What a server keeps in memory gets old when another server writes. Read again at join, and merge instead of writing a whole list back.
- Compare before writing: "set to 5 if it is still 4". Never write a whole record that was read long ago.

## Joining and leaving

- Between the join and the end of loading the player must not pick up, drop, click, run commands, take damage or be saved.
- A loading that never ends needs a time limit and a clear message.
- `Player` objects die at quit. After a rejoin `isOnline()` on the old object can still say yes. Keep the UUID and look the player up again.
- A callback may run after the quit, after a rejoin, or in another world. Check again at the moment you give or take something.
- The storage is not there at the start: let nobody join, rather than run without protection.

## Death

- The player leaves on the death screen, joins another server, or dies twice in one tick.
- Several inventory pages: decide what drops, and let one place do it.
- Another plugin cancels or changes the death.

## Worlds

- Two calls that load the same world at once: the second must wait for the first. Unpacking a folder over a running world rolls it back.
- Ask for the world before loading it. A refusal after loading comes too late.
- Never replace a newer local folder with an older stored copy.
- World and folder names from a player: allow a short list of characters. `..`, slashes, a name that differs only in upper and lower case, and names of the main worlds must fail.
- Check access for every way in: command, portal, bed, respawn, join, and teleports of other plugins.
- Two servers with a world of the same name do not have the same world. Compare the world id.
- A player who can create or load worlds can fill the disk and the memory. Set limits, and unload empty worlds.

## Folia and threads

- Each region has its own thread. Touch a player, block or inventory only on the thread that owns it.
- A shared inventory with two viewers in two regions has no protection at all. Allow one viewer, or keep the items in your own locked data.
- Some Bukkit events do not fire on Folia. Look, and do not assume.
- Storage and HTTP never run on a game thread. The result goes back through the scheduler.
- Work in the common pool of Java blocks every other plugin when it waits. Use your own threads, with a limit.
- A queue without a limit fills the memory. When it is full, decide on purpose what is dropped, and never drop items or money.

## Stopping

- Save before the storage closes, and wait for it with a time limit.
- Work that starts other work must be counted too.
- What could not be saved goes to a file, and is read at the next start.
