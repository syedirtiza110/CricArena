package cricarena.models;

public class Match {
    private int id;
    private Team teamA,teamB;
    private String date,time,winner;
    private int scoreA,scoreB;
    private boolean completed;
    private Match next;
    public Match(int id,Team teamA,Team teamB,String date,String time){this.id=id;this.teamA=teamA;this.teamB=teamB;this.date=date;this.time=time;winner="Pending";}
    public int getId(){return id;} public Team getTeamA(){return teamA;} public Team getTeamB(){return teamB;}
    public String getDate(){return date;} public String getTime(){return time;} public int getScoreA(){return scoreA;} public int getScoreB(){return scoreB;}
    public String getWinner(){return winner;} public boolean isCompleted(){return completed;} public Match getNext(){return next;} public void setNext(Match next){this.next=next;}
    public void setResult(int a,int b){scoreA=a;scoreB=b;completed=true;winner=a>b?teamA.getName():b>a?teamB.getName():"Tie";}
    public void loadResult(int a,int b,String winner,boolean completed){scoreA=a;scoreB=b;this.winner=winner;this.completed=completed;}
    public void undoResult(){scoreA=0;scoreB=0;completed=false;winner="Pending";}
}
