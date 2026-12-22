/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package assignmentprogramming.db;      //Declares that this class belongs to 
                                       // package "assignmentprogramming_db"

import java.sql.Connection;       // Represents the database connection
import java.sql.DriverManager;    // Manages drivers and creates the connection
import java.sql.SQLException;    // Catches SQL errors
import java.util.Scanner;     // Reads what the user types on keyboard
import java.sql.PreparedStatement;  // sql.PreparedStatement Executes SQL queries  with parameters
import java.sql.ResultSet;   // sql.ResultSet   Stores SELECT query results
                    
/**
 *
 * @author alvar
 */
public class AssignmentProgrammingDB {
    
//GLOBAL VARIABLES
    private static Connection con = null;   //Shared by all methods. Starts empty. It will save the connection.
    private static Scanner myScan = new Scanner(System.in);  //Reads user input from the keyboard
    
    
    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {    //Java starts executing here

//--- DATABASE CONNECTION + MAIN MENU ---

        //Database Connection Parameters
        try{
            Class.forName("com.mysql.cj.jdbc.Driver");   //Loads the MySQL JDBC driver into memory.
            con = DriverManager.getConnection(   //Connects Java to the MySQL database
                "jdbc:mysql://localhost:3306/assignment_db",  //JDBC connection URL: protocol, MySQL Server, Port number, and DB Name
                "root",     //User
                "HDipCompF2026!"    //Password
            );
            
            System.out.println("Connected to DB...");
            
            //SHOW 'MAIN MENU'
            String option;
            do {    //Repeats the menu until the user chooses option 8
                showMenu();     //Private method Menu
                option = myScan.nextLine().trim();  //Private method 'myScan' reads the User's option and removes extra spaces
                executeOption(option);   //Private method execute queries chosen
            } while (!option.equals("8"));
            
            //CLOSE CONNECTION
            con.close();
            myScan.close();
            System.out.println("Connection Closed. Goodbye!");
            
        } catch (SQLException e){       //Catches SQL errors.
            
            System.out.println("SQL Error --> ");
            System.out.println(e.getMessage());   //Displays the specific error message
            System.out.println(e.getSQLState());  //Displays the SQL state code of the error
            System.out.println("Program will exit.");
            return;        //Exits the method 
        } 
        catch (ClassNotFoundException e) {   //Catches error if JDBC driver is not found
            
            System.out.println("Class error -- " + e.getMessage());
            System.out.println("Program will exit.");
            return;       //Exits the method
        }
    }

//--- PRIVATE METHODS ---
    //Structure Main Menu
    private static void showMenu(){
        
            System.out.println("\n---------------------------------");      //separate the menu from the result of the previous input.
            System.out.println("       WELCOME TO DIGITECH");
            System.out.println("     CAR RENTAL SYSTEM - MENU");
            System.out.println("----------------------------------");
            System.out.println("1. Search cars rented by a Client.");
            System.out.println("2. Total rental income by Car Type.");
            System.out.println("3. Clients with Minimum Bookings.");
            System.out.println("4. Clients without Bookings.");
            System.out.println("5. Total income by Additional Service.");
            System.out.println("6. Update base price of a Car Type.");
            System.out.println("7. Total bookings by year.");
            System.out.println("8. Exit");
            System.out.println("==========================================");
            System.out.print("Please select an option (1-8): ");
    }
    
        
    //Execute User's Option 
    private static void executeOption (String option){
        
        switch (option){
            case "1" -> {
                // Add method for the first option
                carByClient();   //Search cars rented by a Client.
                        }
            case "2" -> {
                // Add method for the second option
                incomeByCar();    //Total rental income by Car Type.
                        }
            case "3" -> {
                // Add method for the third option
                bookingClient();    //Clients with Minimum Bookings.
                        }
            case "4" -> {
                // Add method for the fourth option
                withoutBooking();    //Clients without Bookings
                        }
            case "5" -> {
                // Add method for the fifth option
                incomeByService();
                        }
            case "6" -> {
                // Add method for the sixth option
                updateCarPrice();
                        }
            case "7" -> {
                // Add method for the seventh option
                bookingsByYear();
                        }
            case "8" -> {
                System.out.println("Exiting program.");
                    }
            default -> {
                System.out.println("\nInvalid Input.");
                System.out.println("Select an option from 1 to 8: ");
            }
        }
    }
    
     
    //******** METHODS FROM 1 TO 7 ***********
    private static void carByClient(){    // Search cars rented by Client.
        String name;
        String sql1 = "SELECT Name FROM Customer";    //Retrives the "name" column from the "customers" table
//        
        try(PreparedStatement statement1 = con.prepareStatement(sql1)){      // create a PreparedStatement to execute the query, Ready to be filled
            ResultSet result1 = statement1.executeQuery();              //Execute the query and store the result
            System.out.println("Client List: ");
            
            while (result1.next()){                               // Continues loop while there are more row in the result set
                System.out.println(result1.getString("Name"));
            }
            System.out.println("---------------------");

        }catch(SQLException e){                                   // Catch and handle any SQL errors
            System.out.println("SQL Error -->");
            System.out.println(e.getMessage());                   // Error message
        }
        
        
        while(true){     // Infinite Loop until user types 'BACK'
            System.out.println("\nEnter the client name(or type 'BACK' to return to the Main Menu):");  //ASK the user to enter a client name or BACK
            name = myScan.nextLine().trim();   //read the user's input from the console
        
        // RETURN TO THE MAIN MENU
            if (name.equalsIgnoreCase("BACK")){      // Check if the user types BACK
                return;         //Exit the method
            }
            
        //AVOIDING EMPTY INPUT
            if (name.isEmpty() || !name.matches("[A-Za-z]+")){        // Prevents empty or whitespace-only input, and allows letters only
                System.out.println("\nInvalid input. It must contain only letters and cannot be empty.");    //Error message  
                System.out.println("Try again.");     //Error message
                continue;         // Restart the loop (request input again)
            }
//
            name = name.toUpperCase(); 
                   
        //-------- QUERY SQL ---------
        // Define the SQL query to find 
        String sql = "SELECT c.Name, cr.CarType "                 //Retrives the name of a customer and the car/s
                + "FROM CarRental cr "
                + "INNER JOIN Customer c ON cr.CustID = c.CustID "     //INNER JOIN ensures only customers with bookings are shown
                + "WHERE c.Name = ?";    // "?" mark the location where the input has to be insert, specific customer name

        try (PreparedStatement statement = con.prepareStatement(sql)){   // create a PreparedStatement to execute the query, Ready to be filled
            statement.setString(1, name);   //Replace the '?' placeholder with the entered name
            ResultSet result = statement.executeQuery(); //Execute the query and store the result
            
            System.out.println("\n--- RESULTS ----");
            
            if (result.next()){       //checks if ther is at least one result in DB, true
                System.out.println("Client: " + result.getString("Name")); //display the client's name only once
                
                do{     //Execute this block at least once
                    System.out.println("Car: " + result.getString("CarType")); //display the car type from the current row
                    System.out.println("-----------------");
                
                } while(result.next());    // Continues loop while there are more row in the result set
            } else {                     // if result.next() is false, no records were found
                System.out.println("No Bookings found for " + name);
            }
        
        // Catch and handle any SQL errors
        } catch (SQLException e) {     
            System.out.println("SQL Error -->");
            System.out.println(e.getMessage());
        }
        }
    }
    
