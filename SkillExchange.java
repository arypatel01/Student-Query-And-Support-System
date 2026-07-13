import java.sql.*;
import java.util.Scanner;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

class main{
    static int currentStudentId = -1;
    static Student loggedInStudent = null;
    public static void main(String[] args) throws SQLException {
//        Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/skillbridge", "root", "");
        Scanner sc = new Scanner(System.in);
        Login obj = new Login();
        Validations vObj = new Validations();
        int choice = 0;
        while (true) {
            System.out.println("\n\n========================== WELCOME TO SKILLBRIDGE ==========================");
            System.out.println("         SkillBridge - A Skill Exchange Platform for Students");
            System.out.println("===========================================================================");
            System.out.println("  1. Admin Login");
            System.out.println("  2. Student Signup");
            System.out.println("  3. Student Login");
            System.out.println("  4. Forgot Password");
            System.out.println("  5. Exit");
            System.out.println("---------------------------------------------------------------------------");

            System.out.println("Enter Choice: ");
            choice = vObj.getValidInteger();

            switch (choice){
                case 1 ->{
                    if( obj.handleAdminLogin()){

                    }
                }
                case 2 ->{
                    obj.registerStudent();
                }
                case 3 ->{
                    if(obj.handleStudentLogin()){
                        loggedInStudent.studentPortal();
                    }
                }
                case 4 ->{
//                    System.out.println("Enter Email: ");
                    sc.nextLine();
                    String email = null;
                    while(true){
                        System.out.println("Enter Email: ");
                        String temp = sc.nextLine();
                        if(vObj.isValidEmail(temp)){
                            email = temp;
                            break;
                        }
                        else{
                            System.out.println("Enter Valid Email!!!");
                        }
                    }
                    obj.handleForgotPassword(email);
                }
                case 5 -> {
                    System.out.println("Thanks For Visiting our Platform!!!");
                    System.exit(0);
                }
                default -> {
                    System.out.println("Enter Valid Choice !!!");
                }
            }
        }
    }

}

class Login{
    Scanner sc = new Scanner(System.in);
    Validations obj = new Validations();
    boolean handleAdminLogin() throws SQLException {
        Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/skillbridge", "root", "");
        sc.nextLine();
        String email ;
        while(true){
            System.out.println("Enter Email: ");
            String temp = sc.nextLine();
            if(obj.isValidEmail(temp)){
                email = temp;
                break;
            }
        }

        String Password ;

        while(true){
            System.out.println("Enter Password: ");
            String temp = sc.nextLine();
            if(temp != null){
                Password = temp;
                break;
            }
        }

        Password = obj.hashPassword(Password);

        String query = "SELECT * FROM admins WHERE email = ? AND password = ?";

        PreparedStatement preparedStatement = connection.prepareStatement(query);

        preparedStatement.setString(1, email);
        preparedStatement.setString(2, Password);

        ResultSet resultSet = preparedStatement.executeQuery();

        if (resultSet.next()) {
            System.out.println("\nLogin Successful!");
            return true;
        } else {
            System.out.println("\nInvalid Email or Password!");
        }

        resultSet.close();
        preparedStatement.close();
        connection.close();
        return false;
    }
    boolean handleStudentLogin() throws SQLException {

        Connection connection = DBConnection.getConnection();

        sc.nextLine();

        String email;

        while (true) {

            System.out.print("Enter Email : ");
            email = sc.nextLine().trim();

            if (obj.isValidEmail(email)) {
                break;
            }

            System.out.println("Invalid Email Format.");
        }

        String password;

        while (true) {

            System.out.print("Enter Password : ");
            password = sc.nextLine();

            if (password.isBlank()) {
                System.out.println("Password cannot be empty.");
                continue;
            }

            break;
        }

        password = obj.hashPassword(password);

        String query = """
            SELECT student_id,name,email,branch,phone,average_rating,total_sessions
            FROM Students
            WHERE email=? AND password=?
            """;

        PreparedStatement ps = connection.prepareStatement(query);

        ps.setString(1, email);
        ps.setString(2, password);

        ResultSet rs = ps.executeQuery();

        if (rs.next()) {

            main.currentStudentId = rs.getInt(1);

            String name = rs.getString(2);
            String emailId = rs.getString(3);
            String Branch = rs.getString(4);
            String phone = rs.getString(5);
            double rating = rs.getDouble(6);
            int sessions = rs.getInt(7);

            main.loggedInStudent = new Student(main.currentStudentId,name,emailId,Branch,phone,rating,sessions);

            System.out.println("\n========================================");
            System.out.println("Login Successful!");
            System.out.println("Welcome " + name);
            System.out.println("Student ID : " + main.currentStudentId);
            System.out.println("========================================");
            return true;

        } else {

            System.out.println("\nInvalid Email or Password.");

        }

        rs.close();
        ps.close();
        connection.close();
        return false;
    }
    void registerStudent() throws SQLException {

        Connection connection = DBConnection.getConnection();

        sc.nextLine();
        String name;
        while (true) {

            System.out.print("Enter Name : ");
            name = sc.nextLine().trim();

            if (obj.isValidName(name)) {
                break;
            }

            System.out.println("Invalid Name.");
            System.out.println("Name must contain only letters and spaces and be at least 3 characters long.");
        }

        String email;

        while (true) {

            System.out.print("Enter Email : ");
            email = sc.nextLine().trim();

            if (!obj.isValidEmail(email)) {
                System.out.println("Invalid Email.");
                continue;
            }

            PreparedStatement checkEmail = connection.prepareStatement(
                    "SELECT student_id FROM Students WHERE email=?");

            checkEmail.setString(1, email);

            ResultSet rs = checkEmail.executeQuery();

            if (rs.next()) {
                System.out.println("Email already registered.");
            } else {
                break;
            }

            rs.close();
            checkEmail.close();
        }

        String password;

        while (true) {

            System.out.print("Enter Password : ");
            password = sc.nextLine();

            if (password.length() < 8) {
                System.out.println("Password must be at least 8 characters.");
                continue;
            }

            break;
        }

        password = obj.hashPassword(password);

        String branch;

        while (true) {

            System.out.println("""
                Select Branch
                1. Computer Engineering
                2. Information Technology
                3. Mechanical
                4. Civil
                5. Electrical
                6. Electronics
                """);

            int choice = new Validations().getValidInteger();
            sc.nextLine();

            switch (choice) {
                case 1 -> {
                    branch = "Computer Engineering";
                    break;
                }
                case 2 -> {
                    branch = "Information Technology";
                    break;
                }
                case 3 -> {
                    branch = "Mechanical";
                    break;
                }
                case 4 -> {
                    branch = "Civil";
                    break;
                }
                case 5 -> {
                    branch = "Electrical";
                    break;
                }
                case 6 -> {
                    branch = "Electronics";
                    break;
                }
                default -> {
                    System.out.println("Invalid Choice.");
                    continue;
                }
            }
            break;
        }

        String phone;

        while (true) {

            System.out.print("Enter Phone Number : ");
            phone = sc.nextLine();

            if (phone.length() != 10) {
                System.out.println("Phone number must contain 10 digits.");
                continue;
            }

            boolean valid = true;

            for (int i = 0; i < phone.length(); i++) {
                if (!Character.isDigit(phone.charAt(i))) {
                    valid = false;
                    break;
                }
            }

            if (!valid) {
                System.out.println("Invalid Phone Number.");
                continue;
            }

            break;
        }

        System.out.print("Enter Security Question : ");
        String securityQuestion = sc.nextLine();

        System.out.print("Enter Security Answer : ");
        String securityAnswer = sc.nextLine();

        securityAnswer = obj.hashPassword(securityAnswer);

        String query = """
            INSERT INTO Students
            (name,email,password,branch,phone,security_question,security_answer)
            VALUES(?,?,?,?,?,?,?)
            """;

        PreparedStatement ps = connection.prepareStatement(query);

        ps.setString(1, name);
        ps.setString(2, email);
        ps.setString(3, password);
        ps.setString(4, branch);
        ps.setString(5, phone);
        ps.setString(6, securityQuestion);
        ps.setString(7, securityAnswer);

        int rows = ps.executeUpdate();

        if (rows > 0) {
            System.out.println("\nStudent Registered Successfully.");
        } else {
            System.out.println("\nRegistration Failed.");
        }

        ps.close();
        connection.close();
    }
    void handleForgotPassword(String email) throws SQLException {

        Connection connection = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/skillbridge",
                "root",
                "");

        PreparedStatement ps = connection.prepareStatement(
                "SELECT security_question, security_answer FROM Students WHERE email = ?");

        ps.setString(1, email);

        ResultSet rs = ps.executeQuery();

        if (!rs.next()) {
            System.out.println("No student found with this email.");

            rs.close();
            ps.close();
            connection.close();
            return;
        }

