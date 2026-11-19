
package app;

import models.Personnel;
import dao.PersonnelDAO;
import java.sql.SQLException;

import javax.management.StringValueExp;

/** 
 * Main entry point.
 *
 * <p>
 * Sample usage of Personnel class.
 * </p>
 *
 * @author author CSCC 20 class of 2026-2027
 * @version 1.0
 */
public class Main {

    public static void main(String[] args) {
        PersonnelDAO dataDao = new PersonnelDAO();

        try {
            Personnel[] personnels = dataDao.getAll();
            int size = personnels.length;
            
            System.out.println("Number of Personnels: " + size);

            String firstName = args[0];

        for (int x = 0; x < size; x++) {
            if (firstName.equals(personnels[x].getFirstName())){
                System.out.println(personnels[x].getFullName());
            }
        }

       /*  for (int x = 0; x < size; x++) {
        System.out.println("Personnel " + (x + 1) + ": " + personnels[x].getPagibigNumber());
}
*/
    }

        catch (SQLException  e){
            System.out.println("ERROR: " + e.getMessage());

        }

                catch (Exception  e){
            System.out.println("ERROR: " + e.getMessage());

        }
    }
}