    private static void incomeByCar(){         //Total income by CarType, no additional services
    
        String car;
        
        while (true){
            System.out.println("\n*** Sedan ***");
            System.out.println("*** SUV ***");
            System.out.println("*** Convertible ***");
            System.out.println("*** Truck ***");
            System.out.println("*** Hatchback ***");
            System.out.println("\nEnter the car Type (or type 'BACK' to return to the Main Menu): ");  //Prompt the user to enter a car type
            car = myScan.nextLine().trim();   //read the input
        
        // RETURN TO THE MAIN MENU
        if (car.equalsIgnoreCase("BACK")){
            return;       //Exits the method
        }
        
        //AVOIDING EMPTY INPUT
        if (car.isEmpty() || !car.matches("[A-Za-z ]+")){      //Check for empty, whitespace-only input or if input contains only letters
            System.out.println("\nInvalid Input. It must contain only letters and cannot be empty.");    //Error message  
            System.out.println("Try again.");    //Error message
            continue;       //Restarts the loop
        }
        
        car = car.toUpperCase();
        
        //-------- QUERY SQL ---------
        // Define the SQL query to find 
        String sql = "SELECT cd.CarType, cd.BaseRent, COUNT(cr.BookingID) AS totalReservation "   //COUNT calculates number of reservations
                + "FROM CarDetail cd "
                + "LEFT JOIN CarRental cr ON cd.CarType = cr.CarType "         //LEFT JOIN ensures car types apper even if they have no bookings
                + "WHERE cd.CarType = ? " 
//
                + "GROUP BY cd.CarType";               //Groups results by car type

        try (PreparedStatement statement = con.prepareStatement(sql)){   // create a PreparedStatement, Ready to be filled
            statement.setString(1, car);   //Replace the '?' placeholder with the actual car value
            ResultSet result = statement.executeQuery(); //Execute the query and store the result
            
            
            System.out.println("\n--- INCOME BY CAR TYPE ----");
            
            if (result.next()){     //checks if ther is at least one result in DB, true
                
                System.out.println("Car Type: " + result.getString("CarType")); //display the car type from the current row
                
                double baseRent = result.getDouble("BaseRent");
                int reservation = result.getInt("totalReservation");
                double totalIncome = baseRent * reservation;
                System.out.println("Total Rental Income: " + totalIncome); //display the total income
                System.out.println("Total clients: "+ reservation);
                System.out.println("-----------------");
                
            } else {    // if no results were found, notify the user
                System.out.println("No Bookings found for " + car);
            }
        
        // Catches and handles any SQL errors
        } catch (SQLException e) {     
            System.out.println("SQL Error -->");
            System.out.println(e.getMessage());
        }
        }
    }
    