        String securityQuestion = rs.getString("security_question");
        String dbAnswer = rs.getString("security_answer");

        System.out.println("\nSecurity Question:");
        System.out.println(securityQuestion);

        System.out.print("Enter Security Answer: ");
        String answer = sc.nextLine();

        answer = obj.hashPassword(answer);

        if (!answer.equals(dbAnswer)) {

            System.out.println("Incorrect Security Answer.");

            rs.close();
            ps.close();
            connection.close();
            return;
        }

        String newPassword;

        while (true) {

            System.out.print("Enter New Password: ");
            newPassword = sc.nextLine();

            if (newPassword.length() < 8) {
                System.out.println("Password must contain at least 8 characters.");
                continue;
            }

            System.out.print("Confirm Password: ");
            String confirmPassword = sc.nextLine();

            if (!newPassword.equals(confirmPassword)) {
                System.out.println("Passwords do not match.");
                continue;
            }

            break;
        }

        newPassword = obj.hashPassword(newPassword);

        PreparedStatement update = connection.prepareStatement(
                "UPDATE Students SET password = ? WHERE email = ?");

        update.setString(1, newPassword);
        update.setString(2, email);

        int rows = update.executeUpdate();

        if (rows > 0) {
            System.out.println("\nPassword Changed Successfully.");
        } else {
            System.out.println("\nFailed to Change Password.");
        }

        update.close();
        rs.close();
        ps.close();
        connection.close();
    }
}

class Validations{
     boolean isValidEmail(String email) {

        if (email == null || email.length() == 0) {
            return false;
        }

        int atIndex = email.indexOf('@');
        int lastAtIndex = email.lastIndexOf('@');

        // There should be exactly one '@'
        if (atIndex == -1 || atIndex != lastAtIndex) {
            return false;
        }

        // '@' should not be the first or last character
        if (atIndex == 0 || atIndex == email.length() - 1) {
            return false;
        }

        // Find '.' after '@'
        int dotIndex = email.indexOf('.', atIndex);

        // '.' must exist after '@'
        if (dotIndex == -1) {
            return false;
        }

        // '.' should not be immediately after '@'
        if (dotIndex == atIndex + 1) {
            return false;
        }

        // At least 2 characters after '.'
        if (dotIndex >= email.length() - 2) {
            return false;
        }

        return true;
    }
    boolean isValidName(String name) {

        if (name == null) {
            return false;
        }

        name = name.trim();

        if (name.length() < 3) {
            return false;
        }

        for (int i = 0; i < name.length(); i++) {

            char ch = name.charAt(i);

            if (!Character.isLetter(ch) && ch != ' ') {
                return false;
            }
        }

        return true;
    }
    String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");

            byte[] hashBytes = md.digest(password.getBytes());

            StringBuilder hash = new StringBuilder();

            for (byte b : hashBytes) {
                hash.append(String.format("%02x", b));
            }

            return hash.toString();

        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    int getValidInteger() {
        Scanner sc = new Scanner(System.in);
        while (true) {

            try {
                int value = Integer.parseInt(sc.nextLine().trim());

                return value;

            } catch (NumberFormatException e) {

                System.out.println("Invalid Input. Please enter a valid integer.");

            }

        }
    }

}


class Student {

    private int studentId;
    private String name;
    private String email;
    private String branch;
    private String phone;
    private double averageRating;
    private int totalSessions;

    public Student(int studentId, String name, String email,
                   String branch, String phone,
                   double averageRating, int totalSessions) {

        this.studentId = studentId;
        this.name = name;
        this.email = email;
        this.branch = branch;
        this.phone = phone;
        this.averageRating = averageRating;
        this.totalSessions = totalSessions;
    }

