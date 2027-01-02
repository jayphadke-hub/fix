## What works  21/12/26
encode creates the string of fix msg and also calculates and adds 1)bodylength 2)checksum.in decode we are filling the blank hashmap fields with tags and values.
## What confused me    
nothing
## What's next 
tag 35 is checked in the run method of Handler class

## What works 22/12/26
if 35=A is sent,if session role is Initiator and session state is LOGON_SENT then Initiator accepts the connection and the session state is connected.
if session role is ACCEPTOR and session state is NEW,ACCEPTOR sends a logon.
if 35=1 is sent,we send heartbeat 35=0
if 35=2 is sent,we are iterating from beginning seq no. to ending seq no. and it sends the msgs again.
if 35=4 is sent,seq. reset expected number is set
if 35=5 is sent,logout

There are similar if,else if conditions supported by try catch blocks.
diff:we r creating a msg object reference of FixMessage and using it in Handler but here we r using streams and Paths.
i added 52 in he fields hashmap using LocalDateTime,DateTimeFormatter,using format fxn of LocalDateTime.
Baba explained how DateTime fxn works,i confused handler class with current class;

24/12/26
35=D reaches the acceptor's Handler, but no branch handles it, so nothing happens.

25/12/26
The initiator logs the 35=8 and carries on, with no reaction because there's no branch for it. expected++ still runs, so the sequence numbers stay in step.

What works: the acceptor builds and sends a 35=8 fill when an order arrives, and the initiator prints it.
What confused me: the condition checks what arrived and not what's being sent.
What's next: the logout part after the fill,it is still giving heartbeats(35=0) so it is still alive.

26/12/26
What works: Sequence Fill->initiator says goodbye->acceptor says goodbye->logout complete
What confused me: the "condition is what arrived, body is what I send" idea.
What's next: exiting the socket is remaining

28/12/26
Acceptor:49="BABA" 56="JAY"
Initiator:49="JAY" 56="BABA"

31/12/26
What works:we don't let damaged msg reach the inbound queue,so it doesn't reach the Handler(the brain)

What's next:After a rejection, the Handler and send threads are still running.So we fix that.

1/1/27
What works: Any message with a bad checksum or body length is now dropped, and the engine keeps listening.
What confused me: StringBuilder.replace() works by position, but String.replace() swaps text and returns a new copy.
What's next: After rejecting a wrong name, Handler and send threads keep running. Need to stop that.

2/1/27
What works:After a wrong name, the send thread stops instead of writing to a closed socket.
Confused me: the while check runs before take(), so the socket can close while the thread is still waiting there.
Next: Handler keeps running after a rejection, and the other side never closes its socket.