    private static void bookingClient(){      // Clients with Minimum Bookings
    
        String bookings;      //Declares a variable to store user input
        
        while (true){        //Starts an infinite loop
            System.out.println("\nEnter the minimum number of bookings (or type 'BACK' to return to the Main Menu): ");  //Prompt the user to enter a number
            bookings = myScan.nextLine().trim();   //read the input, eliminates space. It avoids having to use ".trim()" on the "//AVOIDING EMPTY INPUT"
        
        // RETURN TO THE MAIN MENU
        if (bookings.equalsIgnoreCase("BACK")){
            return;      //Exits the method and return to the main menu
        }
        
        //AVOIDING EMPTY INPUT
//
        if (bookings.isEmpty() || !bookings.matches("[0-9]+")){      //Check if input is empty or if input contains only digits
            System.out.println("\nInvalid Input. It must contain only numbers and cannot be empty.");    //Error message  
            System.out.println("Try again.");    //Error message
            continue;     //Restarts the loop immediately
        }
                
        //-------- QUERY SQL ---------
        // Define the SQL query to find 
        String sql = "SELECT c.CustID, c.Name, COUNT(cr.CustID) AS totalReservation "        //Counts how many bookings each customer has made
                + "FROM Customer c "
                + "INNER JOIN CarRental cr ON c.CustID = cr.CustID "                  // Links customers with their bookings
                + "GROUP BY c.CustID "                                            //Groups results per customer
                + "HAVING COUNT(cr.CustID) >= ? ";                       //Filters customers with a minimum number of bookings

        try (PreparedStatement statement = con.prepareStatement(sql)){   // create a PreparedStatement, Ready to be filled or executes
            statement.setString(1, bookings);   //Replace the '?' placeholder with the actual input value
            ResultSet result = statement.executeQuery(); //Execute the SQL query and store the result in a ResultSet

            System.out.println("\n--- CLIENTS WITH "+ bookings +" OR MORE BOOKINGS ----");    //Prints a header showing the minimum booking filter used
            
            if (result.next()){       //checks if ther is at least one result in DB, true
                do{                          //Execute this block at least once
                    System.out.print("ID: "+ result.getInt("CustID") + " | ");
                    System.out.print("Client: " + result.getString("Name") + " | "); 
//
                    System.out.println("Total: "+ result.getInt("totalreservation"));
                System.out.println("----------------------------------------------------");
                
                } while (result.next());  // Continues loop while there are more row in the result set
                
            } else {      // if result.next() is false, no records were found
                System.out.println("No Clients have " + bookings + " or more bookings.");
            }
        
        // Catch and handle any SQL error
        } catch (SQLException e) {     
            System.out.println("SQL Error -->");
            System.out.println(e.getMessage());
        }
        }
    }
    