    public int getStudentId() {
        return studentId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getBranch() {
        return branch;
    }

    public String getPhone() {
        return phone;
    }

    public double getAverageRating() {
        return averageRating;
    }

    public int getTotalSessions() {
        return totalSessions;
    }

    @Override
    public String toString() {
        return "\nStudent ID      : " + studentId +
                "\nName            : " + name +
                "\nEmail           : " + email +
                "\nBranch          : " + branch +
                "\nPhone           : " + phone +
                "\nAverage Rating  : " + averageRating +
                "\nTotal Sessions  : " + totalSessions;
    }

    void studentPortal() throws SQLException {

        Scanner sc = new Scanner(System.in);

        while (true) {

            System.out.println("\n\n===================== STUDENT DASHBOARD =====================");
            System.out.println("Welcome : " + getName());
            System.out.println("Student ID : " + getStudentId());
            System.out.println("=============================================================");
            System.out.println("1. View Profile");
            System.out.println("2. Edit Profile");
            System.out.println("3. Learning Module");
            System.out.println("4. Top Rated Students");
            System.out.println("5. Q&A Forum");
            System.out.println("6. Logout");
            System.out.println("=============================================================");

            System.out.print("Enter Choice : ");
            int choice = sc.nextInt();

            switch (choice) {

                case 1 -> {
                    viewProfile();
                }

                case 2 -> {
                     editProfile();
                }

                case 3 -> {
                    new LearningModule().learningRequestMenu();
                }

                case 4 -> {
                     topRatedStudents();
                }

                case 5 -> {
                    new questionAnswerForum().questionAnswerForum();
                }
                case 6 -> {

                    System.out.println("\nLogged Out Successfully.");

                    main.loggedInStudent = null;
                    main.currentStudentId = -1;

                    return;
                }

                default -> System.out.println("Invalid Choice.");
            }
        }
    }
    void viewProfile() {

        System.out.println("\n\n==================== MY PROFILE ====================");

        System.out.println("Student ID      : " + studentId);
        System.out.println("Name            : " + name);
        System.out.println("Email           : " + email);
        System.out.println("Branch          : " + branch);
        System.out.println("Phone           : " + phone);
        System.out.printf("Average Rating  : %.2f\n", averageRating);
        System.out.println("Total Sessions  : " + totalSessions);

        System.out.println("====================================================");
    }
    void editProfile() throws SQLException {

        Scanner sc = new Scanner(System.in);
        Validations obj = new Validations();
        Connection connection = DBConnection.getConnection();

        while (true) {

            System.out.println("\n========== EDIT PROFILE ==========");
            System.out.println("1. Change Name");
            System.out.println("2. Change Email");
            System.out.println("3. Change Branch");
            System.out.println("4. Change Phone");
            System.out.println("5. Back");
            System.out.println("==================================");

            System.out.print("Enter Choice : ");
            int choice = new Validations().getValidInteger();
            sc.nextLine();

            switch (choice) {

                case 1 -> {

                    String newName;

                    while (true) {

                        System.out.print("Enter Name : ");
                        newName = sc.nextLine().trim();

                        if (!obj.isValidName(newName)) {
                            System.out.println("Invalid Name.");
                            System.out.println("Name must contain only letters and spaces and be at least 3 characters long.");
                            continue;
                        }

                        if (newName.equalsIgnoreCase(name)) {
                            System.out.println("New name cannot be the same as the current name.");
                            continue;
                        }

                        break;
                    }

                    PreparedStatement ps = connection.prepareStatement(
                            "UPDATE Students SET name=? WHERE student_id=?");

                    ps.setString(1, newName);
                    ps.setInt(2, studentId);

                    if (ps.executeUpdate() > 0) {
                        name = newName;
                        System.out.println("Name Updated Successfully.");
                    }

                    ps.close();
                }

                case 2 -> {

                    String newEmail;

                    while (true) {

                        System.out.print("Enter New Email : ");
                        newEmail = sc.nextLine();

                        if (!obj.isValidEmail(newEmail)) {
                            System.out.println("Invalid Email.");
                            continue;
                        }

                        PreparedStatement check = connection.prepareStatement(
                                "SELECT student_id FROM Students WHERE email=?");

                        check.setString(1, newEmail);

                        ResultSet rs = check.executeQuery();

                        if (rs.next()) {
                            System.out.println("Email Already Exists.");
                            rs.close();
                            check.close();
                            continue;
                        }

                        rs.close();
                        check.close();

                        break;
                    }

                    PreparedStatement ps = connection.prepareStatement(
                            "UPDATE Students SET email=? WHERE student_id=?");

                    ps.setString(1, newEmail);
                    ps.setInt(2, studentId);

                    if (ps.executeUpdate() > 0) {
                        email = newEmail;
                        System.out.println("Email Updated Successfully.");
                    }

                    ps.close();
                }

                case 3 -> {

                    String newBranch;

                    while (true) {

                        System.out.println("""
                            1. Computer Engineering
                            2. Information Technology
                            3. Mechanical
                            4. Civil
                            5. Electrical
                            6. Electronics
                            """);

                        int ch = new Validations().getValidInteger();
                        sc.nextLine();

                        switch (ch) {

                            case 1 -> newBranch = "Computer Engineering";
                            case 2 -> newBranch = "Information Technology";
                            case 3 -> newBranch = "Mechanical";
                            case 4 -> newBranch = "Civil";
                            case 5 -> newBranch = "Electrical";
                            case 6 -> newBranch = "Electronics";
                            default -> {
                                System.out.println("Invalid Choice.");
                                continue;
                            }
                        }

                        PreparedStatement ps = connection.prepareStatement(
                                "UPDATE Students SET branch=? WHERE student_id=?");

                        ps.setString(1, newBranch);
                        ps.setInt(2, studentId);

                        if (ps.executeUpdate() > 0) {
                            branch = newBranch;
                            System.out.println("Branch Updated Successfully.");
                        }

                        ps.close();
                        break;
                    }
                }

                case 4 -> {

                    String newPhone;

                    while (true) {

                        System.out.print("Enter New Phone : ");
                        newPhone = sc.nextLine();

                        if (newPhone.length() != 10) {
                            System.out.println("Phone must contain 10 digits.");
                            continue;
                        }

                        boolean valid = true;

                        for (int i = 0; i < newPhone.length(); i++) {

                            if (!Character.isDigit(newPhone.charAt(i))) {
                                valid = false;
                                break;
                            }
                        }

                        if (!valid) {
                            System.out.println("Invalid Phone Number.");
                            continue;
                        }

                        break;
                    }

                    PreparedStatement ps = connection.prepareStatement(
                            "UPDATE Students SET phone=? WHERE student_id=?");

                    ps.setString(1, newPhone);
                    ps.setInt(2, studentId);

                    if (ps.executeUpdate() > 0) {
                        phone = newPhone;
                        System.out.println("Phone Updated Successfully.");
                    }

                    ps.close();
                }

                case 5 -> {

                    connection.close();
                    return;
                }

                default -> System.out.println("Invalid Choice.");
            }
        }
    }
    void topRatedStudents() throws SQLException {

        Connection connection = DBConnection.getConnection();

        PreparedStatement ps = connection.prepareStatement("""
            SELECT
                student_id,
                name,
                branch,
                average_rating,
                total_sessions
            FROM Students
            WHERE total_sessions > 0
            ORDER BY average_rating DESC,
                     total_sessions DESC
            LIMIT 10
            """);

        ResultSet rs = ps.executeQuery();

        boolean found = false;
        int rank = 1;

        System.out.println("\n============= TOP 10 RATED STUDENTS =============");

        while (rs.next()) {

            found = true;

            System.out.println("\n----------------------------------------------");
            System.out.println("Rank            : " + rank++);
            System.out.println("Student ID      : " + rs.getInt("student_id"));
            System.out.println("Name            : " + rs.getString("name"));
            System.out.println("Branch          : " + rs.getString("branch"));
            System.out.printf("Average Rating  : %.2f%n", rs.getDouble("average_rating"));
            System.out.println("Total Sessions  : " + rs.getInt("total_sessions"));
            System.out.println("----------------------------------------------");
        }

        if (!found) {
            System.out.println("\nNo Rated Students Found.");
        }

        rs.close();
        ps.close();
        connection.close();
    }
}

class questionAnswerForum{
    void questionAnswerForum() throws SQLException {

        Scanner sc = new Scanner(System.in);

        while (true) {

            System.out.println("\n\n====================== Q&A FORUM ======================");
            System.out.println("1. Ask Question");
            System.out.println("2. View All Questions");
            System.out.println("3. Answer a Question");
            System.out.println("4. View Answers");
            System.out.println("5. My Questions");
            System.out.println("6. Delete My Question");
            System.out.println("7. Back");
            System.out.println("=======================================================");

            System.out.print("Enter Choice : ");

            int choice = new Validations().getValidInteger();
            sc.nextLine();

            switch (choice) {

                case 1 -> {
                    askQuestion();
                }

                case 2 -> {
                    viewAllQuestions();
                }

                case 3 -> {
                    answerQuestion();
                }

                case 4 -> {
                    viewAnswers();
                }

                case 5 -> {
                    myQuestions();
                }

                case 6 -> {
                    deleteMyQuestion();
                }

                case 7 -> {
                    return;
                }

                default -> {
                    System.out.println("Invalid Choice.");
                }
            }
        }
    }
    void askQuestion() throws SQLException {

        Scanner sc = new Scanner(System.in);
        Connection connection = DBConnection.getConnection();

        String title;

        while (true) {

            System.out.print("Enter Question Title : ");
            title = sc.nextLine().trim();

            if (title.length() < 5) {
                System.out.println("Title must contain at least 5 characters.");
                continue;
            }

            if (title.length() > 200) {
                System.out.println("Title is too long.");
                continue;
            }

            break;
        }

        String body;

        while (true) {

            System.out.print("Enter Question Description : ");
            body = sc.nextLine().trim();

            if (body.length() < 10) {
                System.out.println("Description must contain at least 10 characters.");
                continue;
            }

            break;
        }

        String query = """
            INSERT INTO Questions
            (asked_by_student_id,title,body)
            VALUES(?,?,?)
            """;

        PreparedStatement ps = connection.prepareStatement(query);

        ps.setInt(1, main.loggedInStudent.getStudentId());
        ps.setString(2, title);
        ps.setString(3, body);

        int rows = ps.executeUpdate();

        if (rows > 0) {
            System.out.println("\nQuestion Posted Successfully.");
        }
        else {
            System.out.println("\nFailed To Post Question.");
        }
        addHistory(main.loggedInStudent.getName()
                + " (Student ID : " + main.loggedInStudent.getStudentId() + ")"
                + " asked a question."
                + " Title : \"" + title + "\"");

        ps.close();
        connection.close();
    }

    void viewAllQuestions() throws SQLException {

        Connection connection = DBConnection.getConnection();

        String query = """
            SELECT
                q.question_id,
                q.title,
                q.body,
                s.name,
                q.created_at
            FROM Questions q
            JOIN Students s
            ON q.asked_by_student_id = s.student_id
            ORDER BY q.created_at DESC
            """;

        PreparedStatement ps = connection.prepareStatement(query);

        ResultSet rs = ps.executeQuery();

        boolean found = false;

        System.out.println("\n==================== ALL QUESTIONS ====================");

        while (rs.next()) {

            found = true;

            System.out.println("\n------------------------------------------------------");
            System.out.println("Question ID : " + rs.getInt("question_id"));
            System.out.println("Title       : " + rs.getString("title"));
            System.out.println("Description : " + rs.getString("body"));
            System.out.println("Asked By    : " + rs.getString("name"));
            System.out.println("Asked On    : " + rs.getTimestamp("created_at"));
            System.out.println("------------------------------------------------------");
        }

        if (!found) {
            System.out.println("\nNo Questions Available.");
        }

        rs.close();
        ps.close();
        connection.close();
    }

