package cricarena.gui;

import cricarena.dsa.*;
import cricarena.models.*;
import cricarena.services.ApiClient;
import cricarena.utils.*;
import java.awt.*;
import java.text.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;

/** Main CricArena application. The database is the permanent source of tournament data. */
public class DashboardFrame extends JFrame {
    private final String token, userName;
    private final CardLayout cardLayout=new CardLayout();
    private final JPanel pages=new JPanel(cardLayout);
    private final Map<String,JButton> navButtons=new LinkedHashMap<>();
    private DefaultTableModel teamModel,matchModel,recentModel,resultModel,pointsModel,winnerModel;
    private JComboBox<TeamChoice> teamA,teamB;
    private JComboBox<MatchChoice> resultMatch;
    private JTextField teamName,captain,matchDate,matchTime,searchField,scoreA,scoreB;
    private JComboBox<String> country;
    private JTable teamTable,matchTable,resultsTable,pointsTable;
    private JLabel totalTeamsValue,totalMatchesValue,completedValue,winnerValue;
    private JTextArea upcomingText,activityText;
    private final ArrayList<String> activities=new ArrayList<>();
    private java.util.function.Consumer<String> activityListener;

    public DashboardFrame(String token,String userName){
        this.token=token;this.userName=userName;
        setTitle("CricArena - Dashboard");setSize(1200,750);setMinimumSize(new Dimension(1050,680));setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);setLocationRelativeTo(null);setLayout(new BorderLayout());
        add(createHeader(),BorderLayout.NORTH);
        JPanel workspace=new JPanel(new BorderLayout());workspace.setBackground(AppColors.BACKGROUND);workspace.add(createSidebar(),BorderLayout.WEST);
        pages.add(dashboardPage(),"Dashboard");pages.add(teamRegistrationPage(),"Team Registration");pages.add(teamsPage(),"Teams");pages.add(schedulePage(),"Matches");pages.add(resultsPage(),"Results");pages.add(pointsPage(),"Points Table");pages.add(winnerPage(),"Winner");
        workspace.add(pages,BorderLayout.CENTER);add(workspace,BorderLayout.CENTER);
        activityListener=message->{SwingUtilities.invokeLater(()->addActivity(message));};DsaActivityMonitor.addListener(activityListener);
        loadData(false);
        addWindowListener(new java.awt.event.WindowAdapter(){@Override public void windowClosed(java.awt.event.WindowEvent e){DsaActivityMonitor.removeListener(activityListener);}});
    }

    private JPanel createSidebar(){
        JPanel side=new JPanel(new BorderLayout());side.setPreferredSize(new Dimension(205,680));side.setBackground(AppColors.DARK_GREEN);
        JPanel nav=new JPanel();nav.setBackground(AppColors.DARK_GREEN);nav.setBorder(new EmptyBorder(18,9,8,9));nav.setLayout(new BoxLayout(nav,BoxLayout.Y_AXIS));
        addNav(nav,"Dashboard","⌂");addNav(nav,"Teams","♟");addNav(nav,"Matches","▦");addNav(nav,"Live Scoring","●");addNav(nav,"Results","▣");addNav(nav,"Points Table","🏆");addNav(nav,"Winner","👑");
        side.add(nav,BorderLayout.CENTER);
        JButton logout=new JButton("⏻  Logout");styleNav(logout,false);logout.addActionListener(e->logout());JPanel bottom=new JPanel(new BorderLayout());bottom.setBackground(AppColors.DARK_GREEN);bottom.setBorder(new EmptyBorder(12,10,20,10));bottom.add(logout);side.add(bottom,BorderLayout.SOUTH);return side;
    }
    private void addNav(JPanel nav,String name,String icon){JButton b=new JButton(icon+"   "+name);styleNav(b,name.equals("Dashboard"));navButtons.put(name,b);b.addActionListener(e->{if(name.equals("Live Scoring")){new LiveScoringFrame(token).setVisible(true);}else{showPage(name);}});nav.add(b);nav.add(Box.createVerticalStrut(7));}
    private void styleNav(JButton b,boolean active){b.setFont(AppFonts.BUTTON);b.setHorizontalAlignment(SwingConstants.LEFT);b.setForeground(active?AppColors.DARK_GREEN:Color.WHITE);b.setBackground(active?AppColors.GOLD:AppColors.DARK_GREEN);b.setMaximumSize(new Dimension(190,45));b.setPreferredSize(new Dimension(190,45));b.setBorder(new EmptyBorder(8,12,8,5));b.setFocusPainted(false);b.setOpaque(true);b.setBorderPainted(false);b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));}
    private JPanel createHeader(){
        JPanel h=new HeaderBanner();h.setLayout(new BorderLayout());h.setBorder(new EmptyBorder(8,20,8,24));h.setPreferredSize(new Dimension(1200,70));
        JPanel brand=new JPanel(new FlowLayout(FlowLayout.LEFT,10,0));brand.setOpaque(false);brand.add(imageLabel("cricarena_ball_logo.png",46,46));JLabel logoText=new JLabel("CricArena");logoText.setForeground(Color.WHITE);logoText.setFont(new Font("Segoe UI",Font.BOLD,28));brand.add(logoText);h.add(brand,BorderLayout.WEST);
        JLabel welcome=new JLabel("Welcome, "+userName+"   👤");welcome.setFont(AppFonts.BUTTON);welcome.setForeground(Color.WHITE);h.add(welcome,BorderLayout.EAST);return h;
    }
    private void showPage(String name){String key=name.equals("Tournament Winner")?"Winner":name;String active=key.equals("Team Registration")?"Teams":key;for(Map.Entry<String,JButton> entry:navButtons.entrySet())styleNav(entry.getValue(),entry.getKey().equals(active));cardLayout.show(pages,key);loadData(false);}
    private JPanel page(String title){JPanel p=new JPanel(new BorderLayout(12,12));p.setBackground(AppColors.BACKGROUND);p.setBorder(new EmptyBorder(18,20,18,20));JLabel t=new JLabel(title);t.setFont(new Font("Segoe UI",Font.BOLD,25));t.setForeground(AppColors.DARK_GREEN);p.add(t,BorderLayout.NORTH);return p;}
    private JPanel whiteCard(){JPanel p=new JPanel(new BorderLayout(8,8));p.setBackground(Color.WHITE);p.setBorder(new CompoundBorder(new LineBorder(new Color(215,224,217),1,true),new EmptyBorder(13,14,13,14)));return p;}
    private JButton greenButton(String text){JButton b=new JButton(text);b.setFont(AppFonts.BUTTON);b.setForeground(Color.WHITE);b.setBackground(AppColors.PRIMARY_GREEN);b.setFocusPainted(false);b.setBorder(new EmptyBorder(9,16,9,16));b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));return b;}
    private JButton grayButton(String text){JButton b=new JButton(text);b.setFont(AppFonts.BUTTON);b.setForeground(AppColors.TEXT_DARK);b.setBackground(new Color(226,231,235));b.setFocusPainted(false);b.setBorder(new EmptyBorder(9,16,9,16));return b;}
    private DefaultTableModel model(String...cols){return new DefaultTableModel(cols,0){@Override public boolean isCellEditable(int r,int c){return false;}};}
    private JTable table(DefaultTableModel m){JTable t=new JTable(m);t.setFont(AppFonts.REGULAR);t.setRowHeight(29);t.getTableHeader().setFont(AppFonts.BUTTON);t.getTableHeader().setBackground(new Color(236,241,238));t.setGridColor(new Color(220,226,220));t.setSelectionBackground(new Color(205,230,213));return t;}
    private JScrollPane scroll(JTable t){JScrollPane s=new JScrollPane(t);s.setBorder(new LineBorder(AppColors.BORDER));return s;}
    private JLabel imageLabel(String resource,int w,int h){java.net.URL u=getClass().getResource(resource);JLabel l=new JLabel();if(u!=null)l.setIcon(new ImageIcon(new ImageIcon(u).getImage().getScaledInstance(w,h,Image.SCALE_SMOOTH)));return l;}

    // Screen 2: Dashboard, including the live DSA activity panel.
    private JPanel dashboardPage(){
        JPanel p=page("Tournament Overview");JPanel body=new JPanel(new BorderLayout(12,12));body.setBackground(AppColors.BACKGROUND);
        JPanel stats=new JPanel(new GridLayout(1,3,12,0));stats.setBackground(AppColors.BACKGROUND);stats.add(stat("👥","Total Teams"));stats.add(stat("▦","Scheduled Matches"));stats.add(stat("🏆","Completed Matches"));
        JPanel lower=new JPanel(new GridLayout(1,2,12,0));lower.setBackground(AppColors.BACKGROUND);
        JPanel left=new JPanel(new BorderLayout(10,10));left.setBackground(AppColors.BACKGROUND);
        JLabel banner=imageLabel("dashboard_stadium_banner.png",560,165);JPanel bannerCard=whiteCard();bannerCard.setBorder(new LineBorder(AppColors.BORDER));bannerCard.add(banner,BorderLayout.CENTER);left.add(bannerCard,BorderLayout.NORTH);
        JPanel recent=whiteCard();recent.add(sectionTitle("Recent Matches"),BorderLayout.NORTH);recentModel=model("Team A","Team B","Winner","Score");JTable recentTable=table(recentModel);recent.add(scroll(recentTable));
        JPanel upcoming=whiteCard();upcoming.add(sectionTitle("Upcoming Matches"),BorderLayout.NORTH);upcomingText=new JTextArea();upcomingText.setEditable(false);upcomingText.setFont(AppFonts.REGULAR);upcomingText.setBackground(Color.WHITE);upcoming.add(new JScrollPane(upcomingText));
        JTabbedPane matchTabs=new JTabbedPane();matchTabs.addTab("Recent Matches",recent);matchTabs.addTab("Upcoming Matches",upcoming);left.add(matchTabs,BorderLayout.CENTER);
        JPanel monitor=whiteCard();monitor.add(sectionTitle("Live DSA Activity Monitor"),BorderLayout.NORTH);activityText=new JTextArea();activityText.setEditable(false);activityText.setFont(new Font("Consolas",Font.PLAIN,12));activityText.setLineWrap(true);activityText.setWrapStyleWord(true);activityText.setBackground(new Color(248,250,248));monitor.add(new JScrollPane(activityText));JLabel monitorNote=new JLabel("Actual operations are also printed in NetBeans Output.");monitorNote.setFont(AppFonts.SMALL);monitorNote.setForeground(AppColors.TEXT_GRAY);monitor.add(monitorNote,BorderLayout.SOUTH);
        lower.add(left);lower.add(monitor);body.add(stats,BorderLayout.NORTH);body.add(lower,BorderLayout.CENTER);p.add(body,BorderLayout.CENTER);return p;
    }
    private JLabel sectionTitle(String text){JLabel l=new JLabel(text);l.setFont(AppFonts.SUBTITLE);l.setForeground(AppColors.DARK_GREEN);return l;}
    private JPanel stat(String icon,String title){JPanel c=whiteCard();JLabel i=new JLabel(icon);i.setFont(new Font("Segoe UI Emoji",Font.PLAIN,29));JLabel v=new JLabel("0");if(title.equals("Total Teams"))totalTeamsValue=v;else if(title.equals("Scheduled Matches"))totalMatchesValue=v;else completedValue=v;v.setFont(new Font("Segoe UI",Font.BOLD,28));v.setForeground(AppColors.DARK_GREEN);JPanel text=new JPanel(new GridLayout(2,1));text.setOpaque(false);JLabel label=new JLabel(title);label.setFont(AppFonts.BUTTON);text.add(label);text.add(v);c.add(i,BorderLayout.WEST);c.add(text);return c;}

    // Screen 3: Team registration.
    private JPanel teamRegistrationPage(){
        JPanel p=page("Register New Team");JPanel card=whiteCard();JPanel fields=new JPanel(new GridLayout(3,2,14,16));fields.setBackground(Color.WHITE);
        teamName=styledField();captain=styledField();country=new JComboBox<>(new String[]{"Pakistan","India","Australia","England","New Zealand","South Africa","Sri Lanka","Bangladesh","Afghanistan","West Indies","Other"});country.setFont(AppFonts.REGULAR);
        addField(fields,"Team Name:",teamName);addField(fields,"Captain Name:",captain);addField(fields,"Country:",country);
        JButton add=greenButton("＋  Add Team");JButton clear=grayButton("↻  Clear");add.addActionListener(e->addTeam());clear.addActionListener(e->{teamName.setText("");captain.setText("");country.setSelectedIndex(0);});
        JPanel buttons=new JPanel(new FlowLayout(FlowLayout.CENTER,12,8));buttons.setBackground(Color.WHITE);buttons.add(add);buttons.add(clear);card.add(fields,BorderLayout.CENTER);card.add(buttons,BorderLayout.SOUTH);p.add(card,BorderLayout.CENTER);return p;
    }
    private JTextField styledField(){JTextField f=new JTextField();f.setFont(AppFonts.REGULAR);f.setPreferredSize(new Dimension(250,38));f.setBorder(new CompoundBorder(new LineBorder(AppColors.BORDER,1,true),new EmptyBorder(6,9,6,9)));return f;}
    private void addField(JPanel panel,String label,JComponent input){JLabel l=new JLabel(label);l.setFont(AppFonts.BUTTON);panel.add(l);panel.add(input);}
    private void addTeam(){
        String name=teamName.getText().trim(),cap=captain.getText().trim(),co=String.valueOf(country.getSelectedItem());if(name.isEmpty()||cap.isEmpty()){error("Enter team name and captain name.");return;}
        try{Map<String,Object> req=ApiClient.request("add_team",token);req.put("name",name);req.put("captain",cap);req.put("country",co);Map<String,Object> res=ApiClient.send(req);if(!ApiClient.success(res)){error(ApiClient.message(res));return;}
            int newId=ApiClient.number(ApiClient.data(res).get("team_id"));TournamentData.teams.add(new Team(newId,name,cap,co));loadData(false);teamName.setText("");captain.setText("");JOptionPane.showMessageDialog(this,ApiClient.message(res));refreshAll(false);
        }catch(Exception ex){error("Team could not be saved. "+ex.getMessage());}
    }

    // Screen 4: Registered teams with actual linear search.
    private JPanel teamsPage(){
        JPanel p=page("Registered Teams");JPanel all=new JPanel(new BorderLayout(10,10));all.setBackground(AppColors.BACKGROUND);JPanel top=whiteCard();JPanel search=new JPanel(new FlowLayout(FlowLayout.LEFT,8,4));search.setBackground(Color.WHITE);search.add(new JLabel("Search Team:"));searchField=styledField();searchField.setPreferredSize(new Dimension(220,36));search.add(searchField);JButton find=greenButton("⌕  Search");JButton refresh=grayButton("↻ Refresh");find.addActionListener(e->searchTeam());refresh.addActionListener(e->{searchField.setText("");loadData(false);});search.add(find);search.add(refresh);top.add(search,BorderLayout.WEST);
        teamModel=model("ID","Team Name","Captain","Country");teamTable=table(teamModel);JPanel list=whiteCard();list.add(scroll(teamTable));JButton register=greenButton("＋ Register New Team");register.addActionListener(e->showPage("Team Registration"));JButton delete=greenButton("▣ Delete Team");delete.addActionListener(e->deleteTeam());JPanel buttons=new JPanel(new FlowLayout(FlowLayout.CENTER,12,5));buttons.setBackground(Color.WHITE);buttons.add(register);buttons.add(delete);list.add(buttons,BorderLayout.SOUTH);all.add(top,BorderLayout.NORTH);all.add(list,BorderLayout.CENTER);p.add(all,BorderLayout.CENTER);return p;
    }
    private void searchTeam(){String query=searchField.getText().trim();if(query.isEmpty()){refreshAll(false);return;}Team found=TournamentData.teams.search(query);teamModel.setRowCount(0);if(found!=null)teamModel.addRow(new Object[]{found.getId(),found.getName(),found.getCaptain(),found.getCountry()});else JOptionPane.showMessageDialog(this,"No team found with that name.");}
    private void deleteTeam(){int row=teamTable.getSelectedRow();if(row<0){error("Select a team first.");return;}int id=(Integer)teamModel.getValueAt(row,0);String name=String.valueOf(teamModel.getValueAt(row,1));if(JOptionPane.showConfirmDialog(this,"Delete team "+name+"?","Confirm deletion",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
        try{Map<String,Object> req=ApiClient.request("delete_team",token);req.put("team_id",id);Map<String,Object> res=ApiClient.send(req);if(!ApiClient.success(res)){error(ApiClient.message(res));return;}TournamentData.teams.remove(name);loadData(false);refreshAll(false);JOptionPane.showMessageDialog(this,ApiClient.message(res));}catch(Exception ex){error("Delete failed: "+ex.getMessage());}
    }

    // Screen 5: Match scheduling.
    private JPanel schedulePage(){
        JPanel p=page("Schedule Match");JPanel all=new JPanel(new BorderLayout(10,10));all.setBackground(AppColors.BACKGROUND);JPanel form=whiteCard();JPanel f=new JPanel(new GridLayout(2,4,10,10));f.setBackground(Color.WHITE);
        teamA=new JComboBox<>();teamB=new JComboBox<>();matchDate=styledField();matchTime=styledField();matchDate.setText(new SimpleDateFormat("dd-MM-yyyy").format(new Date()));matchTime.setText("10:00 AM");
        addField(f,"Team 1:",teamA);addField(f,"Team 2:",teamB);addField(f,"Match Date (dd-MM-yyyy):",matchDate);addField(f,"Match Time:",matchTime);
        JButton schedule=greenButton("▦  Schedule Match");schedule.addActionListener(e->scheduleMatch());form.add(f,BorderLayout.CENTER);form.add(schedule,BorderLayout.SOUTH);
        JPanel list=whiteCard();matchModel=model("ID","Team A","Team B","Date","Time","Status");matchTable=table(matchModel);list.add(scroll(matchTable));JButton delete=grayButton("Delete Selected Match");delete.addActionListener(e->deleteMatch());list.add(delete,BorderLayout.SOUTH);all.add(form,BorderLayout.NORTH);all.add(list,BorderLayout.CENTER);p.add(all,BorderLayout.CENTER);return p;
    }
    private void scheduleMatch(){
        if(teamA.getSelectedItem()==null||teamB.getSelectedItem()==null){error("Register at least two teams first.");return;}TeamChoice a=(TeamChoice)teamA.getSelectedItem(),b=(TeamChoice)teamB.getSelectedItem();if(a.id==b.id){error("A team cannot play against itself.");return;}
        String date=matchDate.getText().trim(),time=matchTime.getText().trim();if(!validDate(date)||time.isEmpty()){error("Enter a valid date in dd-MM-yyyy format and match time.");return;}
        try{Map<String,Object> req=ApiClient.request("schedule_match",token);req.put("team_a_id",a.id);req.put("team_b_id",b.id);req.put("date",date);req.put("time",time);Map<String,Object> res=ApiClient.send(req);if(!ApiClient.success(res)){error(ApiClient.message(res));return;}
            int newId=ApiClient.number(ApiClient.data(res).get("match_id"));Team storedA=TournamentData.teams.find(a.name),storedB=TournamentData.teams.find(b.name);Match added=new Match(newId,storedA,storedB,date,time);TournamentData.matches.add(added);TournamentData.upcoming.enqueue(added);loadData(false);
            refreshAll(false);JOptionPane.showMessageDialog(this,ApiClient.message(res));
        }catch(Exception ex){error("Scheduling failed: "+ex.getMessage());}
    }
    private boolean validDate(String value){try{SimpleDateFormat f=new SimpleDateFormat("dd-MM-yyyy");f.setLenient(false);f.parse(value);return true;}catch(ParseException e){return false;}}
    private void deleteMatch(){int row=matchTable.getSelectedRow();if(row<0){error("Select a match first.");return;}int id=((Number)matchModel.getValueAt(row,0)).intValue();if(JOptionPane.showConfirmDialog(this,"Delete selected match?","Confirm",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
        try{Map<String,Object> req=ApiClient.request("delete_match",token);req.put("match_id",id);Map<String,Object> res=ApiClient.send(req);if(!ApiClient.success(res)){error(ApiClient.message(res));return;}TournamentData.matches.remove(id);loadData(false);refreshAll(false);JOptionPane.showMessageDialog(this,ApiClient.message(res));}catch(Exception ex){error("Could not delete match: "+ex.getMessage());}
    }

    // Screen 6: Results. The next result is selected from the FIFO queue.
    private JPanel resultsPage(){
        JPanel p=page("Enter Match Results");JPanel all=new JPanel(new BorderLayout(10,10));all.setBackground(AppColors.BACKGROUND);JPanel form=whiteCard();JPanel f=new JPanel(new GridLayout(3,2,10,10));f.setBackground(Color.WHITE);
        resultMatch=new JComboBox<>();scoreA=styledField();scoreB=styledField();addField(f,"Next Match (FIFO Queue):",resultMatch);addField(f,"Team A Score:",scoreA);addField(f,"Team B Score:",scoreB);
        JButton save=greenButton("✓  Save Result");JButton undo=grayButton("↶  Undo Last Result");save.addActionListener(e->saveResult());undo.addActionListener(e->undoResult());JPanel btn=new JPanel(new FlowLayout(FlowLayout.CENTER,12,5));btn.setBackground(Color.WHITE);btn.add(save);btn.add(undo);form.add(f,BorderLayout.CENTER);form.add(btn,BorderLayout.SOUTH);
        JPanel history=whiteCard();history.add(sectionTitle("Results History"),BorderLayout.NORTH);resultModel=model("ID","Match","Winner","Score");resultsTable=table(resultModel);history.add(scroll(resultsTable));all.add(form,BorderLayout.NORTH);all.add(history,BorderLayout.CENTER);p.add(all,BorderLayout.CENTER);return p;
    }
    private void saveResult(){
        if(resultMatch.getSelectedItem()==null){error("There are no upcoming matches in the queue.");return;}MatchChoice choice=(MatchChoice)resultMatch.getSelectedItem();Match next=TournamentData.upcoming.peek();if(next==null||next.getId()!=choice.id){error("FIFO rule: complete the next scheduled match first.");return;}
        try{int a=Integer.parseInt(scoreA.getText().trim()),b=Integer.parseInt(scoreB.getText().trim());if(a<0||b<0)throw new NumberFormatException();Map<String,Object> req=ApiClient.request("save_result",token);req.put("match_id",choice.id);req.put("score_a",a);req.put("score_b",b);Map<String,Object> res=ApiClient.send(req);if(!ApiClient.success(res)){error(ApiClient.message(res));return;}
            Match match=TournamentData.matches.find(choice.id);if(match!=null){match.setResult(a,b);TournamentData.resultHistory.push(match);TournamentData.upcoming.dequeue();}
            scoreA.setText("");scoreB.setText("");loadData(false);refreshAll(true);JOptionPane.showMessageDialog(this,ApiClient.message(res));
        }catch(NumberFormatException ex){error("Enter valid non-negative whole-number scores.");}catch(Exception ex){error("Could not save result: "+ex.getMessage());}
    }
    private void undoResult(){
        try{Map<String,Object> req=ApiClient.request("undo_result",token);Map<String,Object> res=ApiClient.send(req);if(!ApiClient.success(res)){error(ApiClient.message(res));return;}if(TournamentData.resultHistory.size()>0)TournamentData.resultHistory.pop();loadData(false);refreshAll(true);JOptionPane.showMessageDialog(this,ApiClient.message(res));}
        catch(Exception ex){error("Undo failed: "+ex.getMessage());}
    }

    // Screen 7: Points table. Selection sort is executed on a real standings array.
    private JPanel pointsPage(){JPanel p=page("Tournament Points Table");JPanel c=whiteCard();pointsModel=model("Position","Team","Played","Won","Lost","Points");pointsTable=table(pointsModel);c.add(scroll(pointsTable));JLabel note=new JLabel("Points: Win = 2  |  Loss = 0  |  Tie = 1");note.setOpaque(true);note.setBackground(new Color(218,237,250));note.setBorder(new EmptyBorder(12,12,12,12));c.add(note,BorderLayout.SOUTH);p.add(c,BorderLayout.CENTER);return p;}

    // Screen 8: Tournament winner and final standings summary.
    private JPanel winnerPage(){
        JPanel p=page("Tournament Winner");JPanel content=new JPanel(new BorderLayout(10,10));content.setBackground(new Color(0,73,37));content.setBorder(new EmptyBorder(15,25,15,25));JPanel hero=new JPanel(new GridBagLayout());hero.setOpaque(false);JPanel center=new JPanel();center.setOpaque(false);center.setLayout(new BoxLayout(center,BoxLayout.Y_AXIS));JLabel trophy=new JLabel("🏆");trophy.setFont(new Font("Segoe UI Emoji",Font.PLAIN,82));JLabel title=new JLabel("TOURNAMENT WINNER");title.setForeground(AppColors.GOLD);title.setFont(new Font("Segoe UI",Font.BOLD,28));winnerValue=new JLabel("Not decided yet");winnerValue.setForeground(Color.WHITE);winnerValue.setFont(new Font("Segoe UI",Font.BOLD,38));trophy.setAlignmentX(Component.CENTER_ALIGNMENT);title.setAlignmentX(Component.CENTER_ALIGNMENT);winnerValue.setAlignmentX(Component.CENTER_ALIGNMENT);center.add(trophy);center.add(title);center.add(Box.createVerticalStrut(10));center.add(winnerValue);hero.add(center);content.add(hero,BorderLayout.CENTER);
        JPanel summary=whiteCard();summary.add(sectionTitle("Final Standings Summary"),BorderLayout.NORTH);winnerModel=model("Team","Points");JTable summaryTable=table(winnerModel);summary.add(scroll(summaryTable));content.add(summary,BorderLayout.SOUTH);p.add(content,BorderLayout.CENTER);return p;
    }

    private void loadData(boolean logError){
        try{Map<String,Object> req=ApiClient.request("get_data",token);Map<String,Object> res=ApiClient.send(req);if(!ApiClient.success(res)){if(logError)error(ApiClient.message(res));return;}TournamentData.loadFromDatabase(ApiClient.data(res));refreshAll(false);}
        catch(Exception ex){if(logError)error("Could not load tournament data: "+ex.getMessage());}
    }
    private void refreshAll(boolean logSort){
        int completed=0;Match m=TournamentData.matches.getHead();while(m!=null){if(m.isCompleted())completed++;m=m.getNext();}
        if(totalTeamsValue!=null)totalTeamsValue.setText(String.valueOf(TournamentData.teams.size()));if(totalMatchesValue!=null)totalMatchesValue.setText(String.valueOf(TournamentData.matches.size()));if(completedValue!=null)completedValue.setText(String.valueOf(completed));
        if(teamModel!=null){teamModel.setRowCount(0);for(int i=0;i<TournamentData.teams.size();i++){Team t=TournamentData.teams.get(i);teamModel.addRow(new Object[]{t.getId(),t.getName(),t.getCaptain(),t.getCountry()});}}
        if(matchModel!=null){matchModel.setRowCount(0);m=TournamentData.matches.getHead();while(m!=null){matchModel.addRow(new Object[]{m.getId(),m.getTeamA().getName(),m.getTeamB().getName(),m.getDate(),m.getTime(),m.isCompleted()?"Completed":"Scheduled"});m=m.getNext();}}
        if(recentModel!=null){recentModel.setRowCount(0);m=TournamentData.matches.getHead();while(m!=null){if(m.isCompleted())recentModel.addRow(new Object[]{m.getTeamA().getName(),m.getTeamB().getName(),m.getWinner(),m.getScoreA()+" - "+m.getScoreB()});m=m.getNext();}}
        if(resultModel!=null){resultModel.setRowCount(0);m=TournamentData.matches.getHead();while(m!=null){if(m.isCompleted())resultModel.addRow(new Object[]{m.getId(),m.getTeamA().getName()+" vs "+m.getTeamB().getName(),m.getWinner(),m.getScoreA()+" - "+m.getScoreB()});m=m.getNext();}}
        if(upcomingText!=null){upcomingText.setText("");m=TournamentData.matches.getHead();while(m!=null){if(!m.isCompleted())upcomingText.append(m.getTeamA().getName()+" vs "+m.getTeamB().getName()+"  |  "+m.getDate()+"  "+m.getTime()+"\n");m=m.getNext();}}
        updateSelectors();updatePoints(logSort);updateWinner();
    }
    private void updateSelectors(){
        if(teamA!=null){Object oldA=teamA.getSelectedItem(),oldB=teamB.getSelectedItem();teamA.removeAllItems();teamB.removeAllItems();for(int i=0;i<TournamentData.teams.size();i++){Team t=TournamentData.teams.get(i);TeamChoice c=new TeamChoice(t.getId(),t.getName());teamA.addItem(c);teamB.addItem(c);}if(oldA!=null)selectTeam(teamA,((TeamChoice)oldA).id);if(oldB!=null)selectTeam(teamB,((TeamChoice)oldB).id);}
        if(resultMatch!=null){resultMatch.removeAllItems();Match next=TournamentData.upcoming.peek();if(next!=null)resultMatch.addItem(new MatchChoice(next.getId(),next.getTeamA().getName()+" vs "+next.getTeamB().getName()+"  |  "+next.getDate()));}
    }
    private void selectTeam(JComboBox<TeamChoice> combo,int id){for(int i=0;i<combo.getItemCount();i++)if(combo.getItemAt(i).id==id){combo.setSelectedIndex(i);return;}}
    private void updatePoints(boolean logSort){
        if(pointsModel==null&&winnerModel==null)return;int n=TournamentData.teams.size();int[][] stats=new int[n][5];for(int i=0;i<n;i++)stats[i][0]=i;
        Match m=TournamentData.matches.getHead();while(m!=null){if(m.isCompleted()){int a=indexOf(m.getTeamA()),b=indexOf(m.getTeamB());if(a>=0&&b>=0){stats[a][1]++;stats[b][1]++;if("Tie".equals(m.getWinner())){stats[a][4]++;stats[b][4]++;}else if(m.getWinner().equals(m.getTeamA().getName())){stats[a][2]++;stats[b][3]++;}else{stats[b][2]++;stats[a][3]++;}}}m=m.getNext();}
        // Selection sort by points, then wins. This is the actual points-table ordering.
        for(int i=0;i<n-1;i++){int best=i;for(int j=i+1;j<n;j++){int jp=stats[j][2]*2+stats[j][4],bp=stats[best][2]*2+stats[best][4];if(jp>bp||(jp==bp&&stats[j][2]>stats[best][2]))best=j;}if(best!=i){int[] temp=stats[i];stats[i]=stats[best];stats[best]=temp;}}
        if(logSort)DsaActivityMonitor.log("SORTING","DashboardFrame","selectionSort()","Points table sorted","Compared points and wins; selection sort completed for "+n+" teams");
        if(pointsModel!=null){pointsModel.setRowCount(0);for(int i=0;i<n;i++){Team t=TournamentData.teams.get(stats[i][0]);pointsModel.addRow(new Object[]{i+1,t.getName(),stats[i][1],stats[i][2],stats[i][3],stats[i][2]*2+stats[i][4]});}}
        if(winnerModel!=null){winnerModel.setRowCount(0);for(int i=0;i<n;i++){Team t=TournamentData.teams.get(stats[i][0]);winnerModel.addRow(new Object[]{t.getName(),stats[i][2]*2+stats[i][4]});}}
    }
    private int indexOf(Team team){for(int i=0;i<TournamentData.teams.size();i++)if(TournamentData.teams.get(i).getId()==team.getId())return i;return -1;}
    private void updateWinner(){if(winnerValue==null)return;int n=TournamentData.teams.size();if(n==0){winnerValue.setText("Not decided yet");return;}int high=-1,ties=0;String best="Not decided yet";int[] points=new int[n];for(int i=0;i<n;i++){Team t=TournamentData.teams.get(i);Match m=TournamentData.matches.getHead();while(m!=null){if(m.isCompleted()){if(m.getWinner().equals(t.getName()))points[i]+=2;else if("Tie".equals(m.getWinner())&&(m.getTeamA().getId()==t.getId()||m.getTeamB().getId()==t.getId()))points[i]++;}m=m.getNext();}if(points[i]>high){high=points[i];best=t.getName();ties=1;}else if(points[i]==high)ties++;}winnerValue.setText(high<=0?"Not decided yet":ties>1?"Tied Tournament":best);}
    private void addActivity(String message){activities.add(0,message);while(activities.size()>80)activities.remove(activities.size()-1);if(activityText!=null){activityText.setText("");for(String item:activities)activityText.append(item+"\n\n");activityText.setCaretPosition(0);}}
    private void logout(){try{ApiClient.send(ApiClient.request("logout",token));}catch(Exception ignored){}new WelcomeFrame().setVisible(true);dispose();}
    private void error(String message){JOptionPane.showMessageDialog(this,message,"CricArena",JOptionPane.ERROR_MESSAGE);}

    private static class TeamChoice{int id;String name;TeamChoice(int id,String name){this.id=id;this.name=name;}@Override public String toString(){return name;}}
    private static class MatchChoice{int id;String label;MatchChoice(int id,String label){this.id=id;this.label=label;}@Override public String toString(){return label;}}
    private class HeaderBanner extends JPanel{@Override protected void paintComponent(Graphics g){super.paintComponent(g);Graphics2D g2=(Graphics2D)g.create();g2.setPaint(new GradientPaint(0,0,new Color(0,62,32),getWidth(),getHeight(),new Color(0,100,47)));g2.fillRect(0,0,getWidth(),getHeight());g2.setColor(new Color(237,190,32));g2.setStroke(new BasicStroke(5f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));java.awt.geom.Path2D path=new java.awt.geom.Path2D.Double();path.moveTo(getWidth()-430,15);path.quadTo(getWidth()-220,13,getWidth()-10,6);g2.draw(path);g2.dispose();}}
}
