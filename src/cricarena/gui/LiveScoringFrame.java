package cricarena.gui;

import cricarena.models.Match;
import cricarena.services.ApiClient;
import cricarena.utils.TournamentData;
import cricarena.utils.DsaActivityMonitor;
import java.awt.*;
import java.util.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 * Beginner-friendly ball-by-ball scoring screen.
 * Playing XI and ball-by-ball details are kept for the current scoring session;
 * the final team score is saved through the existing PHP/MySQL result API.
 */
public class LiveScoringFrame extends JFrame {
    private final String token;
    private JComboBox<Match> matchBox;
    private JSpinner oversBox;
    private JTextField teamAPlayers, teamBPlayers;
    private JComboBox<String> striker, nonStriker, bowler;
    private JLabel scoreLabel, overLabel, statusLabel;
    private DefaultTableModel battingModel, bowlingModel, ballModel;
    private final LinkedHashMap<String, Bat> batters = new LinkedHashMap<>();
    private final LinkedHashMap<String, Bowl> bowlers = new LinkedHashMap<>();
    private final ArrayList<Ball> history = new ArrayList<>();
    private int total, wickets, legalBalls, maxOvers;
    private String battingTeam, bowlingTeam;
    private boolean started;

    public LiveScoringFrame(String token) {
        this.token = token;
        setTitle("CricArena - Live Match Scoring");
        setSize(1100, 720); setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10,10));
        add(buildSetup(), BorderLayout.NORTH);
        add(buildScoreArea(), BorderLayout.CENTER);
        refreshScore();
    }

    private JPanel buildSetup() {
        JPanel p = card(); p.setLayout(new GridLayout(3, 4, 8, 8));
        matchBox = new JComboBox<>();
        Match m = TournamentData.matches.getHead();
        while (m != null) { if (!m.isCompleted()) matchBox.addItem(m); m=m.getNext(); }
        matchBox.setRenderer((list,value,index,selected,focus)->new JLabel(value==null?"Select match":value.getTeamA().getName()+" vs "+value.getTeamB().getName()));
        oversBox = new JSpinner(new SpinnerNumberModel(10,1,50,1));
        teamAPlayers = new JTextField(); teamBPlayers = new JTextField();
        p.add(new JLabel("Scheduled Match")); p.add(matchBox);
        p.add(new JLabel("Custom Overs")); p.add(oversBox);
        p.add(new JLabel("Team A Playing XI (11 names, comma separated)")); p.add(teamAPlayers);
        p.add(new JLabel("Team B Playing XI (11 names, comma separated)")); p.add(teamBPlayers);
        JButton start = button("Start Live Match"); start.addActionListener(e->startMatch());
        p.add(start);
        statusLabel = new JLabel("Select match, enter custom overs and both Playing XIs.");
        p.add(statusLabel);
        return p;
    }

    private JPanel buildScoreArea() {
        JPanel root = new JPanel(new BorderLayout(8,8)); root.setBackground(new Color(242,246,243));
        JPanel top = card(); top.setLayout(new GridLayout(2,1));
        scoreLabel = new JLabel("0/0",SwingConstants.CENTER); scoreLabel.setFont(new Font("Segoe UI",Font.BOLD,34));
        overLabel = new JLabel("Overs: 0.0",SwingConstants.CENTER); top.add(scoreLabel); top.add(overLabel);
        root.add(top,BorderLayout.NORTH);
        JPanel center = new JPanel(new GridLayout(1,2,8,8)); center.setOpaque(false);
        battingModel = model("Batter","Runs","Balls","4s","6s","Strike Rate");
        bowlingModel = model("Bowler","Overs","Runs","Wickets","Economy");
        JPanel bat = card(); bat.add(new JLabel("Batting Scorecard"),BorderLayout.NORTH); bat.add(new JScrollPane(new JTable(battingModel)));
        JPanel bowl = card(); bowl.add(new JLabel("Bowling Scorecard"),BorderLayout.NORTH); bowl.add(new JScrollPane(new JTable(bowlingModel)));
        center.add(bat); center.add(bowl); root.add(center,BorderLayout.CENTER);
        JPanel bottom = card(); bottom.setLayout(new BorderLayout(5,5));
        JPanel selectors = new JPanel(new GridLayout(1,6,5,5)); selectors.setOpaque(false);
        striker = new JComboBox<>(); nonStriker = new JComboBox<>(); bowler = new JComboBox<>();
        selectors.add(new JLabel("Striker")); selectors.add(striker); selectors.add(new JLabel("Non-striker")); selectors.add(nonStriker); selectors.add(new JLabel("Bowler")); selectors.add(bowler);
        bottom.add(selectors,BorderLayout.NORTH);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER,6,5)); actions.setOpaque(false);
        for (int runs:new int[]{0,1,2,3,4,6}) { final int r=runs; JButton b=button(String.valueOf(r)); b.addActionListener(e->record(r,true,false)); actions.add(b); }
        JButton wide=button("Wide"); wide.addActionListener(e->record(1,false,false)); actions.add(wide);
        JButton nb=button("No Ball"); nb.addActionListener(e->record(1,false,false)); actions.add(nb);
        JButton wicket=button("Wicket"); wicket.addActionListener(e->record(0,true,true)); actions.add(wicket);
        JButton undo=button("Undo Ball"); undo.addActionListener(e->undo()); actions.add(undo);
        JButton finish=button("Finish & Save Result"); finish.addActionListener(e->finishMatch()); actions.add(finish);
        bottom.add(actions,BorderLayout.CENTER);
        ballModel=model("Ball","Event","Runs","Score"); JTable ballTable=new JTable(ballModel); ballTable.setRowHeight(23);
        bottom.add(new JScrollPane(ballTable),BorderLayout.SOUTH);
        root.add(bottom,BorderLayout.SOUTH); return root;
    }

    private void startMatch() {
        Match m=(Match)matchBox.getSelectedItem();
        if(m==null){message("Schedule a match first.");return;}
        String[] a=names(teamAPlayers.getText()), b=names(teamBPlayers.getText());
        if(a.length!=11||b.length!=11){message("Enter exactly 11 unique player names for each team, separated by commas.");return;}
        maxOvers=(Integer)oversBox.getValue(); battingTeam=m.getTeamA().getName(); bowlingTeam=m.getTeamB().getName();
        batters.clear(); bowlers.clear(); history.clear(); total=0; wickets=0; legalBalls=0;
        for(String n:a)batters.put(n,new Bat()); for(String n:b)bowlers.put(n,new Bowl());
        striker.removeAllItems();nonStriker.removeAllItems();bowler.removeAllItems();
        for(String n:batters.keySet()){striker.addItem(n);nonStriker.addItem(n);}
        if(nonStriker.getItemCount()>1)nonStriker.setSelectedIndex(1);
        for(String n:bowlers.keySet())bowler.addItem(n);
        started=true; statusLabel.setText(battingTeam+" batting | "+bowlingTeam+" bowling");
        DsaActivityMonitor.log("LIVE MATCH","LiveScoringFrame","startMatch()","Live match started",maxOvers+" overs; 11 players selected for each team.");
        refreshScore();
    }

    private void record(int runs,boolean legal,boolean out) {
        if(!started){message("Start the match and select Playing XI first.");return;}
        if(legalBalls>=maxOvers*6){message("Innings overs completed.");return;}
        String batter=(String)striker.getSelectedItem(), bowl=(String)bowler.getSelectedItem();
        if(batter==null||bowl==null){message("Select striker and bowler.");return;}
        Ball event=new Ball(runs,legal,out,batter,bowl,(String)nonStriker.getSelectedItem(),total,wickets,legalBalls);
        history.add(event); total+=runs; Bat bat=batters.get(batter); bat.runs+=runs; if(legal)bat.balls++; if(runs==4)bat.fours++;if(runs==6)bat.sixes++;
        Bowl bw=bowlers.get(bowl);bw.runs+=runs;if(out){wickets++;bw.wickets++;}if(legal){legalBalls++;bw.balls++;}
        if(legal && runs%2==1)swapStrike();
        if(legalBalls>0 && legalBalls%6==0)swapStrike();
        if(out){striker.setSelectedItem(event.nonStriker); }
        ballModel.addRow(new Object[]{oversText(),out?"Wicket":(legal?runs+" run(s)":"Extra"),runs,total+"/"+wickets});
        DsaActivityMonitor.log("LIVE SCORING","LiveScoringFrame","record()","Ball recorded",batter+" scored "+runs+"; legal="+legal+"; wickets="+wickets);
        refreshScore();
    }

    private void undo() {
        if(history.isEmpty()){message("No ball to undo.");return;}
        Ball b=history.remove(history.size()-1);
        // Recalculate player and team figures from the remaining ball history.
        replayHistory();
        if(ballModel.getRowCount()>0)ballModel.removeRow(ballModel.getRowCount()-1);
        DsaActivityMonitor.log("STACK","LiveScoringFrame","undo()","Last ball undone","Restored score to "+total+"/"+wickets);
        refreshScore();
    }

    private void replayHistory() {
        // The batting and bowling maps retain all selected players; clear their figures.
        for(Bat b:batters.values()){b.runs=b.balls=b.fours=b.sixes=0;}
        for(Bowl b:bowlers.values()){b.runs=b.balls=b.wickets=0;}
        total=0;wickets=0;legalBalls=0;
        for(Ball e:history){Bat b=batters.get(e.batter);Bowl bw=bowlers.get(e.bowler);if(b!=null){b.runs+=e.runs;if(e.legal)b.balls++;if(e.runs==4)b.fours++;if(e.runs==6)b.sixes++;}if(bw!=null){bw.runs+=e.runs;if(e.out)bw.wickets++;if(e.legal)bw.balls++;}total+=e.runs;if(e.out)wickets++;if(e.legal)legalBalls++;}
    }

    private void finishMatch() {
        Match m=(Match)matchBox.getSelectedItem();if(!started||m==null){message("No live match is running.");return;}
        int other=0;String s=JOptionPane.showInputDialog(this,"Enter "+bowlingTeam+"'s final score (runs):","Second innings result",JOptionPane.QUESTION_MESSAGE);
        try{other=Integer.parseInt(s);if(other<0)throw new NumberFormatException();}catch(Exception ex){message("Enter a valid second-team score.");return;}
        int a=battingTeam.equals(m.getTeamA().getName())?total:other;int b=battingTeam.equals(m.getTeamA().getName())?other:total;
        try{Map<String,Object> req=ApiClient.request("save_result",token);req.put("match_id",m.getId());req.put("score_a",a);req.put("score_b",b);Map<String,Object> res=ApiClient.send(req);if(!ApiClient.success(res)){message(ApiClient.message(res));return;}m.setResult(a,b);started=false;DsaActivityMonitor.log("MATCH RESULT","LiveScoringFrame","finishMatch()","Final result saved",m.getWinner()+" | "+a+" - "+b);JOptionPane.showMessageDialog(this,"Result saved: "+m.getWinner()+" ("+a+" - "+b+")");dispose();}
        catch(Exception ex){message("Could not save result: "+ex.getMessage());}
    }

    private void refreshScore() {
        scoreLabel.setText(battingTeam==null?"0/0":battingTeam+"  "+total+"/"+wickets);
        overLabel.setText("Overs: "+oversText()+" / "+maxOvers);
        if(battingModel==null)return;battingModel.setRowCount(0);
        for(Map.Entry<String,Bat> e:batters.entrySet()){Bat b=e.getValue();double sr=b.balls==0?0:(100.0*b.runs/b.balls);battingModel.addRow(new Object[]{e.getKey(),b.runs,b.balls,b.fours,b.sixes,String.format(Locale.US,"%.2f",sr)});}
        bowlingModel.setRowCount(0);for(Map.Entry<String,Bowl> e:bowlers.entrySet()){Bowl b=e.getValue();double ov=b.balls/6.0,eco=ov==0?0:b.runs/ov;bowlingModel.addRow(new Object[]{e.getKey(),(b.balls/6)+"."+(b.balls%6),b.runs,b.wickets,String.format(Locale.US,"%.2f",eco)});}
    }
    private String oversText(){return (legalBalls/6)+"."+(legalBalls%6);}
    private void swapStrike(){if(striker.getItemCount()<2)return;Object a=striker.getSelectedItem(),b=nonStriker.getSelectedItem();striker.setSelectedItem(b);nonStriker.setSelectedItem(a);}
    private String[] names(String text){String[] raw=text.split(",");ArrayList<String> out=new ArrayList<>();for(String n:raw){String v=n.trim();if(!v.isEmpty()&&!out.contains(v))out.add(v);}return out.toArray(new String[0]);}
    private DefaultTableModel model(String... cols){return new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};}
    private JPanel card(){JPanel p=new JPanel(new BorderLayout(8,8));p.setBackground(Color.WHITE);p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(210,220,213),1,true),BorderFactory.createEmptyBorder(10,12,10,12)));return p;}
    private JButton button(String text){JButton b=new JButton(text);b.setBackground(new Color(0,112,55));b.setForeground(Color.WHITE);b.setFocusPainted(false);return b;}
    private void message(String text){JOptionPane.showMessageDialog(this,text,"CricArena Live Scoring",JOptionPane.INFORMATION_MESSAGE);}
    private static class Bat{int runs,balls,fours,sixes;}
    private static class Bowl{int runs,balls,wickets;}
    private static class Ball{int runs;boolean legal,out;String batter,bowler,nonStriker;int oldScore,oldWickets,oldBalls;Ball(int r,boolean l,boolean o,String ba,String bo,String ns,int s,int w,int b){runs=r;legal=l;out=o;batter=ba;bowler=bo;nonStriker=ns;oldScore=s;oldWickets=w;oldBalls=b;}}
}
