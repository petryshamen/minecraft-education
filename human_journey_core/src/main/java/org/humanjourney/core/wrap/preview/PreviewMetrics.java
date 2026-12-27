package org.humanjourney.core.wrap.preview;
import java.util.*;
/** Bounded monotonic phase samples. Not a profiler and not a claim of visible pixels. */
public final class PreviewMetrics{
 public enum Phase{DISK_DFU,VALIDATION,PROOF,PREVIEW_QUEUE,COMPLETION_QUEUE,COMPLETION_PROOF,NATIVE,SNAPSHOT,EQUIVALENCE,DISPATCH_ACK,CLIENT_QUEUE,DECODE,INSTALL,MESH_LATENCY,MESH_COMPILE,MESH_INSTALL,PREVIEW_TICK,FRAME}
 public record Sample(long count,double mean_ms,double max_ms){}
 private static final class Counter{long count,total,max;}
 private static final EnumMap<Phase,Counter> values=new EnumMap<>(Phase.class);
 public static synchronized void add(Phase phase,long nanos){if(nanos<0)return;var v=values.computeIfAbsent(phase,p->new Counter());v.count++;v.total+=nanos;v.max=Math.max(v.max,nanos);}
 public static void elapsed(Phase phase,long start){add(phase,System.nanoTime()-start);}
 public static synchronized Map<String,Sample> snapshot(){var out=new TreeMap<String,Sample>();values.forEach((p,v)->out.put(p.name().toLowerCase(Locale.ROOT),new Sample(v.count,v.total/1000000.0/v.count,v.max/1000000.0)));return Collections.unmodifiableMap(out);}
 public static synchronized double meanMillis(Phase p,double fallback){var v=values.get(p);return v==null?fallback:v.total/1000000.0/v.count;}
 public static synchronized String clientSummary(){var b=new StringBuilder("mean/max ms:");for(var p:List.of(Phase.CLIENT_QUEUE,Phase.DECODE,Phase.INSTALL,Phase.MESH_COMPILE,Phase.MESH_INSTALL,Phase.MESH_LATENCY)){var v=values.get(p);if(v!=null)b.append(' ').append(p.name().toLowerCase(Locale.ROOT)).append('=').append(String.format(Locale.ROOT,"%.1f/%.1f",v.total/1000000.0/v.count,v.max/1000000.0));}return b.toString();}
 public static synchronized void clear(){values.clear();}
 private PreviewMetrics(){}
}
