public class FixMessageDemo {
    public static void main(String[]args)
    {
        FixMessage f=new FixMessage();
        f.setField(8,"FIX.4.4");
        f.setField(35,"A");
        f.setField(49,"RAM");
        f.setField(56,"BABU");
        f.setField(34,"5");
        //System.out.println(f.encode());
        String a=f.encode();
        FixMessage g=new FixMessage();
        g.decode(a);
        System.out.println(g.getField(35));
    }
}
