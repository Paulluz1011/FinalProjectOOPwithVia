package services;
import models.Employee;
import java.sql.*;
public class TimeOut extends AttendanceAction {
    @Override public String execute(Connection c,Employee e,String now) throws SQLException {
        try(PreparedStatement p=c.prepareStatement("UPDATE attendance SET time_out=? WHERE id=(SELECT id FROM attendance WHERE employee_number=? AND time_out IS NULL ORDER BY time_in DESC,id DESC LIMIT 1) AND time_in<=?")){
            p.setString(1,now);p.setString(2,e.getId());p.setString(3,now);
            return p.executeUpdate()==1 ? "Time out recorded." : "No eligible open time-in record.";
        }
    }
}