    void answerQuestion() throws SQLException {

        Scanner sc = new Scanner(System.in);
        Connection connection = DBConnection.getConnection();

        connection.setAutoCommit(false);

        viewAllQuestions();
        System.out.println("\n================ Answer Question ================");

        int questionId;
        int questionOwnerId = 0;
        int answerId = 0;
        String questionTitle = "";

        while (true) {

            System.out.print("Enter Question ID : ");

            if (!sc.hasNextInt()) {
                System.out.println("Invalid Question ID.");
                sc.nextLine();
                continue;
            }

            questionId = new Validations().getValidInteger();
            sc.nextLine();

            PreparedStatement checkQuestion = connection.prepareStatement("""
                    SELECT asked_by_student_id,title
                    FROM Questions
                    WHERE question_id = ?
                    """);

            checkQuestion.setInt(1, questionId);

            ResultSet rs = checkQuestion.executeQuery();

            if (rs.next()) {

                questionOwnerId = rs.getInt("asked_by_student_id");
                questionTitle = rs.getString("title");

                rs.close();
                checkQuestion.close();
                break;
            }

            rs.close();
            checkQuestion.close();

            System.out.println("Question ID does not exist.");
        }

        if (questionOwnerId == main.loggedInStudent.getStudentId()) {

            System.out.println("You cannot answer your own question.");

            connection.close();
            return;
        }

        String answer;

        while (true) {

            System.out.print("Enter Your Answer : ");

            answer = sc.nextLine().trim();

            if (answer.length() < 10) {

                System.out.println("Answer must contain at least 10 characters.");
                continue;
            }

            break;
        }

        PreparedStatement insertAnswer = connection.prepareStatement("""
                INSERT INTO Answers
                (question_id,answered_by_student_id,answer_text)
                VALUES(?,?,?)
                """, Statement.RETURN_GENERATED_KEYS);

        insertAnswer.setInt(1, questionId);
        insertAnswer.setInt(2, main.loggedInStudent.getStudentId());
        insertAnswer.setString(3, answer);

        int rows = insertAnswer.executeUpdate();

        if (rows == 0) {

            connection.rollback();

            System.out.println("Failed To Post Answer.");

            insertAnswer.close();
            connection.close();
            return;
        }

        ResultSet generatedKeys = insertAnswer.getGeneratedKeys();

        if (generatedKeys.next()) {
            answerId = generatedKeys.getInt(1);
        }

        generatedKeys.close();
        insertAnswer.close();
        try {

            // ==========================
            // Insert into AnswerResponses
            // ==========================

            PreparedStatement response = connection.prepareStatement("""
                INSERT INTO AnswerResponses
                (
                    question_id,
                    answer_id,
                    question_owner_id,
                    responder_id,
                    message
                )
                VALUES(?,?,?,?,?)
                """);

            response.setInt(1, questionId);
            response.setInt(2, answerId);
            response.setInt(3, questionOwnerId);
            response.setInt(4, main.loggedInStudent.getStudentId());

            response.setString(5,
                    main.loggedInStudent.getName()
                            + " answered your question \""
                            + questionTitle + "\".");

            response.executeUpdate();

            response.close();


            // ==========================
            // Insert into History
            // ==========================

            PreparedStatement history = connection.prepareStatement("""
                INSERT INTO request_history(event_description)
                VALUES(?)
                """);

            history.setString(1,
                    main.loggedInStudent.getName()
                            + " (Student ID : "
                            + main.loggedInStudent.getStudentId()
                            + ") answered Question ID "
                            + questionId
                            + " : "
                            + questionTitle);

            history.executeUpdate();

            history.close();


            // ==========================
            // Commit Transaction
            // ==========================

            connection.commit();

            System.out.println("\n======================================");
            System.out.println("Answer Posted Successfully.");
            System.out.println("======================================");

        }
        catch (SQLException e) {

            connection.rollback();

            System.out.println("\nSomething went wrong.");
            System.out.println("Transaction Rolled Back.");

            throw e;
        }
        finally {

            connection.setAutoCommit(true);
            connection.close();
        }
    }

    void viewAnswers() throws SQLException {

        Connection connection = DBConnection.getConnection();

        String query = """
            SELECT
                q.question_id,
                q.title,
                q.body,
                q.created_at AS question_time,

                qs.name AS question_owner,

                a.answer_id,
                a.answer_text,
                a.created_at AS answer_time,

                ans.name AS answered_by

            FROM Questions q

            JOIN Students qs
            ON q.asked_by_student_id = qs.student_id

            LEFT JOIN Answers a
            ON q.question_id = a.question_id

            LEFT JOIN Students ans
            ON a.answered_by_student_id = ans.student_id

            ORDER BY
                q.question_id,
                a.created_at;
            """;

        PreparedStatement ps = connection.prepareStatement(query);

        ResultSet rs = ps.executeQuery();

        int previousQuestionId = -1;
        boolean hasAnswer = false;
        int answerCount = 1;

        while (rs.next()) {

            int currentQuestionId = rs.getInt("question_id");

            if (currentQuestionId != previousQuestionId) {

                if (previousQuestionId != -1 && !hasAnswer) {
                    System.out.println("\nNo Answers Yet.");
                }

                hasAnswer = false;
                answerCount = 1;

                System.out.println("\n========================================================");
                System.out.println("Question ID : " + currentQuestionId);
                System.out.println("Title       : " + rs.getString("title"));
                System.out.println("Description : " + rs.getString("body"));
                System.out.println("Asked By    : " + rs.getString("question_owner"));
                System.out.println("Asked On    : " + rs.getTimestamp("question_time"));
                System.out.println("--------------------------------------------------------");
                System.out.println("Answers :\n");

                previousQuestionId = currentQuestionId;
            }

            if (rs.getObject("answer_id") != null) {

                hasAnswer = true;

                System.out.println(answerCount + ".");

                System.out.println("Answered By : "
                        + rs.getString("answered_by"));

                System.out.println("Answer      : "
                        + rs.getString("answer_text"));

                System.out.println("Answered On : "
                        + rs.getTimestamp("answer_time"));

                System.out.println("------------------------------------------");

                answerCount++;
            }
        }

        if (previousQuestionId == -1) {

            System.out.println("\nNo Questions Found.");

        } else if (!hasAnswer) {

            System.out.println("\nNo Answers Yet.");
        }

        rs.close();
        ps.close();
        connection.close();
    }

    void myQuestions() throws SQLException {

        Connection connection = DBConnection.getConnection();

        String query = """
            SELECT
                q.question_id,
                q.title,
                q.body,
                q.created_at AS question_time,

                a.answer_id,
                a.answer_text,
                a.created_at AS answer_time,

                s.name AS answered_by

            FROM Questions q

            LEFT JOIN Answers a
            ON q.question_id = a.question_id

            LEFT JOIN Students s
            ON a.answered_by_student_id = s.student_id

            WHERE q.asked_by_student_id = ?

            ORDER BY
                q.question_id,
                a.created_at;
            """;

        PreparedStatement ps = connection.prepareStatement(query);

        ps.setInt(1, main.loggedInStudent.getStudentId());

        ResultSet rs = ps.executeQuery();

        int previousQuestionId = -1;
        int answerCount = 1;
        boolean hasAnswer = false;
        boolean hasQuestion = false;

        while (rs.next()) {

            hasQuestion = true;

            int currentQuestionId = rs.getInt("question_id");

            if (currentQuestionId != previousQuestionId) {

                if (previousQuestionId != -1 && !hasAnswer) {
                    System.out.println("\nNo Answers Yet.");
                }

                hasAnswer = false;
                answerCount = 1;

                System.out.println("\n========================================================");
                System.out.println("Question ID : " + currentQuestionId);
                System.out.println("Title       : " + rs.getString("title"));
                System.out.println("Description : " + rs.getString("body"));
                System.out.println("Asked On    : " + rs.getTimestamp("question_time"));
                System.out.println("--------------------------------------------------------");
                System.out.println("Answers :\n");

                previousQuestionId = currentQuestionId;
            }

            if (rs.getObject("answer_id") != null) {

                hasAnswer = true;

                System.out.println(answerCount + ".");

                System.out.println("Answered By : "
                        + rs.getString("answered_by"));

                System.out.println("Answer      : "
                        + rs.getString("answer_text"));

                System.out.println("Answered On : "
                        + rs.getTimestamp("answer_time"));

                System.out.println("------------------------------------------");

                answerCount++;
            }
        }

        if (!hasQuestion) {

            System.out.println("\nYou haven't asked any questions yet.");

        } else if (!hasAnswer) {

            System.out.println("\nNo Answers Yet.");
        }

        rs.close();
        ps.close();
        connection.close();
    }

    void deleteMyQuestion() throws SQLException {

        Connection connection = DBConnection.getConnection();
        Scanner sc = new Scanner(System.in);

        connection.setAutoCommit(false);

        myQuestions();

        System.out.println("\n============== DELETE MY QUESTION ==============\n");

        int questionId;
        String questionTitle = "";

        while (true) {

            System.out.print("Enter Question ID : ");

            if (!sc.hasNextInt()) {
                System.out.println("Invalid Question ID.");
                sc.nextLine();
                continue;
            }

            questionId = new Validations().getValidInteger();
            sc.nextLine();

            PreparedStatement check = connection.prepareStatement("""
                SELECT title
                FROM Questions
                WHERE question_id = ?
                AND asked_by_student_id = ?
                """);

            check.setInt(1, questionId);
            check.setInt(2, main.loggedInStudent.getStudentId());

            ResultSet rs = check.executeQuery();

            if (rs.next()) {

                questionTitle = rs.getString("title");

                rs.close();
                check.close();
                break;
            }

            rs.close();
            check.close();

            System.out.println("Invalid Question ID.");
        }

        while (true) {

            System.out.print("Are you sure you want to delete this question? (Y/N) : ");

            String choice = sc.nextLine().trim();

            if (choice.equalsIgnoreCase("Y")) {
                break;
            }

            if (choice.equalsIgnoreCase("N")) {

                System.out.println("Question deletion cancelled.");

                connection.rollback();
                connection.close();
                return;
            }

            System.out.println("Please enter Y or N.");
        }

        try {

            PreparedStatement deleteQuestion = connection.prepareStatement("""
                DELETE FROM Questions
                WHERE question_id = ?
                """);

            deleteQuestion.setInt(1, questionId);

            int rows = deleteQuestion.executeUpdate();

            deleteQuestion.close();

            if (rows == 0) {

                connection.rollback();

                System.out.println("Failed to delete question.");

                connection.close();
                return;
            }

            PreparedStatement history = connection.prepareStatement("""
                INSERT INTO request_history(event_description)
                VALUES(?)
                """);

            history.setString(1,
                    main.loggedInStudent.getName()
                            + " (Student ID : "
                            + main.loggedInStudent.getStudentId()
                            + ") deleted Question ID "
                            + questionId
                            + " : "
                            + questionTitle);

            history.executeUpdate();

            history.close();

            connection.commit();

            System.out.println("\n======================================");
            System.out.println("Question Deleted Successfully.");
            System.out.println("======================================");

        } catch (SQLException e) {

            connection.rollback();

            System.out.println("Something went wrong.");
            System.out.println("Transaction Rolled Back.");

            throw e;

        } finally {

            connection.setAutoCommit(true);
            connection.close();
        }
    }
    void addHistory(String eventDescription) throws SQLException {

        Connection connection = DBConnection.getConnection();

        String query = """
            INSERT INTO request_history(event_description)
            VALUES(?)
            """;

        PreparedStatement ps = connection.prepareStatement(query);

        ps.setString(1, eventDescription);

        ps.executeUpdate();

        ps.close();
        connection.close();
    }
}

class DBConnection{

