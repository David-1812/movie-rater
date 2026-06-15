import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Database db = new Database("movierater.db");
        db.initialize();

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        System.out.println("\n=================================");
        System.out.println("   Welcome to MovieRater CLI");
        System.out.println("=================================");

        while (running) {
            System.out.println("\nMain Menu:");
            System.out.println("1.  Add a user");
            System.out.println("2.  View all viewing habits for a user");
            System.out.println("3.  Change a movie title");
            System.out.println("4.  Delete a viewing habit record");
            System.out.println("5.  Mean age of all users");
            System.out.println("6.  Number of users that watched a specific movie");
            System.out.println("7.  Total minutes watched by all users");
            System.out.println("8.  Number of users who watched more than one movie");
            System.out.println("9.  Add Email column to User table");
            System.out.println("0.  Exit");
            System.out.print("\nChoose an option: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {

                case "1":
                    System.out.print("Enter age: ");
                    try {
                        int age = Integer.parseInt(scanner.nextLine().trim());
                        db.addUser(age);
                    } catch (NumberFormatException e) {
                        System.out.println("[ERROR] Age must be a number.");
                    }
                    break;

                case "2":
                    System.out.print("Enter UserID: ");
                    try {
                        int userId = Integer.parseInt(scanner.nextLine().trim());
                        db.getViewingHabitsForUser(userId);
                    } catch (NumberFormatException e) {
                        System.out.println("[ERROR] UserID must be a number.");
                    }
                    break;

                case "3":
                    System.out.print("Enter MovieID to rename: ");
                    try {
                        int movieId = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("Enter new title: ");
                        String newTitle = scanner.nextLine().trim();
                        db.updateMovieTitle(movieId, newTitle);
                    } catch (NumberFormatException e) {
                        System.out.println("[ERROR] MovieID must be a number.");
                    }
                    break;

                case "4":
                    System.out.print("Enter UserID: ");
                    try {
                        int userId = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("Enter MovieID: ");
                        int movieId = Integer.parseInt(scanner.nextLine().trim());
                        db.deleteViewingHabit(userId, movieId);
                    } catch (NumberFormatException e) {
                        System.out.println("[ERROR] IDs must be numbers.");
                    }
                    break;

                case "5":
                    db.getMeanAge();
                    break;

                case "6":
                    System.out.print("Enter movie title (or part of it): ");
                    String titleSearch = scanner.nextLine().trim();
                    db.getUsersWatchedMovie(titleSearch);
                    break;

                case "7":
                    db.getTotalMinutesWatched();
                    break;

                case "8":
                    db.getUsersWithMoreThanOneMovie();
                    break;

                case "9":
                    db.addEmailColumn();
                    break;

                case "0":
                    System.out.println("Goodbye!");
                    running = false;
                    break;

                default:
                    System.out.println("[ERROR] Invalid option. Please enter 0-9.");
            }
        }

        scanner.close();
        db.close();
    }
}