    private static void withoutBooking(){      // Clients without bookings

        while(true){         //Infinite loop to allow repeating or returning to menu
        //-------- QUERY SQL ---------
        // Defines the SQL query to find 
        String sql = "SELECT c.CustID, c.Name, c.CustAddress "     //Retrieves customers who have never made a booking
                + "FROM Customer c "                                         
                + "WHERE c.CustID NOT IN (SELECT CustID FROM CarRental) ";    //NOT IN excludes those customers from the result
                                                                            //SubQuery selects all customer that have bookings
        
        try (PreparedStatement statement = con.prepareStatement(sql)){      //Creates a PreparedStatement, prepares SQL query for execution
        ResultSet result = statement.executeQuery();  //   Execute de SQL query and stores result set
        
        System.out.println("\n--- CLIENTS WITHOUT RESERVATIONS ---");
        System.out.println(" ID |  Name  |     Customer Address");
        System.out.println("------------------------------------------------");
        
        if (result.next()){    //Checks if there is at least one result 
            do{                       //Executes this block at least once
            System.out.println(result.getInt("CustID") + " | "         //Prints one row per client
                    + result.getString("Name") + " | " 
                    + result.getString("CustAddress"));
            System.out.println("------------------------------------------------");
        
            } while (result.next());    //Continues Loop while there are more row in the result set

        } else {               //if result.next() is false, no records were found
            System.out.println("Clients have at least 1 reservation.");
        }
        
            //I put the option to return after the result of the query, NO before...
        System.out.println("\nType 'BACK' to return to the Main Menu)");     //Asks the user to type 'BACK' to return to the main menu
        String input = myScan.nextLine().trim();   // Read the input
        
        //RETURN TO THE MAIN MENU
        if (input.equalsIgnoreCase("BACK")){
            return;     //Exits the method and return to main menu
        }
////        
        //AVOIDING EMPTY INPUT
        if (input.isEmpty() || input.matches("[A-Za-z0-9 ]+")){    //Validates input only LETTERS/NUMBERS
            System.out.println("\nInvalid Input. You must type 'BACK' to return to the Main Menu.");    // Error message
            System.out.println("Try again");    // Error message
        }
        } catch (SQLException e){
            System.out.println("SQL Error --> ");
            System.out.println(e.getMessage());
        }
        }
    }   
    
    private static void incomeByService(){       //Total income by Additional Service.
        
        String service;
        
        while(true){
            System.out.println("\n*** GPS ***");     //Car Type options
            System.out.println("*** Child Seat ***");
            System.out.println("*** Extra Driver ***");
            System.out.println("*** Wash & Vacuum ***");
            System.out.println("\nEnter the name of the service (or type 'BACK' to return to the Main Menu): "); //Prompt the user to enter a service type
            service = myScan.nextLine().trim();  //read the input
            
            
            // RETURN TO THE MAIN MENU
            if (service.equalsIgnoreCase("BACK")){ 
                return;     // Exits the method
            }
            
            //AVOIDING EMPTY INPUT
            if (service.isEmpty() || !service.matches("[A-Za-z &]+")){    //Checks for empty input or invalid characters
                System.out.println("Invalid Input. It must contain only letters and cannot be empty.");    //Error message  
                System.out.println("Try again.");    //Error message
                continue;
            }
            
            service = service.trim().toUpperCase();   //Cleans input and standardizes format
            
        //-------- QUERY SQL ---------
        // Define the SQL query to find
        String sql = "SELECT sd.ServiceName, sd.ServiceCharge, COUNT(sb.ServiceName) AS totalService "    //COUNTS the number of bookings
                + "FROM ServiceDetail sd "                                                //List of all available services                      
                + "LEFT JOIN ServiceBooking sb ON sd.ServiceName = sb.ServiceName "       //Keeps all services even if they have no bookings
                + "WHERE sd.ServiceName = ? "                                             //Filters by the service entered 
                + "GROUP BY sd.ServiceName, sd.ServiceCharge";                            //Groups results to calculate total bookings per service
            
            try (PreparedStatement statement = con.prepareStatement(sql)){  //Creates a PreparedStatement, prepares SQL query for execution 
                statement.setString(1, service);       //Replaces "?" with user input         
                ResultSet result = statement.executeQuery();    // Executes query and stores result
            
                System.out.println("\n--- TOTAL INCOME FROM THE "+ service +" SERVICE ---");
                
                if (result.next()){    //Checks if there is at least one result 
                    
                    int totalService = result.getInt("totalService");     //Number of bookings fot this service
                    double serviceCharge = result.getDouble("ServiceCharge");   //price of the service
                    double totalIncome = totalService * serviceCharge;    //Calculates total income

                    System.out.println("Service: " + result.getString("ServiceName"));  //Retrieves service name from result
                    System.out.println("Total Income: " + totalIncome);
                    System.out.println("Total Bookings: "+ totalService);
                    System.out.println("------------------------");
                    
                    
                } else {    //message when no data exists
                    System.out.println("Service does not exist in the system.");
                }
                
                //catches and handles 
            } catch (SQLException e){    
            System.out.println("SQL Error --> ");
            System.out.println(e.getMessage());  //error message
        }
        }
    
        
    }   
    
