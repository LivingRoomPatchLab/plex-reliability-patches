package community.plexreliability;
import org.junit.jupiter.api.Test;
import java.lang.reflect.*;
import java.security.MessageDigest;
import java.util.Arrays;
import static org.junit.jupiter.api.Assertions.*;

public class HbcEditsTest {
    static String hex(byte[] a) {StringBuilder s=new StringBuilder();for(byte b:a)s.append(String.format("%02x",b));return s.toString();}
    static byte[] fixture() throws Exception {
        byte[] b=new byte[256];byte[] magic={(byte)0xc6,0x1f,(byte)0xbc,3,(byte)0xc1,3,0x19,0x1f};
        System.arraycopy(magic,0,b,0,8);b[8]=99;b[140]=1;b[141]=2;b[142]=3;b[143]=4;
        System.arraycopy(MessageDigest.getInstance("SHA-1").digest(Arrays.copyOf(b,236)),0,b,236,20);return b;
    }
    static String siteHash(byte[] b) throws Exception {return hex(MessageDigest.getInstance("SHA-256").digest(Arrays.copyOfRange(b,140,144)));}
    static byte[] edit(byte[] b,int[] at,int[] lengths,String[] hashes,byte[][] replacement) throws Exception {
        Class<?> c=null;try{c=Class.forName("community.plexreliability.HbcEdits");}catch(ClassNotFoundException ignored){}
        assertNotNull(c,"Missing atomic guarded Hermes edits");
        try{return (byte[])c.getMethod("edit",byte[].class,int[].class,int[].class,String[].class,byte[][].class).invoke(null,b,at,lengths,hashes,replacement);}
        catch(InvocationTargetException e){throw (Exception)e.getCause();}
    }
    @Test public void appliesGuardedEditWithoutMutatingInputAndRetainsValidFooter() throws Exception {
        byte[] b=fixture(),before=b.clone();byte[] out=edit(b,new int[]{140},new int[]{4},new String[]{siteHash(b)},new byte[][]{{(byte)150,0,118,0}});
        assertArrayEquals(before,b);assertEquals(150,out[140]&255);
        assertArrayEquals(MessageDigest.getInstance("SHA-1").digest(Arrays.copyOf(out,236)),Arrays.copyOfRange(out,236,256));
        for(int i=0;i<236;i++)if(i<140||i>143)assertEquals(b[i],out[i]);
    }
}
