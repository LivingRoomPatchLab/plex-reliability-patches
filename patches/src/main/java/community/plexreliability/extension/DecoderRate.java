package community.plexreliability.extension;

/** Optional whole-playback codec hint, not a seek-only switch. No sample/frame rewriting. */
public final class DecoderRate {
 private DecoderRate(){}
 /** Changed only by the explicitly selected, bounded patch option. Zero retains the original hint. */
 private static int desiredRate(){return 60;}
 /** Preserve unknown, nonpositive and already-higher rates. */
 public static float hint(float original,int desired){
  if(desired<0||desired>120)return original;
  return original>0 && original<desired ? desired : original;
 }
 /** Runtime adapter called at the reviewed renderer return sites. */
 public static float operatingRate(float original){return hint(original,desiredRate());}
}
