package com.portfolio.warranty.security;

import java.time.Clock;
import java.util.HashMap;
import java.util.Map;

/** Bounded, synchronized, per-process fixed-window limiter. */
public class RequestBudget {
 private record Window(long start,int count){}
 private final Map<String,Window> windows=new HashMap<>();
 private final int limit;
 private final long seconds;
 private final Clock clock;
 public RequestBudget(int limit,long seconds){this(limit,seconds,Clock.systemUTC());}
 RequestBudget(int limit,long seconds,Clock clock){if(limit<1||seconds<1)throw new IllegalArgumentException("Invalid limit");this.limit=limit;this.seconds=seconds;this.clock=clock;}
 public synchronized boolean allow(String key){
   long now=clock.instant().getEpochSecond();
   windows.entrySet().removeIf(e->now-e.getValue().start()>=seconds);
   Window w=windows.get(key);
   if(w==null){if(windows.size()>=10000)return false;windows.put(key,new Window(now,1));return true;}
   if(w.count()>=limit)return false;
   windows.put(key,new Window(w.start(),w.count()+1));return true;
 }
}
