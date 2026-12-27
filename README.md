# FIX Engine (FIX 4.4)

## What it does
4.4 is the version of the FIX language, and the engine is the software that speaks it. A FIX engine is a mechanism in which a client and an acceptor can communicate via FIX messages. It is mainly used for trading.

## How to run
Run `App.java` in IntelliJ. The FIX messages are printed in the terminal.

`LOGON SUCCESSFUL` appears near the start and `LOGOUT COMPLETE` at the end. The program does not stop by itself after that. Stop it with the red square.

## How it works
- **App:** runs the client and the acceptor threads.
- **Acceptor:** waits on port 9274 for the client to connect, and then makes a `FixSession` with the role ACCEPTOR.
- **Client:** connects on port 9274 and then makes a `FixSession` with the role INITIATOR.
- **FixSession:** is given the socket, creates the inbound queue and the outbound queue, and has the functions `sendLoop()` and `receiveLoop()`.
- **Handler:** the acceptor and the client talk via sockets. The Handler reads the inbound queue and puts replies on the outbound queue.
- **FixMessage:** has functions like `encode()`, which turns the map into text and calculates fields 9 (body length) and 10 (checksum).
- **FixMessageQueue:** extends `LinkedBlockingQueue<FixMessage>`.
- **SessionState:** `NEW`, `LOGON_SENT`, `CONNECTED`, `LOGOUT_SENT` and `DISCONNECTED`. These are the states of the connection between the client and the acceptor.
- **SessionRole:** the two communicators, `INITIATOR` and `ACCEPTOR`.
- **SessionConfig:** it just holds the settings. We don't use it in any class.

## A run, step by step
1. The initiator logs on first and sends `35=A` to the acceptor.
2. The acceptor also replies with a logon, and they are both connected.
3. The initiator sends `35=D` for a new order.
4. The acceptor gives back the fill, `35=8` (Execution Report).
5. The initiator sends `35=5` (logout).
6. The acceptor replies with a logout.

## What's next
Closing the connection after the logout is the one step that is missing. It isn't done yet.