    static Connection getConnection() throws SQLException{
        return DriverManager.getConnection("jdbc:mysql://localhost:3306/skillbridge",
                "root",
                "");
    }
}

class LearningModule{
    void acceptLearningRequest() throws SQLException {

        Connection connection = DBConnection.getConnection();
        Scanner sc = new Scanner(System.in);
        Validations obj = new Validations();

        viewLearningRequests();

        System.out.println("\n========== ACCEPT LEARNING REQUEST ==========");

        int requestId;
        int learnerId;
        String skillNeeded;

        while (true) {

            System.out.print("Enter Request ID : ");

            requestId = obj.getValidInteger();

            PreparedStatement checkRequest = connection.prepareStatement("""
                SELECT
                    student_id,
                    skill_needed,
                    status
                FROM LearningRequests
                WHERE request_id = ?
                """);

            checkRequest.setInt(1, requestId);

            ResultSet rs = checkRequest.executeQuery();

            if (!rs.next()) {

                System.out.println("Request ID does not exist.");

                rs.close();
                checkRequest.close();
                continue;
            }

            learnerId = rs.getInt("student_id");
            skillNeeded = rs.getString("skill_needed");
            String status = rs.getString("status");

            rs.close();
            checkRequest.close();

            if (learnerId == main.loggedInStudent.getStudentId()) {

                System.out.println("You cannot accept your own learning request.");
                continue;
            }

            if (!status.equalsIgnoreCase("Pending")) {

                System.out.println("This request is no longer available.");
                continue;
            }

            break;
        }

        Date meetingDate;

        while (true) {

            System.out.print("Enter Meeting Date (YYYY-MM-DD) : ");

            try {

                meetingDate = Date.valueOf(sc.nextLine().trim());
                break;

            } catch (IllegalArgumentException e) {

                System.out.println("Invalid Date Format.");
            }
        }

        Time meetingTime;

        while (true) {

            System.out.print("Enter Meeting Time (HH:MM:SS) : ");

            try {

                meetingTime = Time.valueOf(sc.nextLine().trim());
                break;

            } catch (IllegalArgumentException e) {

                System.out.println("Invalid Time Format.");
            }
        }

        String location;

        while (true) {

            System.out.print("Enter Location : ");

            location = sc.nextLine().trim();

            if (location.length() >= 3)
                break;

            System.out.println("Location must contain at least 3 characters.");
        }

        connection.setAutoCommit(false);

        try {

            PreparedStatement insertSession = connection.prepareStatement("""
                INSERT INTO LearningSessions
                (
                    request_id,
                    teacher_id,
                    learner_id,
                    meeting_date,
                    meeting_time,
                    location,
                    status
                )
                VALUES(?,?,?,?,?,?,'Pending Confirmation')
                """);

            insertSession.setInt(1, requestId);
            insertSession.setInt(2, main.loggedInStudent.getStudentId());
            insertSession.setInt(3, learnerId);
            insertSession.setDate(4, meetingDate);
            insertSession.setTime(5, meetingTime);
            insertSession.setString(6, location);

            insertSession.executeUpdate();

            insertSession.close();

            PreparedStatement updateRequest = connection.prepareStatement("""
                UPDATE LearningRequests
                SET status='Accepted'
                WHERE request_id=?
                """);

            updateRequest.setInt(1, requestId);

            updateRequest.executeUpdate();

            updateRequest.close();
            // ==========================
            // Insert into Responses
            // ==========================

            PreparedStatement response = connection.prepareStatement("""
                INSERT INTO Responses
                (
                    request_id,
                    responder_id,
                    request_owner_id,
                    skill_needed,
                    status
                )
                VALUES(?,?,?,?,?)
                """);

            response.setInt(1, requestId);
            response.setInt(2, main.loggedInStudent.getStudentId());
            response.setInt(3, learnerId);
            response.setString(4, skillNeeded);
            response.setString(5, "WaitingForConfirmation");

            response.executeUpdate();
            response.close();

            // ==========================
            // Insert into Request History
            // ==========================

            PreparedStatement history = connection.prepareStatement("""
                INSERT INTO Request_History
                (
                    event_description
                )
                VALUES(?)
                """);

            history.setString(1,
                    main.loggedInStudent.getName()
                            + " (Student ID : "
                            + main.loggedInStudent.getStudentId()
                            + ") accepted Learning Request ID "
                            + requestId
                            + " for skill \""
                            + skillNeeded
                            + "\". Meeting Date : "
                            + meetingDate
                            + ", Time : "
                            + meetingTime
                            + ", Location : "
                            + location
                            + ". Waiting for learner confirmation.");

            history.executeUpdate();
            history.close();

            connection.commit();

            System.out.println("\n========================================");
            System.out.println("Learning Request Accepted Successfully.");
            System.out.println("Waiting for learner confirmation.");
            System.out.println("========================================");

        }
        catch (SQLException e) {

            connection.rollback();

            System.out.println("\nTransaction Rolled Back.");

            throw e;

        }
        finally {

            connection.setAutoCommit(true);
            connection.close();
        }
    }
    void learningRequestMenu() throws SQLException {

        Scanner sc = new Scanner(System.in);
        Validations obj = new Validations();

        while (true) {

            System.out.println("\n==================================================");
            System.out.println("              LEARNING REQUEST MODULE");
            System.out.println("==================================================");
            System.out.println("1. Create Learning Request");
            System.out.println("2. View All Learning Requests");
            System.out.println("3. My Learning Requests");
            System.out.println("4. Accept Learning Request");
            System.out.println("5. Pending Confirmations");
            System.out.println("6. My Sessions");
            System.out.println("7. Complete Session");
            System.out.println("8. Rate Teacher");
            System.out.println("9. Delete My Learning Request");
            System.out.println("10. Back");
            System.out.println("==================================================");

            System.out.print("Enter Choice : ");
            int choice = obj.getValidInteger();

            switch (choice) {

                case 1 -> createLearningRequest();

                case 2 -> viewLearningRequests();

                case 3 -> myLearningRequests();

                case 4 -> acceptLearningRequest();

                case 5 -> pendingConfirmations();

                case 6 -> mySessions();

                case 7 -> completeSession();

                case 8 -> rateTeacher();

                case 9 -> deleteMyLearningRequest();

                case 10 -> {
                    return;
                }

                default -> System.out.println("Invalid Choice.");
            }
        }
    }

    void myLearningRequests() throws SQLException {

        Connection connection = DBConnection.getConnection();

        String query = """
            SELECT
                request_id,
                skill_needed,
                description,
                status,
                created_at
            FROM LearningRequests
            WHERE student_id = ?
            ORDER BY created_at DESC
            """;

        PreparedStatement ps = connection.prepareStatement(query);

        ps.setInt(1, main.loggedInStudent.getStudentId());

        ResultSet rs = ps.executeQuery();

        boolean found = false;

        while (rs.next()) {

            found = true;

            System.out.println("\n====================================================");
            System.out.println("Request ID   : " + rs.getInt("request_id"));
            System.out.println("Skill Needed : " + rs.getString("skill_needed"));
            System.out.println("Description  : " + rs.getString("description"));
            System.out.println("Status       : " + rs.getString("status"));
            System.out.println("Created On   : " + rs.getTimestamp("created_at"));
            System.out.println("====================================================");
        }

        if (!found) {
            System.out.println("\nYou have not created any learning requests.");
        }

        rs.close();
        ps.close();
        connection.close();
    }