    private static void updateCarPrice(){     // Update base price of a car type
        String car;
        while(true){     //Infinite loop to allow multiple updates or return to main menu
            System.out.println("\n*** Sedan ***");
            System.out.println("*** SUV ***");
            System.out.println("*** Convertible ***");
            System.out.println("*** Truck ***");
            System.out.println("*** Hatchback ***");
            System.out.println("\nEnter the car type (or type 'BACK' to return to the Main Menu): ");  //Prompt the user to enter a car type
            car = myScan.nextLine().trim();
        
        
        //RETURN TO THE MAIN MENU
        if (car.equalsIgnoreCase("BACK")){
            return;     //Exits the method
        }
        
        //AVOIDING EMPTY INPUT
        if (car.isEmpty() || !car.matches("[A-Za-z ]+")){    //Posibility of car with 2 words, checks if input is empty, contains whitespace-only or invalid characters
            System.out.println("\nInvalid Input. It must contain only letters and cannot be empty.");    //Error message  
            System.out.println("Try again.");    //Error message
            continue;
        }
        car = car.trim().toUpperCase(); //Normalises input format (removes spaces and conver to uppercase)
        
        //DISPLAY CURRENT PRICES
        String sql = "SELECT CarType, BaseRent "         //Retrieves the base price of a specific car type
                + "FROM CarDetail "            
                + "WHERE CarType = ?";                   //Used before updating or displaying current price

        try(PreparedStatement statement = con.prepareStatement(sql)){   //Creates a PreparedStatement, prepares SQL query for execution 
            statement.setString(1, car);   //Replaces parameter with user input
            ResultSet result = statement.executeQuery();    //Executes query and stores result set
            
            System.out.println("\n--- CURRENT BASE PRICE ---");
            System.out.println("-------------------------------------");
            
            if(result.next()){
                System.out.println("Car Type: " + result.getString("CarType"));
                System.out.println("Current Price: " + result.getDouble("BaseRent"));
                
            } else {  //Message when no matching records is found
                System.out.println("That Car Type does not exists.");
                continue;   //Restart the loop
            }
            
        } catch (SQLException e){    //handles SQL database errors
            System.out.println("SQL -->");
            System.out.println(e.getMessage());
        }
        
       
        //UPDATE BASE PRICE

        System.out.println("\nDo you want to update the Base Price? (Y/N)"); //Ask user for confirmation
        String answer = myScan.nextLine().trim().toUpperCase();  //reads and normalises input
        
        if (answer.equals("Y")){
            
            double newPrice = -1;
                
            //VALIDATES THE CONDITION "NO NEGATIVE VALUES"
            while (true){     //Loop to validates an acceptable input
                    
                System.out.println("\nEnter new Base Price (or type 'BACK' to return to the Main Menu): ");
                String input = myScan.nextLine().trim();
                    
                //BACK OPTION
                if (input.equalsIgnoreCase("BACK")){
                    return; // exits the methods
                }
                    
                // EMPTY OR SPACE VALIDATION
                if (input.isEmpty() || input.contains(" ")){
                    System.out.println("Invalid Input. Value cannot be empty or contain spaces");
                    continue;    //RESTART LOOP
                }
                    
                //VALIDATES THE INPUT DOUBLE, JUST NUMBERS
                try {
                    newPrice = Double.parseDouble(input);   //converts string input to double
                        
                    if (newPrice <= 0){         //Reject invalid numeric values
//
                        System.out.println("Negative numbers are not accepted.");
                        System.out.println("THIS COMPANY DOES NOT GIVE AWAY CARS.");
                        System.out.println("Try again.");
                        continue;       //RESTART LOOP
                    }
        
                    break;  //Exits the loop and continues with the valid input
                        
                    } catch (NumberFormatException e){    //handles non-numeric input
                        System.out.print("Invalid Input. Just numbers are accepted: ");
                    }
               
////                    
                //--- EXECUTES THE UPDATE QUERY
                String usql = "UPDATE CarDetail "       //Updates the base rental price
                        + "SET BaseRent = ? "           //SET indicates which column to modify, Parameter for new price
                        + "WHERE CarType = ?";          //Parameter identifies which car type to update
                
                try(PreparedStatement ustatement = con.prepareStatement(usql)){
                    ustatement.setDouble(1, newPrice);   //sets parameters for update query
                    ustatement.setString(2, car);
                    ustatement.executeUpdate();   //Executes UPDATE, INSERT or DELETE statements
                    
                System.out.println("\n*** BASE PRICE WAS UPDATED SUCCESFULLY ***");
                    
                    
                } catch (SQLException e){   //handles SQL errors during update
                    System.out.println("\nSQL Error --> ");
                    System.out.println(e.getMessage());  
                }
            }
            
        } else if (answer.equals("N")) {
            return;        //Cancels operation and returns to main menu

        } else {
            System.out.println("Invalid Input. Select Y or N "); // handles invalid confirmation input
        }
        }
    }
        
