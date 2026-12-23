package cricarena.dsa;

import cricarena.models.Match;
import cricarena.utils.DsaActivityMonitor;

/** Circular array queue for upcoming matches (FIFO). */
public class MatchQueue {
    private final Match[] items=new Match[500];
    private int front=0,rear=0,count=0;
    public boolean enqueue(Match match){if(match==null||count==items.length)return false;items[rear]=match;rear=(rear+1)%items.length;count++;DsaActivityMonitor.log("QUEUE","MatchQueue","enqueue()","Upcoming match queued","Match ID "+match.getId()+" inserted at rear; FIFO size "+count);return true;}
    public void load(Match match){if(match!=null&&count<items.length){items[rear]=match;rear=(rear+1)%items.length;count++;}}
    public Match dequeue(){if(count==0)return null;Match m=items[front];items[front]=null;front=(front+1)%items.length;count--;DsaActivityMonitor.log("QUEUE","MatchQueue","dequeue()","Next match removed from queue","Match ID "+m.getId()+" removed from front; FIFO size "+count);return m;}
    public Match peek(){return count==0?null:items[front];}
    public int size(){return count;}
    public void clear(){for(int i=0;i<items.length;i++)items[i]=null;front=rear=count=0;}
}
