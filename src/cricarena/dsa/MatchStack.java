package cricarena.dsa;

import cricarena.models.Match;
import cricarena.utils.DsaActivityMonitor;

/** Array-based LIFO stack for undoing the latest saved match results. */
public class MatchStack {
    private final Match[] items=new Match[500];
    private int top=-1;
    public boolean push(Match match){if(match==null||top==items.length-1)return false;items[++top]=match;DsaActivityMonitor.log("STACK","MatchStack","push()","Result pushed onto stack","Match ID "+match.getId()+" stored at top index "+top);return true;}
    /** Restores the stack from persisted undo records without logging new pushes. */
    public void load(Match match){if(match!=null&&top<items.length-1)items[++top]=match;}
    public Match pop(){if(top<0)return null;Match m=items[top];items[top--]=null;DsaActivityMonitor.log("STACK","MatchStack","pop()","Latest result popped from stack","Match ID "+m.getId()+" removed; new top index "+top);return m;}
    public Match peek(){return top<0?null:items[top];}
    public int size(){return top+1;}
    public void clear(){for(int i=0;i<=top;i++)items[i]=null;top=-1;}
}