    void createLearningRequest() throws SQLException {

        Connection connection = DBConnection.getConnection();
        Scanner sc = new Scanner(System.in);

        connection.setAutoCommit(false);

        try {

            String skillNeeded;

            while (true) {

                System.out.print("Enter Skill You Want To Learn : ");

                skillNeeded = sc.nextLine().trim();

                if (skillNeeded.length() >= 3) {
                    break;
                }

                System.out.println("Skill name must contain at least 3 characters.");
            }

            String description;

            while (true) {

                System.out.print("Enter Description : ");

                description = sc.nextLine().trim();

                if (description.length() >= 10) {
                    break;
                }

                System.out.println("Description must contain at least 10 characters.");
            }

            PreparedStatement ps = connection.prepareStatement("""
                INSERT INTO LearningRequests
                (
                    student_id,
                    skill_needed,
                    description,
                    status
                )
                VALUES(?,?,?,'Pending')
                """);

            ps.setInt(1, main.loggedInStudent.getStudentId());
            ps.setString(2, skillNeeded);
            ps.setString(3, description);

            int rows = ps.executeUpdate();

            ps.close();

            if (rows == 0) {

                connection.rollback();

                System.out.println("Failed to create learning request.");

                connection.close();
                return;
            }

            PreparedStatement history = connection.prepareStatement("""
                INSERT INTO request_history(event_description)
                VALUES(?)
                """);

            history.setString(1,
                    main.loggedInStudent.getName()
                            + " (Student ID : "
                            + main.loggedInStudent.getStudentId()
                            + ") created a learning request for \""
                            + skillNeeded + "\".");

            history.executeUpdate();

            history.close();

            connection.commit();

            System.out.println("\n======================================");
            System.out.println("Learning Request Created Successfully.");
            System.out.println("======================================");

        }
        catch (SQLException e) {

            connection.rollback();

            System.out.println("Transaction Rolled Back.");

            throw e;
        }
        finally {

            connection.setAutoCommit(true);
            connection.close();
        }
    }

    void viewLearningRequests() throws SQLException {

        Connection connection = DBConnection.getConnection();

        String query = """
            SELECT
                lr.request_id,
                s.name,
                s.branch,
                lr.skill_needed,
                lr.description,
                lr.created_at
            FROM LearningRequests lr
            JOIN Students s
            ON lr.student_id = s.student_id
            WHERE lr.status='Pending'
            AND lr.student_id<>?
            ORDER BY lr.created_at DESC
            """;

        PreparedStatement ps = connection.prepareStatement(query);

        ps.setInt(1, main.loggedInStudent.getStudentId());

        ResultSet rs = ps.executeQuery();

        boolean found = false;

        while (rs.next()) {

            found = true;

            System.out.println("\n====================================================");
            System.out.println("Request ID   : " + rs.getInt("request_id"));
            System.out.println("Student Name : " + rs.getString("name"));
            System.out.println("Branch       : " + rs.getString("branch"));
            System.out.println("Skill Needed : " + rs.getString("skill_needed"));
            System.out.println("Description  : " + rs.getString("description"));
            System.out.println("Posted On    : " + rs.getTimestamp("created_at"));
            System.out.println("====================================================");
        }

        if (!found) {
            System.out.println("\nNo Learning Requests Available.");
        }

        rs.close();
        ps.close();
        connection.close();
    }

    void pendingConfirmations() throws SQLException {

        Connection connection = DBConnection.getConnection();
        Scanner sc = new Scanner(System.in);
        Validations obj = new Validations();

        String query = """
            SELECT
                ls.session_id,
                lr.request_id,
                lr.skill_needed,
                s.name AS teacher_name,
                ls.teacher_id,
                ls.meeting_date,
                ls.meeting_time,
                ls.location
            FROM LearningSessions ls
            JOIN LearningRequests lr
                ON ls.request_id = lr.request_id
            JOIN Students s
                ON ls.teacher_id = s.student_id
            WHERE ls.learner_id = ?
            AND ls.status='Pending Confirmation'
            ORDER BY ls.created_at DESC
            """;

        PreparedStatement ps = connection.prepareStatement(query);

        ps.setInt(1, main.loggedInStudent.getStudentId());

        ResultSet rs = ps.executeQuery();

        boolean found = false;

        while (rs.next()) {

            found = true;

            System.out.println("\n================================================");
            System.out.println("Session ID : " + rs.getInt("session_id"));
            System.out.println("Request ID : " + rs.getInt("request_id"));
            System.out.println("Teacher    : " + rs.getString("teacher_name"));
            System.out.println("Skill      : " + rs.getString("skill_needed"));
            System.out.println("Date       : " + rs.getDate("meeting_date"));
            System.out.println("Time       : " + rs.getTime("meeting_time"));
            System.out.println("Location   : " + rs.getString("location"));
            System.out.println("================================================");
        }

        if (!found) {

            System.out.println("\nNo Pending Confirmations.");

            rs.close();
            ps.close();
            connection.close();
            return;
        }

        rs.close();
        ps.close();

        int sessionId;
        int teacherId = 0;
        int requestId = 0;

        String teacherName = "";
        String skillNeeded = "";

        while (true) {

            System.out.print("\nEnter Session ID : ");

            sessionId = obj.getValidInteger();

            PreparedStatement check = connection.prepareStatement("""
                SELECT
                    ls.teacher_id,
                    ls.request_id,
                    lr.skill_needed,
                    s.name
                FROM LearningSessions ls
                JOIN LearningRequests lr
                    ON ls.request_id = lr.request_id
                JOIN Students s
                    ON ls.teacher_id = s.student_id
                WHERE ls.session_id=?
                AND ls.learner_id=?
                AND ls.status='Pending Confirmation'
                """);

            check.setInt(1, sessionId);
            check.setInt(2, main.loggedInStudent.getStudentId());

            ResultSet checkRs = check.executeQuery();

            if (checkRs.next()) {

                teacherId = checkRs.getInt("teacher_id");
                requestId = checkRs.getInt("request_id");
                teacherName = checkRs.getString("name");
                skillNeeded = checkRs.getString("skill_needed");

                checkRs.close();
                check.close();

                break;
            }

            checkRs.close();
            check.close();

            System.out.println("Invalid Session ID.");
        }

        int choice;

        while (true) {

            System.out.println("\n1. Confirm");
            System.out.println("2. Cancel");

            System.out.print("Enter Choice : ");

            choice = obj.getValidInteger();

            if (choice == 1 || choice == 2)
                break;

            System.out.println("Invalid Choice.");
        }

        connection.setAutoCommit(false);

        try {        if (choice == 1) {

            // =====================================
            // Update Learning Session
            // =====================================

            PreparedStatement confirmSession = connection.prepareStatement("""
                    UPDATE LearningSessions
                    SET status='Scheduled'
                    WHERE session_id=?
                    """);

            confirmSession.setInt(1, sessionId);
            confirmSession.executeUpdate();
            confirmSession.close();


            // =====================================
            // Update Response Status
            // =====================================

            PreparedStatement confirmResponse = connection.prepareStatement("""
                    UPDATE Responses
                    SET status='Confirmed'
                    WHERE request_id=?
                    """);

            confirmResponse.setInt(1, requestId);
            confirmResponse.executeUpdate();
            confirmResponse.close();


            // =====================================
            // History
            // =====================================

            PreparedStatement history = connection.prepareStatement("""
                    INSERT INTO Request_History(event_description)
                    VALUES(?)
                    """);

            history.setString(1,
                    main.loggedInStudent.getName()
                            + " (Student ID : "
                            + main.loggedInStudent.getStudentId()
                            + ") confirmed Learning Session ID "
                            + sessionId
                            + " with "
                            + teacherName
                            + " (Teacher ID : "
                            + teacherId
                            + ") for skill "
                            + skillNeeded + ".");

            history.executeUpdate();
            history.close();

            connection.commit();

            System.out.println("\n======================================");
            System.out.println("Learning Session Confirmed Successfully.");
            System.out.println("======================================");

        }
        else {

            // =====================================
            // Cancel Session
            // =====================================

            PreparedStatement cancelSession = connection.prepareStatement("""
                    UPDATE LearningSessions
                    SET status='Cancelled'
                    WHERE session_id=?
                    """);

            cancelSession.setInt(1, sessionId);
            cancelSession.executeUpdate();
            cancelSession.close();


            // =====================================
            // Make Request Available Again
            // =====================================

            PreparedStatement request = connection.prepareStatement("""
                    UPDATE LearningRequests
                    SET status='Pending'
                    WHERE request_id=?
                    """);

            request.setInt(1, requestId);
            request.executeUpdate();
            request.close();


            // =====================================
            // Update Response Status
            // =====================================

            PreparedStatement cancelResponse = connection.prepareStatement("""
                    UPDATE Responses
                    SET status='Cancelled'
                    WHERE request_id=?
                    """);

            cancelResponse.setInt(1, requestId);
            cancelResponse.executeUpdate();
            cancelResponse.close();


            // =====================================
            // History
            // =====================================

            PreparedStatement history = connection.prepareStatement("""
                    INSERT INTO Request_History(event_description)
                    VALUES(?)
                    """);

            history.setString(1,
                    main.loggedInStudent.getName()
                            + " (Student ID : "
                            + main.loggedInStudent.getStudentId()
                            + ") rejected the proposed schedule of "
                            + teacherName
                            + " (Teacher ID : "
                            + teacherId
                            + ") for Learning Request ID "
                            + requestId
                            + ". The request is available again.");

            history.executeUpdate();
            history.close();

            connection.commit();

            System.out.println("\n======================================");
            System.out.println("Schedule Cancelled Successfully.");
            System.out.println("Learning Request is available again.");
            System.out.println("======================================");
        }

        }
        catch (SQLException e) {

            connection.rollback();

            System.out.println("\nTransaction Rolled Back.");

            throw e;

        }
        finally {

            connection.setAutoCommit(true);
            connection.close();
        }
    }

