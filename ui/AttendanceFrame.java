package ui;
import models.*;
import services.*;
import dao.AttendanceDAO;
import database.DatabaseConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AttendanceFrame extends JFrame {
    private static final Color NAVY = new Color(20,36,56), TEAL = new Color(0,112,105), BG = new Color(239,244,248), MUTED = new Color(80,96,115);
    private final AttendanceDAO db = new AttendanceDAO();
    private final CardLayout layout = new CardLayout();
    private final JPanel pages = new JPanel(layout);
    private final JTextField id = new JTextField(22);
    private final JLabel clock = label("",64,Color.WHITE), date = label("",22,Color.WHITE), verifyClock = label("",20,NAVY);
    private final JLabel result = label("",30,Color.WHITE), name = label("",26,NAVY), details = label("",16,MUTED), status = label("",20,TEAL), countdown = label("",16,MUTED);
    private final DefaultTableModel history = new DefaultTableModel(new String[]{"Work date","Time in","Time out","Duration"},0) {
        @Override public boolean isCellEditable(int row,int col){return false;}
    };
    private final Timer returnTimer;
    private int remaining;

    public AttendanceFrame(){
        super("Employee Attendance | HRIS");
        setDefaultCloseOperation(EXIT_ON_CLOSE); setSize(1050,730); setMinimumSize(new Dimension(780,580)); setLocationRelativeTo(null);
        pages.add(welcome(),"welcome"); pages.add(verification(),"verify"); pages.add(profile(),"profile"); setContentPane(pages);
        returnTimer = new Timer(1000,e->{remaining--; if(remaining<=0) home(); else countdown.setText("Returning to welcome screen in "+remaining+" seconds...");});
        new Timer(5000,e->updateClock()).start(); updateClock(); home();

        id.addKeyListener(new KeyListener() {
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (Character.isLowerCase(c)) {
                    e.setKeyChar(Character.toUpperCase(c));
                }
            }
            public void keyPressed(KeyEvent e) {}
            public void keyReleased(KeyEvent e) {}
        });
    }

    private static JLabel label(String text,int size,Color color){JLabel l=new JLabel(text,SwingConstants.CENTER); l.setFont(new Font("SansSerif",Font.BOLD,size)); l.setForeground(color); l.setAlignmentX(Component.CENTER_ALIGNMENT); return l;}
    private JPanel vertical(Color color){JPanel p=new JPanel();p.setBackground(color);p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));p.setBorder(BorderFactory.createEmptyBorder(24,30,24,30));return p;}
    private JButton button(String text,Color color,Runnable action){JButton b=new JButton(text);b.setFont(new Font("SansSerif",Font.BOLD,18));b.setForeground(Color.WHITE);b.setBackground(color);b.setOpaque(true);b.setBorder(BorderFactory.createEmptyBorder(15,32,15,32));b.setFocusPainted(false);b.setAlignmentX(Component.CENTER_ALIGNMENT);b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));b.addActionListener(e->action.run());return b;}
    private void space(JPanel p,int n){p.add(Box.createVerticalStrut(n));}
    private JPanel welcome(){JPanel p=vertical(NAVY);p.add(Box.createVerticalGlue());p.add(label("EMPLOYEE ATTENDANCE",38,Color.WHITE));space(p,12);p.add(label("Human Resource Information System",22,Color.WHITE));space(p,55);p.add(clock);space(p,8);p.add(date);space(p,55);p.add(button("CHECK IN",TEAL,()->{layout.show(pages,"verify");id.requestFocusInWindow();}));p.add(Box.createVerticalGlue());p.add(label("EMPLOYEE ATTENDANCE PORTAL",13,Color.LIGHT_GRAY));return p;}
    private JPanel verification(){JPanel p=vertical(BG);p.add(label("EMPLOYEE VERIFICATION",32,NAVY));space(p,12);p.add(verifyClock);p.add(Box.createVerticalGlue());p.add(label("Enter Employee ID",24,NAVY));space(p,18);id.setFont(new Font("SansSerif",Font.PLAIN,24));id.setMaximumSize(new Dimension(420,54));id.setHorizontalAlignment(JTextField.CENTER);p.add(id);space(p,24);JPanel actions=new JPanel(new FlowLayout(FlowLayout.CENTER,18,0));actions.setOpaque(false);actions.add(button("TIME IN",TEAL,()->authenticate(new TimeIn())));actions.add(button("TIME OUT",new Color(158,73,42),()->authenticate(new TimeOut())));p.add(actions);p.add(Box.createVerticalGlue());p.add(button("BACK",MUTED,this::home));return p;}
    private JPanel profile(){JPanel p=new JPanel(new BorderLayout(0,18));p.setBackground(BG);p.setBorder(BorderFactory.createEmptyBorder(24,30,24,30));JPanel top=vertical(NAVY);top.add(result);space(top,8);top.add(label("Your attendance has been recorded.",16,Color.WHITE));p.add(top,BorderLayout.NORTH);JPanel body=new JPanel(new BorderLayout(0,15));body.setOpaque(false);JPanel info=vertical(Color.WHITE);info.add(name);space(info,8);info.add(details);space(info,12);info.add(status);body.add(info,BorderLayout.NORTH);JPanel tablePanel=new JPanel(new BorderLayout(0,8));tablePanel.setBackground(Color.WHITE);tablePanel.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));tablePanel.add(label("ATTENDANCE HISTORY",17,NAVY),BorderLayout.NORTH);JTable table=new JTable(history);table.setRowHeight(32);table.setFillsViewportHeight(true);table.getTableHeader().setFont(new Font("SansSerif",Font.BOLD,14));tablePanel.add(new JScrollPane(table));body.add(tablePanel);p.add(body);p.add(countdown,BorderLayout.SOUTH);return p;}
    private void updateClock(){LocalDateTime now=LocalDateTime.now();String t=now.format(DateTimeFormatter.ofPattern("hh:mm:ss a")),d=now.format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy"));clock.setText(t);date.setText(d);verifyClock.setText(d+"  |  "+t);}
    private void home(){returnTimer.stop();id.setText("");history.setRowCount(0);name.setText("");details.setText("");status.setText("");result.setText("");countdown.setText("");layout.show(pages,"welcome");}
    private boolean retry(String message){return JOptionPane.showOptionDialog(this,message,"Verification failed",JOptionPane.DEFAULT_OPTION,JOptionPane.WARNING_MESSAGE,null,new String[]{"Try Again","Cancel"},"Try Again")==0;}

    private String getLast4SSS(Connection c, String empId) throws Exception {
        try(PreparedStatement p=c.prepareStatement("SELECT sss_number FROM personnel WHERE employee_number=?")){
            p.setString(1,empId);
            try(ResultSet r=p.executeQuery()){
                if(r.next()){
                    String sss=r.getString(1);
                    if(sss!=null && !sss.isEmpty()){
                        String cleaned = sss.replaceAll("-","");
                        return cleaned.substring(Math.max(0, cleaned.length()-4));
                    }
                }
            }
        }
        return "";
    }

    private void authenticate(AttendanceAction action){
        String key=id.getText().trim();boolean entering=action instanceof TimeIn;
        if(key.isEmpty()){JOptionPane.showMessageDialog(this,"Enter your Employee ID first.");return;}
        try(Connection c=DatabaseConnection.getConnection()){
            Employee employee=db.find(c,key);
            if(employee==null){if(!retry("Employee ID not found or inactive."))home();else{id.selectAll();id.requestFocusInWindow();}return;}

            String last4=getLast4SSS(c,key);
            while(true){
                JTextField confirm=new JTextField(10);JPanel prompt=new JPanel(new GridLayout(0,1,0,8));
                prompt.add(new JLabel(entering?"Confirm Time In":"Confirm Time Out"));
                prompt.add(new JLabel(AttendanceDAO.now()));
                prompt.add(new JLabel("Enter last 4 digits of SSS:"));
                prompt.add(confirm);
                int choice=JOptionPane.showConfirmDialog(this,prompt,"Confirm identity",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE);
                if(choice!=JOptionPane.OK_OPTION){home();return;}
                if(confirm.getText().trim().equals(last4))break;
                if(!retry("Wrong SSS digits.")){home();return;}
            }

            String message; c.setAutoCommit(false);
            try{
                message=action.execute(c,employee,AttendanceDAO.now());
                if(!message.equals(entering?"Time in recorded.":"Time out recorded.")){c.rollback();JOptionPane.showMessageDialog(this,message,"Attendance",JOptionPane.WARNING_MESSAGE);return;}
                status.setText(db.history(c,employee,history));c.commit();
            }catch(Exception ex){c.rollback();throw ex;}
            Person person=employee;name.setText(person.getFullName());details.setText(employee.getDetails());result.setText(entering?"TIME IN SUCCESSFUL!":"TIME OUT SUCCESSFUL!");id.setText("");remaining=5;countdown.setText("Returning to welcome screen in 5 seconds...");layout.show(pages,"profile");returnTimer.restart();
        }catch(Exception ex){history.setRowCount(0);JOptionPane.showMessageDialog(this,ex.getMessage(),"Attendance error",JOptionPane.ERROR_MESSAGE);}
    }
}
