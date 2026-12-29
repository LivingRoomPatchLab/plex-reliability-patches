package community.plexreliability
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod

private data class Site(val owner:String,val name:String,val params:List<String>,val returns:String,val digest:String)
private fun gate() {
 require(packageMetadata.packageName=="com.plexapp.android" && packageMetadata.versionName=="10.30.8.4222" && packageMetadata.versionCode=="971048929") { "Only the reviewed original Plex 10.30.8.4222 /971048929 input is supported" }
}
private fun checked(s:Site):MutableMethod = mutableClassDefBy(s.owner).methods.single {
 it.name==s.name && it.parameterTypes.map{p->p.toString()}==s.params && it.returnType==s.returns
}.also{Contracts.check(it,s.digest)}
private fun compatibility(tv:Boolean)=Compatibility(
 packageName="com.plexapp.android",name="Plex",formFactor=if(tv)FormFactor.TV else null,
 signatures=setOf("822cd1246884be960e0f2667eb8afc5f7df08920363c2f16742933bfeb5717c6"),
 targets=listOf(AppTarget(version="10.30.8.4222",versionCodes=mapOf(SupportedAbi.ARM64_V8A to 971048929),isExperimental=true,minSdk=26,
 description="Exact reviewed legacy ARM64 input. Experimental transformations; no measured speed or complete app acceptance claim."))
)
private val KEY=Site("Lcom/plexapp/plex/activities/behaviours/KeyHandlerBehaviour;","dispatchKeyEvent",listOf("Landroid/view/KeyEvent;"),"Z","e661ea64a2a651df9848b4165d70e2659f91ef26a18208a1ad9294beb499d8de")
private val ANIMATION=Site("Lcom/plexapp/plex/home/tv/CollapsibleContentView;","f",listOf("Z"),"V","f5d00560ccb943d17bc1ae911bc3d000f9e9a080db56727354befaf70e3132bb")
private val BIND=Site("Lcom/plexapp/plex/cards/j;","m",listOf("Liw/d;", "Lcom/plexapp/plex/utilities/NetworkImageView;", "Landroid/widget/TextView;"),"V","30795f66fae43b1c0d6248f75515c5d8e72f28f2fac02ef0b16ee57d49bdfe88")
private val CLEAR=Site("Lcom/plexapp/plex/cards/j;","setPlexItem",listOf("Lcom/plexapp/plex/net/s2;"),"V","2b4eb2b355b0a5c831e309c82c5f1696209c13c207154ebb0dd5330af901cdf1")
private val STARTUP=Site("Lcom/plexapp/core/startup/initializers/KochavaInitializer;","a",listOf("Landroid/content/Context;"),"V","eb88585bbd0c0e1e3e61558abefee6ba70eaf9ba230cd27a214596243f41e724")
private val LAZY=Site("Lsl/f;","t",listOf(),"Lsl/j;","2f04d4e9c8caa4ed99502a6980c3d164acb5f1eb492a6e49b9dd88ca8edb17e0")

val remoteListenerPatch=patch(name="Plex TV - single-snapshot remote listener",description="Fixes a double weak-listener lookup race during remote input dispatch. Keeps existing key behavior; legacy TV only.",default=false) {
 compatibleWith(compatibility(true))
 execute{gate();Transforms.singleSnapshot(checked(KEY))}
}
val animationPatch=patch(name="Plex TV - animation target correctness",description="Avoids restarting an animation already headed to its target; handles first-frame reversal and disabled-animation cancellation without removing normal animation.",default=false) {
 compatibleWith(compatibility(true))
 execute{gate();Transforms.animation(checked(ANIMATION))}
}
val cardFallbackPatch=patch(name="Plex TV - recycled-card fallback cleanup",description="Cancels the card's own delayed title fallback before early-return rebinding and on item clearing. Preserves unrelated callbacks and image loading.",default=false) {
 compatibleWith(compatibility(true))
 execute{gate();val bind=checked(BIND);val clear=checked(CLEAR);Transforms.cardBind(bind);Transforms.cardClear(clear)}
}
val trackerStartupPatch=patch(name="Plex TV - optional tracker startup reduction",description="Suppresses two reviewed legacy Kochava startup/lazy-ID entry paths. Preserves Context validation, initializer completion and the existing metrics result. Not complete tracker removal or a measured CPU fix; modern phone Plex is unsupported.",default=false) {
 compatibleWith(compatibility(true))
 execute{gate();val startup=checked(STARTUP);val lazy=checked(LAZY);Transforms.startup(startup);Transforms.lazyId(lazy)}
}
val allPatches=setOf(remoteListenerPatch,animationPatch,cardFallbackPatch,trackerStartupPatch)