    void mySessions() throws SQLException {

        Connection connection = DBConnection.getConnection();

        String query = """
            SELECT
                ls.session_id,
                ls.teacher_id,
                ls.learner_id,
                lr.skill_needed,
                teacher.name AS teacher_name,
                learner.name AS learner_name,
                ls.meeting_date,
                ls.meeting_time,
                ls.location,
                ls.status
            FROM LearningSessions ls
            JOIN LearningRequests lr
                ON ls.request_id = lr.request_id
            JOIN Students teacher
                ON ls.teacher_id = teacher.student_id
            JOIN Students learner
                ON ls.learner_id = learner.student_id
            WHERE ls.teacher_id = ?
               OR ls.learner_id = ?
            ORDER BY ls.meeting_date DESC,
                     ls.meeting_time DESC
            """;

        PreparedStatement ps = connection.prepareStatement(query);

        ps.setInt(1, main.loggedInStudent.getStudentId());
        ps.setInt(2, main.loggedInStudent.getStudentId());

        ResultSet rs = ps.executeQuery();

        boolean found = false;

        while (rs.next()) {

            found = true;

            System.out.println("\n================================================");

            System.out.println("Session ID : " + rs.getInt("session_id"));

            if (rs.getInt("teacher_id") == main.loggedInStudent.getStudentId()) {

                System.out.println("Role       : Teacher");
                System.out.println("Learner    : " + rs.getString("learner_name"));

            } else {

                System.out.println("Role       : Learner");
                System.out.println("Teacher    : " + rs.getString("teacher_name"));

            }

            System.out.println("Skill      : " + rs.getString("skill_needed"));
            System.out.println("Date       : " + rs.getDate("meeting_date"));
            System.out.println("Time       : " + rs.getTime("meeting_time"));
            System.out.println("Location   : " + rs.getString("location"));
            System.out.println("Status     : " + rs.getString("status"));

            System.out.println("================================================");
        }

        if (!found) {
            System.out.println("\nNo Sessions Found.");
        }

        rs.close();
        ps.close();
        connection.close();
    }

    void completeSession() throws SQLException {

        Connection connection = DBConnection.getConnection();
        Validations obj = new Validations();

        String query = """
            SELECT
                ls.session_id,
                ls.teacher_id,
                ls.learner_id,
                lr.request_id,
                lr.skill_needed,
                t.name AS teacher_name,
                l.name AS learner_name,
                ls.meeting_date,
                ls.meeting_time,
                ls.location
            FROM LearningSessions ls
            JOIN LearningRequests lr
                ON ls.request_id = lr.request_id
            JOIN Students t
                ON ls.teacher_id = t.student_id
            JOIN Students l
                ON ls.learner_id = l.student_id
                WHERE
                ls.teacher_id = ?
                AND ls.status='Scheduled'
            ORDER BY ls.meeting_date,ls.meeting_time
            """;

        PreparedStatement ps = connection.prepareStatement(query);

        ps.setInt(1, main.loggedInStudent.getStudentId());

        ResultSet rs = ps.executeQuery();

        boolean found = false;

        while (rs.next()) {

            found = true;

            System.out.println("\n========================================");

            System.out.println("Session ID : " + rs.getInt("session_id"));

            System.out.println("Learner    : " + rs.getString("learner_name"));

            System.out.println("Skill      : " + rs.getString("skill_needed"));
            System.out.println("Date       : " + rs.getDate("meeting_date"));
            System.out.println("Time       : " + rs.getTime("meeting_time"));
            System.out.println("Location   : " + rs.getString("location"));

            System.out.println("========================================");
        }

        if (!found) {

            System.out.println("\nNo Scheduled Sessions Found.");

            rs.close();
            ps.close();
            connection.close();
            return;
        }

        rs.close();
        ps.close();

        int sessionId;
        int teacherId = 0;
        int requestId = 0;

        String teacherName = "";
        String skillNeeded = "";

        while (true) {

            System.out.print("\nEnter Session ID : ");

            sessionId = obj.getValidInteger();

            PreparedStatement check = connection.prepareStatement("""
                SELECT
                    ls.teacher_id,
                    lr.request_id,
                    lr.skill_needed,
                    t.name AS teacher_name
                FROM LearningSessions ls
                JOIN LearningRequests lr
                    ON ls.request_id = lr.request_id
                JOIN Students t
                    ON ls.teacher_id = t.student_id
                    WHERE
                    ls.session_id=?
                    AND ls.teacher_id=?
                    AND ls.status='Scheduled'
                """);

            check.setInt(1, sessionId);
            check.setInt(2, main.loggedInStudent.getStudentId());

            ResultSet checkRs = check.executeQuery();

            if (checkRs.next()) {

                teacherId = checkRs.getInt("teacher_id");
                requestId = checkRs.getInt("request_id");
                teacherName = checkRs.getString("teacher_name");
                skillNeeded = checkRs.getString("skill_needed");

                checkRs.close();
                check.close();

                break;
            }

            checkRs.close();
            check.close();

            System.out.println("Invalid Session ID.");
        }

        connection.setAutoCommit(false);

        try {        // ===================================
            // Mark Session as Completed
            // ===================================

            PreparedStatement completeSession = connection.prepareStatement("""
                UPDATE LearningSessions
                SET status='Completed'
                WHERE session_id=?
                """);

            completeSession.setInt(1, sessionId);

            completeSession.executeUpdate();
            completeSession.close();


            // ===================================
            // Increase Teacher Total Sessions
            // ===================================

            PreparedStatement totalSession = connection.prepareStatement("""
                UPDATE Students
                SET total_sessions = total_sessions + 1
                WHERE student_id=?
                """);

            totalSession.setInt(1, teacherId);

            totalSession.executeUpdate();
            totalSession.close();


            // ===================================
            // Update Response Status
            // ===================================

            PreparedStatement response = connection.prepareStatement("""
                UPDATE Responses
                SET status='Completed'
                WHERE request_id=?
                """);

            response.setInt(1, requestId);

            response.executeUpdate();
            response.close();


            // ===================================
            // Insert into Request History
            // ===================================

            PreparedStatement history = connection.prepareStatement("""
                INSERT INTO Request_History(event_description)
                VALUES(?)
                """);

            history.setString(1,
                    "Learning Session ID "
                            + sessionId
                            + " for skill "
                            + skillNeeded
                            + " completed successfully. Teacher : "
                            + teacherName
                            + " (Student ID : "
                            + teacherId
                            + "). Marked as completed by "
                            + main.loggedInStudent.getName()
                            + " (Student ID : "
                            + main.loggedInStudent.getStudentId()
                            + ").");

            history.executeUpdate();
            history.close();


            // ===================================
            // Commit
            // ===================================

            connection.commit();

            System.out.println("\n======================================");
            System.out.println("Session Marked As Completed.");
            System.out.println("Learner can now rate this session.");
            System.out.println("======================================");

        }
        catch (SQLException e) {

            connection.rollback();

            System.out.println("Transaction Rolled Back.");

            throw e;
        }
        finally {

            connection.setAutoCommit(true);
            connection.close();
        }
    }

