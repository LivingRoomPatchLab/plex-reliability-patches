package community.plexreliability;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Method;
import static org.junit.jupiter.api.Assertions.*;

public class NetworkPrivacyTest {
    private String filter(String url) throws Exception {
        Class<?> c=null;try{c=Class.forName("community.plexreliability.extension.NetworkPrivacy");}catch(ClassNotFoundException ignored){}
        assertNotNull(c,"Missing narrow privacy policy");
        return (String)c.getMethod("filterUrl",String.class).invoke(null,url);
    }
    @Test public void blocksOnlyExplicitPlexAnalyticsAndKochavaHosts() throws Exception {
        assertEquals("http://127.0.0.1:0/",filter("https://analytics.plex.tv/events"));
        assertEquals("http://127.0.0.1:0/",filter("https://plex.adsmeasurement.com/log"));
        assertEquals("http://127.0.0.1:0/",filter("https://control.kochava.com/track"));
        assertEquals("http://127.0.0.1:0/",filter("https://KOCHAVA.COM/log"));
    }
    @Test public void preservesFlagsPushAuthPlaybackAndHostBoundaries() throws Exception {
        String[] keep={"https://api.statsig.com/v1/initialize","https://firebaselogging.googleapis.com/","https://plex.tv/api/v2/users/signin","https://server.plex.direct/library/parts/1","https://analytics.plex.tv.evil.invalid/","https://analytics.plex.tv@plex.tv/path","https://evilkochava.com/log","not a URL","blob:x","http://127.0.0.1:0/"};
        for(String url:keep)assertEquals(url,filter(url));
        assertNull(filter(null));
    }
}
