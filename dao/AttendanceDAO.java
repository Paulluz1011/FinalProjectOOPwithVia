package dao;
import models.Employee;
import java.sql.*;
import java.nio.file.*;
import java.time.*;
import java.time.format.*;
import javax.swing.table.DefaultTableModel;

public class AttendanceDAO {
    private static final DateTimeFormatter FORMAT=DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    public static String now(){return LocalDateTime.now().format(FORMAT);}
    public Employee find(Connection c,String id) throws SQLException {
        try(PreparedStatement p=c.prepareStatement("SELECT employee_number,first_name,last_name,department,position FROM personnel WHERE employee_number=? AND is_active=1")){
            p.setString(1,id);try(ResultSet r=p.executeQuery()){return r.next()?new Employee(r.getString(1),r.getString(2),r.getString(3),r.getString(4),r.getString(5)):null;}
        }
    }
    public String history(Connection c,Employee e,DefaultTableModel model) throws SQLException {
        model.setRowCount(0); long today=0; boolean open=false; String now=now();
        try(PreparedStatement p=c.prepareStatement("SELECT work_date,time_in,time_out FROM attendance WHERE employee_number=? ORDER BY time_in DESC,id DESC")){
            p.setString(1,e.getId());try(ResultSet r=p.executeQuery()){while(r.next()){
                String date=r.getString(1),in=r.getString(2),out=r.getString(3); long seconds=Math.max(0,Duration.between(LocalDateTime.parse(in,FORMAT),LocalDateTime.parse(out==null?now:out,FORMAT)).getSeconds());
                if(out==null)open=true; if(date.equals(now.substring(0,10)))today+=seconds;
                model.addRow(new Object[]{date,in,out==null?"In progress":out,duration(seconds)});
            }}
        }return (open?"TIMED IN":"TIMED OUT")+"   |   Today's sessions: "+duration(today);
    }
    private String duration(long s){return String.format("%02d:%02d:%02d",s/3600,s/60%60,s%60);}
}
