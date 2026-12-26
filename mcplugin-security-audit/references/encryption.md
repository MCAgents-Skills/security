# Encryption

List every use of hashing, encryption, signatures, random numbers and TLS with file, purpose and method. Then judge each one twice: is it weak today, and does a quantum computer break it?

## What a quantum computer breaks

| Method | Broken | Use instead |
| --- | --- | --- |
| RSA, ECDSA, Ed25519 signatures | Yes | ML-DSA-65 (FIPS 204) |
| RSA, ECDH, X25519 key exchange | Yes, also later for traffic recorded today | X25519MLKEM768, the hybrid of X25519 and ML-KEM-768 (FIPS 203) |
| AES-256-GCM, ChaCha20-Poly1305 | No | Keep |
| AES-128 | Weaker in theory | AES-256 costs nothing extra |
| SHA-256, SHA-512, HMAC-SHA-256 | No | Keep |
| Argon2id, scrypt, bcrypt, PBKDF2 | No | Keep, with enough rounds |

Do not call SHA-256 or AES-256 "old". Replacing them buys nothing, and new code brings new bugs.

Key exchange comes first, because recorded traffic can be read later. Signatures for logins only have to hold at that moment.

## Weak today, without any quantum computer

- MD5, SHA-1, a single SHA-256 for a password. Use Argon2id, scrypt, or PBKDF2-HMAC-SHA-256 with 600,000 rounds, and a random salt for each password.
- AES in ECB or CBC mode without a check value. Use GCM with a new random 12 byte nonce for each message.
- A key made by hashing a short secret typed by a person. Use a password function for that.
- An encrypted value that can be copied to another player's row and still works there. Add the owner as additional data (AAD) of GCM.
- `Random` or `ThreadLocalRandom` for tokens. Use `SecureRandom`.
- `equals` for secrets. Use `MessageDigest.isEqual`.
- Unlimited password tries. Wait longer after each wrong one, for the player and for the thing they open.
- A client-made item or token that nobody can check. Seal it with an HMAC and a key that only the server has.

## Java

- `Signature.getInstance("ML-DSA-65")` and `KEM.getInstance("ML-KEM-768")` are part of the JDK since version 24. No library is needed.
- TLS chooses the key exchange, and not the plugin. X25519MLKEM768 was added to TLS in updates of a Java version, so look at the exact update the server runs. For Java 25 it is on by default from 25.0.5. Test it with `-Djavax.net.debug=ssl:handshake` instead of trusting this line.
- The hybrid needs both sides. A proxy in front of the server ends the TLS connection, so the proxy must support it too.
- Never build your own hybrid key exchange beside TLS.
- Certificates of public websites still have classical signatures. That is outside a plugin, so say so and do not claim that everything is post-quantum.

## Signed requests

A key that is sent with each request belongs to everybody who sees one request. Give each game server its own key and sign with it:

- Sign the method, the full path with the query, the time, a random number used once, and the hash of the body.
- The receiver refuses old times and numbers it has seen, also after a restart.
- Limit each key to the plugins it serves, and make it possible to revoke one.
- Refuse plain `http`, except to the same machine.
- Check the signature before parsing the body.

## Databases

- MySQL: `useSSL=false` sends everything readable, and `allowPublicKeyRetrieval=true` without TLS lets somebody in between take the password. Use `sslMode`.
- PostgreSQL: `sslmode=prefer` encrypts when it can and checks nothing. `verify-full` also checks who answers. It needs a trusted root certificate, so test it with a real server.
- Offer the owner one key: encrypt when possible, or insist and check the certificate.

## Changing a stored format

Write down whether old data must stay readable. In production, mark each stored value with its version and convert it when it is used next. Before production, delete it and say so clearly.
