package cricarena.dsa;

import cricarena.models.Team;
import cricarena.utils.DsaActivityMonitor;

/** Fixed-size custom array for registered teams. */
public class TeamArray {
    private final Team[] teams = new Team[500];
    private int count;
    public boolean add(Team team) {
        if(team==null || count==teams.length || find(team.getName())!=null) return false;
        teams[count]=team;
        DsaActivityMonitor.log("ARRAY","TeamArray","add()","Team inserted",team.getName()+" at index "+count);
        count++; return true;
    }
    /** Loads data from MySQL without reporting it as a new user operation. */
    public void load(Team team) { if(team!=null && count<teams.length && find(team.getName())==null) teams[count++]=team; }
    public Team find(String name) { for(int i=0;i<count;i++) if(teams[i].getName().equalsIgnoreCase(name)) return teams[i]; return null; }
    public Team search(String name) {
        Team result=find(name);
        DsaActivityMonitor.log("LINEAR SEARCH","TeamArray","search()","Team searched",name+" | Result: "+(result==null?"Not found":"Found"));
        return result;
    }
    public Team get(int index) { return index>=0 && index<count?teams[index]:null; }
    public int size() { return count; }
    public void clear() { for(int i=0;i<count;i++) teams[i]=null; count=0; }
    public boolean remove(String name) {
        for(int i=0;i<count;i++) if(teams[i].getName().equalsIgnoreCase(name)) {
            for(int j=i;j<count-1;j++) teams[j]=teams[j+1]; teams[--count]=null;
            DsaActivityMonitor.log("ARRAY","TeamArray","remove()","Team deleted",name+" | Shifted array elements left from index "+i);
            return true;
        }
        return false;
    }
}
