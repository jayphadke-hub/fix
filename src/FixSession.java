import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.io.InputStream;
public class FixSession {
    private Socket socket;
    private FixMessageQueue inbound, outbound;
    private Handler handler;
    private SessionRole role;
    //private SessionState state;
    public FixSession(Socket socket,SessionRole role) {
        this.role=role;
        //this.state=SessionState.NEW;
        this.socket = socket;
        inbound = new FixMessageQueue();
        outbound = new FixMessageQueue();
        this.handler = new Handler(inbound, outbound, role);
        handler.start();
        Thread sThread=new Thread(this::sendLoop,"SendThread");
        sThread.start();
        sThread=new Thread(this::receiveLoop,"ReceiveThread");
        sThread.start();
    }
    public void sendLoop()
    {
        while(!socket.isClosed())
        {
            try 
            {
                FixMessage m=(FixMessage)outbound.take();
                byte[]bArr=m.encode().getBytes();
                if(socket.isClosed())
                {
                    return;
                }
                socket.getOutputStream().write(bArr);
                System.out.println("sent msg on wire"+m.toString());       
            } 
            catch (Exception e) 
            {
                e.printStackTrace();
            }
        }
    }

    public void receiveLoop() {
        try {
            InputStream is = socket.getInputStream();
            int b = 0;
            StringBuilder sb = new StringBuilder();
            while ((b = is.read()) != -1) {
                char a = (char) b;
                sb.append(a);
                if (a == '\u0001') {
                    boolean flag = sb.toString().contains("\u000110=");
                    FixMessage f=new FixMessage();
                    if (flag) {
                            if(!(f.isValidCheckSum(sb.toString()) && f.isValidBodyLength(sb.toString())))
                            {
                                System.out.println("ERROR!!! Invalid fix message");
                                sb.setLength(0);
                                continue;
                            }
                        FixMessage m = new FixMessage();
                        m.decode(sb.toString());
                        if(!(m.getField(49).equals("JAY") && m.getField(56).equals("BABA")) && role==SessionRole.ACCEPTOR)
                        {
                            System.out.println("ERROR: EXPECTED: 49=JAY and 56=BABA");
                            System.out.println("RECEIVED: 49= "+m.getField(49)+" 56= "+m.getField(56));
                            socket.close();
                            return;
                        }
                        if(!(m.getField(49).equals("BABA") && m.getField(56).equals("JAY")) && role==SessionRole.INITIATOR)
                        {
                            System.out.println("ERROR: I expect 49=BABA and 56=JAY");
                            System.out.println("RECEIVED: 49= "+m.getField(49)+" 56= "+m.getField(56));
                            socket.close();
                            return;
                        }
                        inbound.put(m);
                        System.out.println("recieved raw bytes " +m.toString());
                        sb.setLength(0);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("ERROR :" + e.getMessage());
        }
    }
}
