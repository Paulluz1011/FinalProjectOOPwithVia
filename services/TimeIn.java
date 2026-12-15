package services;
import models.Employee;
import java.sql.*;
public class TimeIn extends AttendanceAction {
    @Override public String execute(Connection c, Employee e,String now) throws SQLException {
        try(PreparedStatement p=c.prepareStatement("INSERT INTO attendance(employee_number,work_date,time_in) SELECT ?,?,? WHERE NOT EXISTS (SELECT 1 FROM attendance WHERE employee_number=? AND time_out IS NULL)")){
            p.setString(1,e.getId()); p.setString(2,now.substring(0,10)); p.setString(3,now); p.setString(4,e.getId());
            return p.executeUpdate()==1 ? "Time in recorded." : "Already timed in. Please time out first.";
        }
    }
}
