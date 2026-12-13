package dev.maxmod;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/** Bounded, server-clocked per-incarnation target history; no damage or entity references. */
final class HeianChain {
    static final int WINDOW=300, SHRINE_WINDOW=100, LIMIT=128;
    enum Cut { NONE, CLEAVE, DISMANTLE }
    private record Mark(long cleaveUntil,long dismantleUntil,long shrineUntil,Cut last) {
        static final Mark EMPTY=new Mark(0,0,0,Cut.NONE);
        Cut recent(long now){
            return switch(last){
                case CLEAVE -> cleaveUntil>now?last:Cut.NONE;
                case DISMANTLE -> dismantleUntil>now?last:Cut.NONE;
                default -> Cut.NONE;
            };
        }
        boolean empty(long now){return cleaveUntil<=now&&dismantleUntil<=now&&shrineUntil<=now;}
    }
    private final LinkedHashMap<UUID,Mark> marks=new LinkedHashMap<>();
    private Mark get(UUID id){return marks.getOrDefault(id,Mark.EMPTY);}
    void prune(long now){marks.values().removeIf(m->m.empty(now));}
    private void put(UUID id,Mark m,long now){
        prune(now);
        marks.remove(id);
        if(!m.empty(now))marks.put(id,m);
        while(marks.size()>LIMIT)marks.remove(marks.keySet().iterator().next());
    }
    float cleavePower(UUID id,long now){return get(id).recent(now)==Cut.DISMANTLE?1.2f:1;}
    float dismantlePower(UUID id,long now){
        Mark m=get(id);
        return Math.min(1.30f,(m.recent(now)==Cut.CLEAVE?1.2f:1f)*(m.shrineUntil>now?1.15f:1f));
    }
    void cleave(UUID id,long now){
        Mark m=get(id);put(id,new Mark(now+WINDOW,m.dismantleUntil,m.shrineUntil,Cut.CLEAVE),now);
    }
    void dismantle(UUID id,long now){
        Mark m=get(id);put(id,new Mark(m.cleaveUntil,now+WINDOW,0,Cut.DISMANTLE),now);
    }
    void shrine(UUID id,long now){
        Mark m=get(id);put(id,new Mark(m.cleaveUntil,m.dismantleUntil,now+SHRINE_WINDOW,m.last),now);
    }
    /** Reserve only live qualifying marks at release, once. Unhit targets do not refund them. */
    Map<UUID,Float> reserveFurnace(long now){
        prune(now);
        Map<UUID,Float> reserved=new LinkedHashMap<>();
        for(var entry:marks.entrySet()){
            Mark m=entry.getValue();
            boolean pair=m.cleaveUntil>now&&m.dismantleUntil>now, shrine=m.shrineUntil>now;
            if(!pair&&!shrine)continue;
            reserved.put(entry.getKey(),Math.min(1.35f,(pair?1.25f:1f)*(shrine?1.15f:1f)));
            entry.setValue(new Mark(pair?0:m.cleaveUntil,pair?0:m.dismantleUntil,0,pair?Cut.NONE:m.last));
        }
        prune(now);
        return Map.copyOf(reserved);
    }
    int size(){return marks.size();}
}