    void rateTeacher() throws SQLException {

        Connection connection = DBConnection.getConnection();
        Scanner sc = new Scanner(System.in);
        Validations obj = new Validations();

        String query = """
            SELECT
                ls.session_id,
                ls.teacher_id,
                t.name AS teacher_name,
                lr.skill_needed,
                ls.meeting_date,
                ls.meeting_time,
                ls.location
            FROM LearningSessions ls
            JOIN LearningRequests lr
                ON ls.request_id = lr.request_id
            JOIN Students t
                ON ls.teacher_id = t.student_id
            WHERE
                ls.learner_id = ?
            AND ls.status = 'Completed'
            AND ls.session_id NOT IN
            (
                SELECT session_id
                FROM Ratings
            )
            ORDER BY ls.meeting_date DESC,
                     ls.meeting_time DESC
            """;

        PreparedStatement ps = connection.prepareStatement(query);

        ps.setInt(1, main.loggedInStudent.getStudentId());

        ResultSet rs = ps.executeQuery();

        boolean found = false;

        while (rs.next()) {

            found = true;

            System.out.println("\n========================================");
            System.out.println("Session ID : " + rs.getInt("session_id"));
            System.out.println("Teacher    : " + rs.getString("teacher_name"));
            System.out.println("Skill      : " + rs.getString("skill_needed"));
            System.out.println("Date       : " + rs.getDate("meeting_date"));
            System.out.println("Time       : " + rs.getTime("meeting_time"));
            System.out.println("Location   : " + rs.getString("location"));
            System.out.println("========================================");
        }

        if (!found) {

            System.out.println("\nNo Sessions Available For Rating.");

            rs.close();
            ps.close();
            connection.close();
            return;
        }

        rs.close();
        ps.close();

        int sessionId;
        int teacherId = 0;
        String teacherName = "";
        String skillNeeded = "";

        while (true) {

            System.out.print("\nEnter Session ID : ");

            sessionId = obj.getValidInteger();

            PreparedStatement check = connection.prepareStatement("""
                SELECT
                    ls.teacher_id,
                    t.name,
                    lr.skill_needed
                FROM LearningSessions ls
                JOIN Students t
                    ON ls.teacher_id = t.student_id
                JOIN LearningRequests lr
                    ON ls.request_id = lr.request_id
                WHERE
                    ls.session_id = ?
                AND ls.learner_id = ?
                AND ls.status = 'Completed'
                AND ls.session_id NOT IN
                (
                    SELECT session_id
                    FROM Ratings
                )
                """);

            check.setInt(1, sessionId);
            check.setInt(2, main.loggedInStudent.getStudentId());

            ResultSet checkRs = check.executeQuery();

            if (checkRs.next()) {

                teacherId = checkRs.getInt("teacher_id");
                teacherName = checkRs.getString("name");
                skillNeeded = checkRs.getString("skill_needed");

                checkRs.close();
                check.close();

                break;
            }

            checkRs.close();
            check.close();

            System.out.println("Invalid Session ID.");
        }

        int score;

        while (true) {

            System.out.print("Enter Rating (1-5) : ");

            score = obj.getValidInteger();

            if (score >= 1 && score <= 5)
                break;

            System.out.println("Rating must be between 1 and 5.");
        }

        System.out.print("Enter Comment : ");
        String comment = sc.nextLine().trim();

        connection.setAutoCommit(false);

        try {
            // ===================================
            // Insert Rating
            // ===================================

            try {

                PreparedStatement insertRating = connection.prepareStatement("""
                    INSERT INTO Ratings
                    (
                        session_id,
                        rated_student_id,
                        rated_by_student_id,
                        score,
                        comment
                    )
                    VALUES(?,?,?,?,?)
                    """);

                insertRating.setInt(1, sessionId);
                insertRating.setInt(2, teacherId);
                insertRating.setInt(3, main.loggedInStudent.getStudentId());
                insertRating.setInt(4, score);
                insertRating.setString(5, comment);

                insertRating.executeUpdate();
                insertRating.close();

            }
            catch (SQLIntegrityConstraintViolationException e) {

                connection.rollback();

                System.out.println("You have already rated this session.");

                connection.setAutoCommit(true);
                connection.close();
                return;
            }


            // ===================================
            // Calculate Average Rating
            // ===================================

            double averageRating = 0;

            PreparedStatement avg = connection.prepareStatement("""
                SELECT AVG(score) AS avg_rating
                FROM Ratings
                WHERE rated_student_id=?
                """);

            avg.setInt(1, teacherId);

            ResultSet avgRs = avg.executeQuery();

            if (avgRs.next()) {
                averageRating = avgRs.getDouble("avg_rating");
            }

            avgRs.close();
            avg.close();


            // ===================================
            // Update Student Table
            // ===================================

            PreparedStatement updateStudent = connection.prepareStatement("""
                UPDATE Students
                SET average_rating=?
                WHERE student_id=?
                """);

            updateStudent.setDouble(1, averageRating);
            updateStudent.setInt(2, teacherId);

            updateStudent.executeUpdate();
            updateStudent.close();


            // ===================================
            // Update Responses
            // ===================================

            PreparedStatement response = connection.prepareStatement("""
                UPDATE Responses
                SET status='Rated'
                WHERE request_id=
                (
                    SELECT request_id
                    FROM LearningSessions
                    WHERE session_id=?
                )
                """);

            response.setInt(1, sessionId);

            response.executeUpdate();
            response.close();


            // ===================================
            // Request History
            // ===================================

            PreparedStatement history = connection.prepareStatement("""
                INSERT INTO Request_History(event_description)
                VALUES(?)
                """);

            history.setString(1,
                    main.loggedInStudent.getName()
                            + " (Student ID : "
                            + main.loggedInStudent.getStudentId()
                            + ") rated "
                            + teacherName
                            + " (Teacher ID : "
                            + teacherId
                            + ") "
                            + score
                            + "/5 for session \""
                            + skillNeeded
                            + "\".");

            history.executeUpdate();
            history.close();


            // ===================================
            // Commit
            // ===================================

            connection.commit();

            System.out.println("\n========================================");
            System.out.println("Rating Submitted Successfully.");
            System.out.println("Teacher's Rating Updated.");
            System.out.println("========================================");

        }
        catch (SQLException e) {

            connection.rollback();

            System.out.println("Transaction Rolled Back.");

            throw e;

        }
        finally {

            connection.setAutoCommit(true);
            connection.close();
        }
    }

    void deleteMyLearningRequest() throws SQLException {

        Connection connection = DBConnection.getConnection();
        Validations obj = new Validations();

        String query = """
            SELECT
                request_id,
                skill_needed,
                description,
                status,
                created_at
            FROM LearningRequests
            WHERE student_id=?
            AND status='Pending'
            ORDER BY created_at DESC
            """;

        PreparedStatement ps = connection.prepareStatement(query);

        ps.setInt(1, main.loggedInStudent.getStudentId());

        ResultSet rs = ps.executeQuery();

        boolean found = false;

        while (rs.next()) {

            found = true;

            System.out.println("\n========================================");
            System.out.println("Request ID  : " + rs.getInt("request_id"));
            System.out.println("Skill       : " + rs.getString("skill_needed"));
            System.out.println("Description : " + rs.getString("description"));
            System.out.println("Status      : " + rs.getString("status"));
            System.out.println("Created At  : " + rs.getTimestamp("created_at"));
            System.out.println("========================================");
        }

        rs.close();
        ps.close();

        if (!found) {

            System.out.println("\nNo Pending Learning Requests Found.");

            connection.close();
            return;
        }

        int requestId;
        String skillNeeded = "";

        while (true) {

            System.out.print("\nEnter Request ID : ");

            requestId = obj.getValidInteger();

            PreparedStatement check = connection.prepareStatement("""
                SELECT skill_needed
                FROM LearningRequests
                WHERE request_id=?
                AND student_id=?
                AND status='Pending'
                """);

            check.setInt(1, requestId);
            check.setInt(2, main.loggedInStudent.getStudentId());

            ResultSet checkRs = check.executeQuery();

            if (checkRs.next()) {

                skillNeeded = checkRs.getString("skill_needed");

                checkRs.close();
                check.close();

                break;
            }

            checkRs.close();
            check.close();

            System.out.println("Invalid Request ID.");
        }

        connection.setAutoCommit(false);

        try {

            PreparedStatement delete = connection.prepareStatement("""
                DELETE FROM LearningRequests
                WHERE request_id=?
                """);

            delete.setInt(1, requestId);

            delete.executeUpdate();

            delete.close();


            PreparedStatement history = connection.prepareStatement("""
                INSERT INTO Request_History(event_description)
                VALUES(?)
                """);

            history.setString(1,
                    main.loggedInStudent.getName()
                            + " (Student ID : "
                            + main.loggedInStudent.getStudentId()
                            + ") deleted Learning Request ID "
                            + requestId
                            + " for skill \""
                            + skillNeeded
                            + "\".");

            history.executeUpdate();

            history.close();

            connection.commit();

            System.out.println("\n========================================");
            System.out.println("Learning Request Deleted Successfully.");
            System.out.println("========================================");

        }
        catch (SQLException e) {

            connection.rollback();

            System.out.println("Transaction Rolled Back.");

            throw e;
        }
        finally {

            connection.setAutoCommit(true);
            connection.close();
        }
    }
}

