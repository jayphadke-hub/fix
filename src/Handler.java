
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.TimeUnit;

public class Handler extends Thread {
    private Map<Integer,FixMessage> store;

    private FixMessageQueue inbound, outbound;
    private int expected=1;
    private int outgoing=1;
    private LocalDateTime lastSent;
    SessionRole role;
    SessionState state=SessionState.NEW;
    Handler(FixMessageQueue inbound, FixMessageQueue outbound, SessionRole role)
    {
        this.inbound = inbound;
        this.outbound = outbound;
        this.store = new LinkedHashMap<>();
        this.lastSent = LocalDateTime.now();
        this.role = role;
    }

    private void send(FixMessage m)
    {
        try {
            m.setField(34, String.valueOf(outgoing));
            if(!"Y".equals(m.getField(43)))
            {
                store.put(outgoing++,m);
            }
            lastSent=LocalDateTime.now();
            outbound.put(m);
            System.out.println("added to outbound "+m.toString());
        } catch (Exception e) {
            System.out.println("ERROR WHILE ADDING MSG TO OUTBOUND Q");
        }
    }

    private FixMessage getMessage(String msgType)
    {
        FixMessage m = new FixMessage();
        m.setField(8, "FIX.4.4");
        m.setField(35, msgType);
        if(role==SessionRole.ACCEPTOR)
        {
            m.setField(49, "BABA");
            m.setField(56, "JAY");
        }
        else
        {
            m.setField(49, "JAY");
            m.setField(56, "BABA");
        }
        m.setField(34, String.valueOf(outgoing));

        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd-HH:mm:ss");
        String sendingTime = now.format(formatter);
        m.setField(52, sendingTime);
        return m;
    }

    @Override
    public void run(){
        try {
            if(role==SessionRole.INITIATOR && SessionState.NEW==state)
            {
                FixMessage logon = getMessage("A");
                logon.setField(98,"0");
                logon.setField(108,"30");
                send(logon);
                state=SessionState.LOGON_SENT;
            }
            while (true) {
                LocalDateTime now=LocalDateTime.now();
                Duration d=Duration.between(lastSent, now);
                if(d.toSeconds()>30)
                {
                    FixMessage hb=getMessage("0");
                    send(hb);
                }
                FixMessage msg=(FixMessage)inbound.poll(10,TimeUnit.SECONDS);
                if (msg==null) continue;
                System.out.println("Process handling "+msg.toString());
                int seq=msg.getInt(34);
                if(seq<expected && !"Y".equals(msg.getField(43))) throw new Exception("FATAL ERROR: RECD SEQ NO < EXPECTED");
                else if(seq>expected)
                {
                    FixMessage m = getMessage("2");
                    m.setField(7,String.valueOf(expected));
                    m.setField(16,String.valueOf(seq-1));
                    send(m);
                }
                if(msg.getField(35).equals("A"))
                {
                    if(role==SessionRole.ACCEPTOR && state==SessionState.NEW)
                    {
                        FixMessage logon = getMessage("A");
                        logon.setField(98,"0");
                        logon.setField(108,"30");
                        send(logon);
                        state=SessionState.CONNECTED;
                    }
                    else if(role==SessionRole.INITIATOR && state==SessionState.LOGON_SENT)
                    {
                        state=SessionState.CONNECTED;
                        System.out.println("LOGON SUCCESSFUL");
                        FixMessage m=getMessage("D");
                        m.setField(11,"ORD1");
                        m.setField(55,"INFY");
                        m.setField(54,"1");
                        m.setField(38,"100");
                        m.setField(40,"1");
                        m.setField(60,m.getField(52));
                        send(m);
                        /*state=SessionState.LOGOUT_SENT;
                        send(m);*/
                    }
                    else
                    {
                        System.out.println("ERROR:LOGON RECEIVED WHILE ALREADY CONNECTED");
                    }
                }
                else if(msg.getField(35).equals("1"))
                {
                    FixMessage hb=getMessage("0");
                    send(hb);
                }
                else if(msg.getField(35).equals("2"))
                {
                    int beginSeqNo=msg.getInt(7);
                    int endSeqNo=msg.getInt(16);
                    if(endSeqNo==0)
                    {
                        endSeqNo=outgoing-1;
                    }
                    for(int i=beginSeqNo;i<=endSeqNo;i++)
                    {
                        FixMessage m=store.get(i);
                        m.setField(43,"Y");
                        send(m);
                    }
                }
                else if(msg.getField(35).equals("4"))
                {
                    expected=msg.getInt(36)-1;
                }
                else if(msg.getField(35).equals("5") && role==SessionRole.ACCEPTOR)
                {
                    FixMessage logout=getMessage("5");
                    send(logout);
                    state=SessionState.DISCONNECTED;
                }
                else if(msg.getField(35).equals("5") && role==SessionRole.INITIATOR && state==SessionState.LOGOUT_SENT)
                {
                    System.out.println("LOGOUT COMPLETE");
                }
                else if(msg.getField(35).equals("D") && role==SessionRole.ACCEPTOR)
                {
                    FixMessage f=getMessage("8");
                    f.setField(56,"JAY");
                    f.setField(11,msg.getField(11));
                    f.setField(37,"EX1");
                    f.setField(17,"EXEC1");
                    f.setField(150,"F");
                    f.setField(39,"2");
                    System.out.println("ORDER RECEIVED!!!");
                    f.setField(55,msg.getField(55));
                    f.setField(54,msg.getField(54));
                    f.setField(14,msg.getField(38));
                    System.out.println("Order received"+"tag 55: "+msg.getField(55)+" tag38: "+msg.getField(38));
                    send(f);
                }
                else if(msg.getField(35).equals("8")&& role==SessionRole.INITIATOR)
                {
                    System.out.println("FILL RECEIVED!!!");
                    System.out.println("tag 55: "+msg.getField(55)+" tag14: "+msg.getField(14));
                    FixMessage f=getMessage("5");
                    send(f);
                    state=SessionState.LOGOUT_SENT;
                }
                expected++;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
