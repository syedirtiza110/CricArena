package cricarena.dsa;

import cricarena.models.Match;
import cricarena.utils.DsaActivityMonitor;

/** Singly linked list that stores all tournament matches. */
public class MatchLinkedList {
    private Match head;
    private int count;
    public void add(Match match) {
        if(match==null)return;
        match.setNext(null);
        if(head==null) head=match;
        else { Match current=head; while(current.getNext()!=null) current=current.getNext(); current.setNext(match); }
        count++;
        DsaActivityMonitor.log("LINKED LIST","MatchLinkedList","add()","Match node inserted","Match ID "+match.getId()+" added at tail; traversal used to find last node");
    }
    public void load(Match match) { if(match==null)return; match.setNext(null); if(head==null)head=match;else{Match c=head;while(c.getNext()!=null)c=c.getNext();c.setNext(match);}count++; }
    public Match find(int id) { Match c=head; while(c!=null){if(c.getId()==id)return c;c=c.getNext();}return null; }
    public Match search(int id) { Match m=find(id); DsaActivityMonitor.log("LINKED LIST SEARCH","MatchLinkedList","find()","Match searched","ID "+id+" | Result: "+(m==null?"Not found":"Found")); return m; }
    public boolean remove(int id) {
        if(head==null)return false;
        if(head.getId()==id){head=head.getNext();count--;DsaActivityMonitor.log("LINKED LIST","MatchLinkedList","remove()","Match node deleted","Removed head node with ID "+id);return true;}
        Match c=head; while(c.getNext()!=null){if(c.getNext().getId()==id){c.setNext(c.getNext().getNext());count--;DsaActivityMonitor.log("LINKED LIST","MatchLinkedList","remove()","Match node deleted","Removed node with ID "+id);return true;}c=c.getNext();}
        return false;
    }
    public Match getHead(){return head;}
    public int size(){return count;}
    public void clear(){head=null;count=0;}
}
