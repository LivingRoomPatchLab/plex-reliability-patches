package community.plexreliability;

import app.morphe.patcher.extensions.InstructionExtensions;
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import java.util.ArrayList;
import java.util.List;

/** Modified conservative time-only adaptation; no RAM, cache, decoder or JNI changes. See NOTICE. */
public final class ModernBufferTransforms {
 private ModernBufferTransforms(){}
 public static void apply(MutableMethod method,String expected,int startMs,int resumeMs){
  if(startMs<500||startMs>2500||resumeMs<1000||resumeMs>5000||resumeMs<startMs||startMs%500!=0||resumeMs%500!=0)
   throw new IllegalArgumentException("Unreviewed buffering times; resume must be at least startup time");
  if(expected==null||!expected.matches("[0-9a-f]{64}")||!expected.equals(ModernContracts.digest(method)))
   throw new IllegalArgumentException("Unreviewed or previously modified buffering method");
  List<Instruction> instructions=new ArrayList<>(method.getImplementation().getInstructions());
  List<Integer> indexes=new ArrayList<>();int starts=0,resumes=0;
  for(int i=0;i<instructions.size();i++){
   Instruction ins=instructions.get(i);if(!(ins instanceof WideLiteralInstruction))continue;
   long value=((WideLiteralInstruction)ins).getWideLiteral();if(value!=2500&&value!=5000)continue;
   if(ins.getOpcode()!=Opcode.CONST_16&&ins.getOpcode()!=Opcode.CONST_WIDE_16)
    throw new IllegalArgumentException("Unreviewed buffering literal encoding");
   if(value==2500)starts++;else resumes++;indexes.add(i);
  }
  if(starts!=1||resumes!=1)throw new IllegalArgumentException("Unreviewed buffering threshold count");
  // No mutation until every original contract, option and insertion site has passed.
  for(int at:indexes){
   Instruction ins=instructions.get(at);int register=((OneRegisterInstruction)ins).getRegisterA();
   int value=((WideLiteralInstruction)ins).getWideLiteral()==2500?startMs:resumeMs;
   String opcode=ins.getOpcode()==Opcode.CONST_WIDE_16?"const-wide/16":"const/16";
   InstructionExtensions.INSTANCE.replaceInstruction(method,at,opcode+" v"+register+", "+value);
  }
 }
}
