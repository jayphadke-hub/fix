import java.time.LocalDateTime;
//import java.time.chrono.ChronoLocalDate;
import java.time.format.DateTimeFormatter;

public class FixMessageDemo {
    public static void main(String[]args)
    {
        FixMessage f=new FixMessage();
        f.setField(8,"FIX.4.4");
        f.setField(35,"D");
        f.setField(49,"JAY");
        f.setField(56,"BABA");
        f.setField(34,"5");
        f.setField(11,"ORD1");
        f.setField(55,"INFY");
        f.setField(54,"1");
        f.setField(38,"100");
        f.setField(40,"1");
        String str=f.encode();
        String n=str.replace("JAY","RAM");
        System.out.println(f.isValidBodyLength(n));
        System.out.println(f.isValidCheckSum(n));
        n=str.replace("JAY","JAYS");
        System.out.println(f.isValidBodyLength(n));
        System.out.println(f.isValidCheckSum(n));

        //System.out.println(f.encode());
        //TO DO
        LocalDateTime now=LocalDateTime.now();
        DateTimeFormatter formatter=DateTimeFormatter.ofPattern("yyyyMMdd-HH:mm:ss");
        String sendingTime=now.format(formatter);
        f.setField(52,sendingTime);
        f.setField(60,sendingTime);
        String a=f.toString();
        /*FixMessage g=new FixMessage();
        g.decode(a);*/
       // System.out.println(g.getField(35));
        System.out.println(f.toString());

    }
}
