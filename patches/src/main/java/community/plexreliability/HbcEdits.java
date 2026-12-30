package community.plexreliability;

import java.security.MessageDigest;
import java.util.Arrays;

/** Exact-input, same-length application-format edits. Never mutates the supplied input. */
public final class HbcEdits {
    private HbcEdits() { }
    public static String sha256(byte[] bytes) { return hex(digest("SHA-256",bytes,0,bytes.length)); }
    private static byte[] digest(String name,byte[] b,int at,int n) {
        try {MessageDigest d=MessageDigest.getInstance(name);d.update(b,at,n);return d.digest();}
        catch(java.security.NoSuchAlgorithmException e){throw new IllegalStateException(e);}
    }
    private static String hex(byte[] b) {
        char[] alphabet="0123456789abcdef".toCharArray(),out=new char[b.length*2];
        for(int i=0;i<b.length;i++){out[i*2]=alphabet[(b[i]>>>4)&15];out[i*2+1]=alphabet[b[i]&15];}
        return new String(out);
    }
    public static byte[] edit(byte[] input,int[] offsets,int[] lengths,String[] hashes,byte[][] replacements) {
        if(input==null || input.length<148 || input.length>32*1024*1024)throw new IllegalArgumentException("Unsupported Hermes size");
        byte[] magic={(byte)0xc6,0x1f,(byte)0xbc,3,(byte)0xc1,3,0x19,0x1f};
        for(int i=0;i<8;i++)if(input[i]!=magic[i])throw new IllegalArgumentException("Not Hermes bytecode");
        if((input[8]!=99 && input[8]!=96) || input[9]!=0 || input[10]!=0 || input[11]!=0)throw new IllegalArgumentException("Unreviewed Hermes version");
        int body=input.length-20;
        if(!Arrays.equals(digest("SHA-1",input,0,body),Arrays.copyOfRange(input,body,input.length)))
            throw new IllegalArgumentException("Invalid original Hermes footer");
        if(offsets==null || lengths==null || hashes==null || replacements==null || offsets.length==0 ||
            offsets.length!=lengths.length || offsets.length!=hashes.length || offsets.length!=replacements.length)
            throw new IllegalArgumentException("Incomplete edit manifest");
        for(int i=0;i<offsets.length;i++) {
            int at=offsets[i],n=lengths[i];byte[] replacement=replacements[i];
            if(at<128 || n<1 || at>body-n || replacement==null || replacement.length==0 || replacement.length>n ||
                hashes[i]==null || !hashes[i].matches("[0-9a-f]{64}"))throw new IllegalArgumentException("Invalid guarded edit span");
            if(!hex(digest("SHA-256",input,at,n)).equals(hashes[i]))throw new IllegalArgumentException("Unreviewed or already modified function");
            for(int j=0;j<i;j++)if(at<offsets[j]+lengths[j] && offsets[j]<at+n)throw new IllegalArgumentException("Overlapping edit spans");
        }
        byte[] output=input.clone();
        for(int i=0;i<offsets.length;i++)System.arraycopy(replacements[i],0,output,offsets[i],replacements[i].length);
        System.arraycopy(digest("SHA-1",output,0,body),0,output,body,20);
        return output;
    }
}
