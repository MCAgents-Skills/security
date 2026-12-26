# Database, Network and Release

## Database

- Values are bound. Names of tables and columns come from a fixed list in the code. For MongoDB, a value from outside must not become an operator.
- Check and change in one statement or transaction: `UPDATE ... SET amount = amount - ? WHERE amount >= ?`, then look at the number of changed rows.
- A unique key in the database is the real guard against doubles. A check before the insert is not, because two servers do it at once.
- When the connection breaks during a commit, nobody knows whether it worked. Look it up before reporting a failure.
- A failed read is an error, and never "no data".
- Times in UTC, or in a type with a time zone. An end date that cannot be read means refuse, and not "for ever".
- Lengths: a MySQL `TEXT` holds 64 KB, a `MEDIUMTEXT` 16 MB, a MongoDB document 16 MB, and `max_allowed_packet` is a limit too.
- A typing mistake in the database type must stop the plugin. A silent new SQLite file looks like lost data.
- Time limits for connecting, waiting and reading. A dead connection must not block the plugin for ever.
- Logs need an end date, or the disk fills up.

## Stored items

`BukkitObjectInputStream` reads Java objects. Whoever can write into the database can then create objects of any class on the server. Use the byte format of the server where it exists, or put an `ObjectInputFilter` with a short list of allowed classes in front, and limit the size after unpacking.

## HTTP server

- Order: limit, check who asks, then read the body, then parse. Small JSON can use a hundred times its size in memory.
- Limit body size, time, number of fields and number of waiting password checks.
- Slow hashing behind a queue without a limit is a way to lock everybody out.
- Each route checks whether this caller may touch **this** object, and not only whether the caller is logged in.
- A refused request must not cost a player items. Do not count saves in a rate limit, or make the caller repeat them.
- Behind a proxy, take the client address only from the proxies you know.
- Texts of database errors go to the log and not to the client.

## HTTP client and downloads

- `https` only, and check it again after each redirect.
- A time limit for the whole answer. The request timeout of the Java `HttpClient` ends when the headers arrive, and the body can still hang.
- A size limit while reading, and also for unpacked archives.
- An address from outside must not reach private networks, neither directly nor through DNS or a redirect. Include IPv6.
- Compare a downloaded jar with the checksum the platform publishes. If there is none, say that it was not checked.
- A file name from outside never becomes a path. Compare the plugin name inside the jar before replacing another one.

## Build and release

- The job that runs tests has no right to publish or push.
- Actions of others are pinned to a commit, and the Gradle wrapper has a checksum.
- Own packages are looked up only in the own repository. Otherwise somebody publishes the same name in a public one.
- A shared workflow used by many repositories needs a review before each change, because it can release all of them.
- Use the newest stable versions of dependencies, and check them for known holes.
