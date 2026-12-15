package services;
import models.Employee;
import java.sql.*;
public abstract class AttendanceAction {
    public abstract String execute(Connection c, Employee e, String now) throws SQLException;
}
