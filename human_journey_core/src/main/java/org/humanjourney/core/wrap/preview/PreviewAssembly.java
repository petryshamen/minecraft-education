package org.humanjourney.core.wrap.preview;
import java.io.*;import java.util.*;
/** Exactly one bounded, strictly ordered native packet per client. Old epochs are rejected by caller. */
public final class PreviewAssembly{
 private long transfer=-1;private int next,total;private ByteArrayOutputStream bytes;
 public byte[] accept(long id,int index,int count,int length,byte[] data){
  if(length<1||length>PreviewPolicy.MAX_PACKET||count!=(length+PreviewPolicy.SLICE-1)/PreviewPolicy.SLICE||index<0||index>=count||data.length!=Math.min(PreviewPolicy.SLICE,length-index*PreviewPolicy.SLICE))throw new IllegalArgumentException("invalid preview fragment bounds");
  if(index==0){transfer=id;next=0;total=length;bytes=new ByteArrayOutputStream(length);}
  if(bytes==null||transfer!=id||index!=next||total!=length)throw new IllegalArgumentException("out-of-order preview fragment");
  bytes.writeBytes(data);next++;
  if(next<count)return null;
  byte[] result=bytes.toByteArray();clear();return result;
 }
 public int retained(){return bytes==null?0:bytes.size();}
 public void clear(){bytes=null;transfer=-1;next=total=0;}
}
