import java.time.LocalDateTime;
//import java.time.chrono.ChronoLocalDate;
import java.time.format.DateTimeFormatter;

public class FixMessageDemo {
    public static void main(String[]args)
    {
        FixMessage f=new FixMessage();
        f.setField(8,"FIX.4.4");
        f.setField(35,"5");
        f.setField(49,"RAM");
        f.setField(56,"BABU");
        f.setField(34,"5");
        //System.out.println(f.encode());
        //TO DO
        LocalDateTime now=LocalDateTime.now();
        DateTimeFormatter formatter=DateTimeFormatter.ofPattern("yyyy:MM:dd-HH:mm:ss");
        String sendingTime=now.format(formatter);
        f.setField(52,sendingTime);
        String a=f.encode();
        FixMessage g=new FixMessage();
        g.decode(a);
       // System.out.println(g.getField(35));
        System.out.println(f.toString());

    }
}