    private static void bookingsByYear() {    //
        
        String year;
        
        while(true){
            System.out.println("\nEnter a year from 2023 onwards (or type 'BACK' to return to the Main Menu)"); //Prompt the user to enter a year input
            year = myScan.nextLine().trim();            
            
            if (year.equalsIgnoreCase("BACK")){
                return;    //Exits the method and return to the main menu
            }
            
            //AVOIDING EMPTY INPUT
            if (year.isEmpty() || !year.matches("[0-9]+")){      //Check if input is empty or if input contains only digits
                System.out.println("\nInvalid Input. It must contain only integer numbers and cannot be empty.");    //Error message  
                System.out.println("Try again.");    //Error message
                continue;     //Restarts the loop immediately
            }
            
            int yearInt = Integer.parseInt(year);    //Converts to integer for range validation
            if(yearInt <2023){     // Condition, Input must be 2023 or later
                System.out.println("Year must be 2023 or later.");
                continue;    //Restart the loop, try again.
            }
            
            String sql = "SELECT cr.CustID, c.Name, cr.DateBooking "    //Retrives all bookings made in a specific year
                    + "FROM CarRental cr "
                    + "INNER JOIN Customer c ON c.CustID = cr.CustID "         //INNER JOIN links bookings with customer details
                    + "WHERE YEAR(cr.DateBooking) = ? ";             //YEAR() extracts the year from the booking date
            
            try (PreparedStatement statement = con.prepareStatement(sql)){     //Creates a PreparedStatement, prepares SQL query for execution 
                statement.setInt(1, yearInt);               //Replaces parameter with user input
                ResultSet result = statement.executeQuery();    //Executes query and stores result set
                
                
                System.out.println("\n--- BOOKINGS IN THE YEAR " + yearInt + "---");
                System.out.println("--------------------------------------------");
                System.out.println("ID  |  Name  |  Date of Booking     ");
                    
                int total = 0;     //Counter for total bookings
                
                if (result.next()){      //Checks if there is at least one result
                    
                    do{          //Executes at least once and continues while there are rows
                        System.out.println(result.getInt("CustID") + " | "
                                + result.getString("Name") + " | "
                                + result.getString("DateBooking"));
                        total++;   //increments booking counter
                 
                    } while(result.next());    //Continuous until no more rows
                
                System.out.println("--------------------------------------------");
                System.out.println("Total Bookings in the year "+ yearInt +": " + total);
    
                } else {     //if result.next() is false, no data found
                    System.out.println("No reservations found for this year.");
                }
                
            } catch (SQLException e) {    // Handles SQL errors
                System.out.println("SQL Error --> ");
                System.out.println(e.getMessage());
            }
            
        }  
    }      
    
}
    
