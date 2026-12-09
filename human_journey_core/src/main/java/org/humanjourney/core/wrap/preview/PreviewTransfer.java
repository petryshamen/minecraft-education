package org.humanjourney.core.wrap.preview;
/** One immutable snapshot, bounded same-ID retries; caller owns session/epoch validation. */
public final class PreviewTransfer{
 public static final int ACK_WAIT=200,MAX_RETRIES=2,MAX_LIFETIME=1200;
 public enum Decision{WAIT,RETRY,ABANDON}
 public final long id,created;public final int count;public int index,retries,received;public long sentAt=-1,progressAt=-1,firstSentAt=-1;
 public PreviewTransfer(long id,int bytes,long now){if(id<1||bytes<1||bytes>PreviewPolicy.MAX_PACKET)throw new IllegalArgumentException();this.id=id;created=now;count=(bytes+PreviewPolicy.SLICE-1)/PreviewPolicy.SLICE;}
 public int next(long now){if(index>=count)throw new IllegalStateException("already dispatched");int n=index++;if(index==count){sentAt=now;if(firstSentAt<0)firstSentAt=now;}return n;}
 public void progress(long transfer,int fragments,long now){if(transfer==id&&fragments>received&&fragments<=count){received=fragments;progressAt=now;}}
 public boolean accepts(long transfer){return transfer==id&&index==count;}
 public Decision poll(long now){
  if(index<count)return Decision.WAIT;
  if((firstSentAt<0||now-firstSentAt<MAX_LIFETIME)&&now-Math.max(sentAt,progressAt)<ACK_WAIT)return Decision.WAIT;
  if(retries<MAX_RETRIES&&(firstSentAt<0||now-firstSentAt<MAX_LIFETIME)){retries++;index=0;sentAt=-1;return Decision.RETRY;}
  return Decision.ABANDON;
 }
 public boolean rewind(long now){if(retries>=MAX_RETRIES||firstSentAt>=0&&now-firstSentAt>=MAX_LIFETIME)return false;retries++;index=0;sentAt=-1;return true;}
 public String stage(){return index<count?"SERVER_DISPATCH":received==0?"TRANSPORT_OR_CLIENT_QUEUE_UNOBSERVED":received<count?"CLIENT_RECEIVING":"CLIENT_DECODE_OR_ACK_PENDING";}
}
