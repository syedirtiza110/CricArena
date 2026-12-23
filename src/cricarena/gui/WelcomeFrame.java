package cricarena.gui;

import cricarena.services.ApiClient;
import cricarena.utils.AppColors;
import cricarena.utils.AppFonts;
import java.awt.*;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.*;

/** Login and registration entry screen. A valid PHP/MySQL account is required. */
public class WelcomeFrame extends JFrame {
    private final CardLayout formCards=new CardLayout();
    private final JPanel formHolder=new JPanel(formCards);
    private JTextField loginName,fullName,registerName,email;
    private JPasswordField loginPassword,registerPassword,confirmPassword;
    private JButton loginButton,registerButton;

    public WelcomeFrame(){
        setTitle("CricArena - Welcome");setSize(1200,750);setMinimumSize(new Dimension(1050,680));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);setLocationRelativeTo(null);setLayout(new BorderLayout());
        HeroPanel hero=new HeroPanel();hero.setPreferredSize(new Dimension(1200,475));add(hero,BorderLayout.CENTER);
        JPanel lower=new JPanel(new BorderLayout(0,7));lower.setBackground(new Color(247,250,248));lower.setBorder(new EmptyBorder(5,80,5,80));
        JPanel titleRow=new JPanel(new FlowLayout(FlowLayout.CENTER,8,0));titleRow.setOpaque(false);JLabel heading=new JLabel("Login to Continue");heading.setFont(new Font("Segoe UI",Font.BOLD,24));heading.setForeground(AppColors.DARK_GREEN);titleRow.add(heading);lower.add(titleRow,BorderLayout.NORTH);
        JPanel body=new JPanel(new BorderLayout(0,3));body.setOpaque(false);
        JPanel tabs=new JPanel(new FlowLayout(FlowLayout.CENTER,8,0));tabs.setOpaque(false);JButton loginTab=greenButton("Login");JButton registerTab=grayButton("Create Account");loginTab.addActionListener(e->{formCards.show(formHolder,"login");heading.setText("Login to Continue");});registerTab.addActionListener(e->{formCards.show(formHolder,"register");heading.setText("Create Your CricArena Account");});tabs.add(loginTab);tabs.add(registerTab);body.add(tabs,BorderLayout.NORTH);
        formHolder.setOpaque(false);formHolder.setPreferredSize(new Dimension(1000,210));formHolder.add(loginForm(),"login");formHolder.add(registerForm(),"register");body.add(formHolder,BorderLayout.CENTER);lower.add(body,BorderLayout.CENTER);
        JLabel footer=new JLabel("PLAY  •  MANAGE  •  WIN",SwingConstants.CENTER);footer.setForeground(AppColors.DARK_GREEN);footer.setFont(new Font("Segoe UI",Font.BOLD,13));lower.add(footer,BorderLayout.SOUTH);
        add(lower,BorderLayout.SOUTH);
    }
    private JPanel loginForm(){
        JPanel p=new JPanel(new GridBagLayout());p.setOpaque(false);GridBagConstraints c=new GridBagConstraints();c.insets=new Insets(4,8,4,8);c.fill=GridBagConstraints.HORIZONTAL;
        loginName=field();loginPassword=password();addPair(p,c,0,"Username or Email:",loginName);addPair(p,c,1,"Password:",loginPassword);
        loginButton=greenButton("➜  Login");loginButton.setPreferredSize(new Dimension(250,38));c.gridx=0;c.gridy=2;c.gridwidth=4;c.anchor=GridBagConstraints.CENTER;c.fill=GridBagConstraints.NONE;p.add(loginButton,c);loginButton.addActionListener(e->login());loginPassword.addActionListener(e->login());return p;
    }
    private JPanel registerForm(){
        JPanel p=new JPanel(new GridBagLayout());p.setOpaque(false);GridBagConstraints c=new GridBagConstraints();c.insets=new Insets(3,8,3,8);c.fill=GridBagConstraints.HORIZONTAL;
        fullName=field();registerName=field();email=field();registerPassword=password();confirmPassword=password();
        addPair(p,c,0,"Full Name:",fullName);addPair(p,c,1,"Username:",registerName);addPair(p,c,2,"Email:",email);addPair(p,c,3,"Password:",registerPassword);addPair(p,c,4,"Confirm Password:",confirmPassword);
        registerButton=greenButton("＋  Create Account");registerButton.setPreferredSize(new Dimension(250,36));c.gridx=0;c.gridy=5;c.gridwidth=4;c.anchor=GridBagConstraints.CENTER;c.fill=GridBagConstraints.NONE;p.add(registerButton,c);registerButton.addActionListener(e->register());confirmPassword.addActionListener(e->register());return p;
    }
    private void addPair(JPanel panel,GridBagConstraints c,int row,String label,JComponent input){c.gridy=row;c.gridx=0;c.gridwidth=1;c.weightx=0;JLabel l=new JLabel(label);l.setFont(AppFonts.BUTTON);l.setForeground(AppColors.TEXT_DARK);panel.add(l,c);c.gridx=1;c.gridwidth=3;c.weightx=1;panel.add(input,c);}
    private JTextField field(){JTextField f=new JTextField();styleField(f);return f;}
    private JPasswordField password(){JPasswordField f=new JPasswordField();styleField(f);return f;}
    private void styleField(JTextField f){f.setFont(AppFonts.REGULAR);f.setPreferredSize(new Dimension(360,27));f.setBorder(new CompoundBorder(new LineBorder(new Color(190,205,195),1,true),new EmptyBorder(5,9,5,9)));}
    private JButton greenButton(String text){JButton b=new JButton(text);b.setFont(AppFonts.BUTTON);b.setForeground(Color.WHITE);b.setBackground(AppColors.PRIMARY_GREEN);b.setFocusPainted(false);b.setBorder(new EmptyBorder(8,20,8,20));b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));return b;}
    private JButton grayButton(String text){JButton b=new JButton(text);b.setFont(AppFonts.BUTTON);b.setForeground(AppColors.DARK_GREEN);b.setBackground(new Color(225,232,227));b.setFocusPainted(false);b.setBorder(new EmptyBorder(8,20,8,20));return b;}
    private void login(){
        String username=loginName.getText().trim(),pass=new String(loginPassword.getPassword());if(username.isEmpty()||pass.isEmpty()){error("Enter your username/email and password.");return;}setBusy(true);
        try{Map<String,Object> req=ApiClient.request("login",null);req.put("username",username);req.put("password",pass);Map<String,Object> response=ApiClient.send(req);if(!ApiClient.success(response)){error(ApiClient.message(response));return;}Map<String,Object> data=ApiClient.data(response);new DashboardFrame(String.valueOf(data.get("token")),String.valueOf(data.get("full_name"))).setVisible(true);dispose();}
        catch(Exception ex){error("Cannot connect to CricArena PHP API. Start XAMPP Apache/MySQL and check setup.\n"+ex.getMessage());}finally{setBusy(false);}
    }
    private void register(){
        String name=fullName.getText().trim(),user=registerName.getText().trim(),mail=email.getText().trim(),pass=new String(registerPassword.getPassword()),confirm=new String(confirmPassword.getPassword());
        if(name.isEmpty()||user.isEmpty()||mail.isEmpty()||pass.isEmpty()||confirm.isEmpty()){error("Complete all registration fields.");return;}if(!pass.equals(confirm)){error("Passwords do not match.");return;}setBusy(true);
        try{Map<String,Object> req=ApiClient.request("register",null);req.put("full_name",name);req.put("username",user);req.put("email",mail);req.put("password",pass);Map<String,Object> response=ApiClient.send(req);if(ApiClient.success(response)){JOptionPane.showMessageDialog(this,ApiClient.message(response),"Registration successful",JOptionPane.INFORMATION_MESSAGE);formCards.show(formHolder,"login");loginName.setText(user);loginPassword.setText("");}else error(ApiClient.message(response));}
        catch(Exception ex){error("Cannot connect to PHP API. Check XAMPP and database setup.\n"+ex.getMessage());}finally{setBusy(false);}
    }
    private void setBusy(boolean busy){if(loginButton!=null)loginButton.setEnabled(!busy);if(registerButton!=null)registerButton.setEnabled(!busy);}
    private void error(String message){JOptionPane.showMessageDialog(this,message,"CricArena",JOptionPane.ERROR_MESSAGE);}
    private class HeroPanel extends JPanel{
        private final Image background;
        HeroPanel(){java.net.URL u=getClass().getResource("welcome_hero.png");background=u==null?null:new ImageIcon(u).getImage();setLayout(new BorderLayout());}
        @Override protected void paintComponent(Graphics g){super.paintComponent(g);if(background!=null){double scale=(double)getWidth()/background.getWidth(null);int h=(int)(background.getHeight(null)*scale);int y=-155;g.drawImage(background,0,y,getWidth(),h,this);Graphics2D g2=(Graphics2D)g.create();g2.setFont(new Font("Segoe UI",Font.BOLD,19));g2.setColor(new Color(0,0,0,150));String tagline="Cricket Tournament Management System";int x=(getWidth()-g2.getFontMetrics().stringWidth(tagline))/2;g2.drawString(tagline,x+1,getHeight()-14+1);g2.setColor(Color.WHITE);g2.drawString(tagline,x,getHeight()-14);g2.dispose();}else{g.setColor(AppColors.DARK_GREEN);g.fillRect(0,0,getWidth(),getHeight());}}
    }
}
