package community.plexreliability.extension;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;

/** Narrow policy: no DNS/TLS changes, feature-config/push/ad-delivery blocking, or URL logging. */
public final class NetworkPrivacy {
    private NetworkPrivacy() { }
    public static String filterUrl(String url) {
        if(url==null)return null;
        try {
            URI parsed=new URI(url);
            String scheme=parsed.getScheme(),host=parsed.getHost();
            if(host==null || !("https".equalsIgnoreCase(scheme)||"http".equalsIgnoreCase(scheme)))return url;
            host=host.toLowerCase(Locale.ROOT);
            if(host.equals("analytics.plex.tv") || host.equals("plex.adsmeasurement.com") ||
                host.equals("kochava.com") || host.endsWith(".kochava.com"))return "http://127.0.0.1:0/";
        } catch(URISyntaxException ignored) { }
        return url;
    }
}
