package cricarena.utils;

import cricarena.dsa.*;
import cricarena.models.*;
import java.util.*;

/** In-memory DSA structures loaded from the PHP/MySQL database. */
public class TournamentData {
    public static final TeamArray teams=new TeamArray();
    public static final MatchLinkedList matches=new MatchLinkedList();
    public static final MatchStack resultHistory=new MatchStack();
    public static final MatchQueue upcoming=new MatchQueue();

    public static void loadFromDatabase(Map<String,Object> data) {
        teams.clear(); matches.clear(); upcoming.clear(); resultHistory.clear();
        Object teamData=data.get("teams");
        if(teamData instanceof List) for(Object item:(List<?>)teamData) if(item instanceof Map) {
            Map<?,?> row=(Map<?,?>)item;
            teams.load(new Team(number(row.get("id")),str(row.get("name")),str(row.get("captain")),str(row.get("country"))));
        }
        Object matchData=data.get("matches");
        if(matchData instanceof List) for(Object item:(List<?>)matchData) if(item instanceof Map) {
            Map<?,?> row=(Map<?,?>)item;
            Team a=teams.find(str(row.get("team_a"))), b=teams.find(str(row.get("team_b")));
            if(a==null||b==null) continue;
            Match match=new Match(number(row.get("id")),a,b,str(row.get("match_date")),str(row.get("match_time")));
            boolean completed="Completed".equalsIgnoreCase(str(row.get("status")));
            match.loadResult(number(row.get("score_a")),number(row.get("score_b")),str(row.get("winner")),completed);
            matches.load(match);
            if(!completed) upcoming.load(match);
        }
        Object history=data.get("undo_history");
        if(history instanceof List) for(Object item:(List<?>)history) if(item instanceof Map) {
            Map<?,?> row=(Map<?,?>)item;
            Match saved=matches.find(number(row.get("match_id")));
            if(saved!=null) resultHistory.load(saved);
        }
    }
    public static Match findMatch(int id){return matches.find(id);}
    public static int number(Object value){if(value instanceof Number)return ((Number)value).intValue();try{return Integer.parseInt(String.valueOf(value));}catch(Exception e){return 0;}}
    private static String str(Object value){return value==null?"":String.valueOf(value);}
}
