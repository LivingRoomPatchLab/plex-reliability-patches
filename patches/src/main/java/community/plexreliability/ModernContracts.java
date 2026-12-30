package community.plexreliability;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.instruction.formats.ArrayPayload;
import com.android.tools.smali.dexlib2.iface.reference.*;
import java.nio.charset.StandardCharsets;

/** Typed, implementation-independent original/mutable comparison. Unknown reference kinds fail closed. */
public final class ModernContracts {
 private ModernContracts(){}
 private static void parameters(StringBuilder s,Iterable<? extends CharSequence> p){for(CharSequence t:p)s.append(t).append(';');}
 private static void reference(StringBuilder s,Reference ref){
  if(ref instanceof MethodReference){MethodReference r=(MethodReference)ref;s.append("M:").append(r.getDefiningClass()).append("->").append(r.getName()).append('(');parameters(s,r.getParameterTypes());s.append(')').append(r.getReturnType());}
  else if(ref instanceof FieldReference){FieldReference r=(FieldReference)ref;s.append("F:").append(r.getDefiningClass()).append("->").append(r.getName()).append(':').append(r.getType());}
  else if(ref instanceof StringReference){String v=((StringReference)ref).getString();s.append("S:").append(v.length()).append(':').append(v);}
  else if(ref instanceof TypeReference)s.append("T:").append(((TypeReference)ref).getType());
  else if(ref instanceof MethodProtoReference){MethodProtoReference r=(MethodProtoReference)ref;s.append("P:");parameters(s,r.getParameterTypes());s.append(')').append(r.getReturnType());}
  else throw new IllegalArgumentException("Unreviewed DEX reference kind");
 }
 public static String digest(Method m){
  MethodImplementation body=m.getImplementation();if(body==null)throw new IllegalArgumentException("Missing method body");
  StringBuilder s=new StringBuilder();s.append(m.getDefiningClass()).append('|').append(m.getName()).append('|');parameters(s,m.getParameterTypes());s.append('|').append(m.getReturnType()).append('|').append(m.getAccessFlags()).append('|').append(body.getRegisterCount());
  for(Instruction i:body.getInstructions()){
   s.append('\n').append(i.getOpcode().name()).append(':').append(i.getCodeUnits());
   if(i instanceof FiveRegisterInstruction){FiveRegisterInstruction r=(FiveRegisterInstruction)i;int[] a={r.getRegisterC(),r.getRegisterD(),r.getRegisterE(),r.getRegisterF(),r.getRegisterG()};s.append(":args=").append(r.getRegisterCount());for(int n=0;n<r.getRegisterCount();n++)s.append(',').append(a[n]);}
   else if(i instanceof RegisterRangeInstruction){RegisterRangeInstruction r=(RegisterRangeInstruction)i;s.append(":range=").append(r.getStartRegister()).append(',').append(r.getRegisterCount());}
   else if(i instanceof ThreeRegisterInstruction){ThreeRegisterInstruction r=(ThreeRegisterInstruction)i;s.append(":r=").append(r.getRegisterA()).append(',').append(r.getRegisterB()).append(',').append(r.getRegisterC());}
   else if(i instanceof TwoRegisterInstruction){TwoRegisterInstruction r=(TwoRegisterInstruction)i;s.append(":r=").append(r.getRegisterA()).append(',').append(r.getRegisterB());}
   else if(i instanceof OneRegisterInstruction)s.append(":r=").append(((OneRegisterInstruction)i).getRegisterA());
   if(i instanceof ReferenceInstruction){s.append(":ref=");reference(s,((ReferenceInstruction)i).getReference());}
   if(i instanceof DualReferenceInstruction){s.append(":ref2=");reference(s,((DualReferenceInstruction)i).getReference2());}
   if(i instanceof WideLiteralInstruction)s.append(":lit=").append(((WideLiteralInstruction)i).getWideLiteral());
   if(i instanceof OffsetInstruction)s.append(":off=").append(((OffsetInstruction)i).getCodeOffset());
   if(i instanceof SwitchPayload)for(SwitchElement e:((SwitchPayload)i).getSwitchElements())s.append(":switch=").append(e.getKey()).append(',').append(e.getOffset());
   if(i instanceof ArrayPayload){ArrayPayload a=(ArrayPayload)i;s.append(":width=").append(a.getElementWidth());for(Number n:a.getArrayElements())s.append(':').append(n.longValue());}
  }
  for(TryBlock<? extends ExceptionHandler> t:body.getTryBlocks()){
   s.append("\ntry=").append(t.getStartCodeAddress()).append(',').append(t.getCodeUnitCount());
   for(ExceptionHandler e:t.getExceptionHandlers())s.append(':').append(e.getExceptionType()).append('@').append(e.getHandlerCodeAddress());
  }
  return HbcEdits.sha256(s.toString().getBytes(StandardCharsets.UTF_8));
 }
 public static void check(Method current,Method original){
  if(!digest(current).equals(digest(original)))throw new IllegalArgumentException("Unreviewed or previously modified modern method: "+current.getDefiningClass()+"->"+current.getName());
 }
}
