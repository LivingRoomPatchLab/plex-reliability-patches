package community.plexreliability;

import org.junit.jupiter.api.Test;
import java.lang.reflect.Method;
import static org.junit.jupiter.api.Assertions.*;

public class SeekConfirmStateTest {
    private Object state() throws Exception {
        Class<?> type = null;
        try { type = Class.forName("community.plexreliability.extension.SeekConfirmState"); }
        catch (ClassNotFoundException ignored) { }
        assertNotNull(type, "Missing bounded seek-confirm state machine");
        return type.getConstructor().newInstance();
    }
    private boolean key(Object s, int code, int action, long down, long now, int repeat, int device, boolean canceled) throws Exception {
        return (Boolean)s.getClass().getMethod("onKey", int.class,int.class,long.class,long.class,int.class,int.class,boolean.class)
            .invoke(s,code,action,down,now,repeat,device,canceled);
    }
    private void seek(Object s, long now) throws Exception {
        Method mark=null;
        try { mark=s.getClass().getMethod("onSeek",long.class); } catch (NoSuchMethodException ignored) { }
        assertNotNull(mark,"Missing seek-confirm marker");
        mark.invoke(s,now);
    }
    @Test public void onlyConfirmedShortSelectReleaseIsConsumedOnce() throws Exception {
        Object s=state();
        assertFalse(key(s,23,0,100,100,0,1,false));
        seek(s,150);
        assertTrue(key(s,23,1,100,180,0,1,false));
        assertFalse(key(s,23,1,100,190,0,1,false));
    }
    @Test public void canceledRepeatedExpiredAndDifferentDeviceReleasesStayUnchanged() throws Exception {
        for (int scenario=0;scenario<7;scenario++) {
            Object s=state();
            key(s,23,0,100,100,0,1,false);
            if(scenario==0) key(s,23,0,100,130,1,1,false);
            if(scenario==1) key(s,22,0,110,110,0,1,false);
            seek(s,scenario==2?500:150);
            assertFalse(key(s,23,1,scenario==3?101:100,scenario==4?600:180,0,scenario==5?2:1,scenario==6));
        }
    }
    @Test public void programmaticSeekWithoutMatchingSelectNeverConsumesInput() throws Exception {
        Object s=state(); seek(s,100);
        assertFalse(key(s,23,1,50,120,0,1,false));
        key(s,85,0,200,200,0,1,false); seek(s,210);
        assertFalse(key(s,85,1,200,230,0,1,false));
    }
    @Test public void ordinaryKeyDownAndUpStayUnconsumed() throws Exception {
        Object s=state();
        assertFalse(key(s,23,0,100,100,0,1,false));
        assertFalse(key(s,23,1,100,140,0,1,false));
        assertFalse(key(s,85,0,200,200,0,1,false));
        assertFalse(key(s,85,1,200,230,0,1,false));
    }
}
