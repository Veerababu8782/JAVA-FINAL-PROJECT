import java.io.*;
import java.util.*;

class Team implements Serializable {
    String name;
    String sport;
    int played, won, drawn, lost, points;
    int goalsFor, goalsAgainst;
    int runsScored, runsConceded;
    double oversFaced, oversBowled;

    Team(String name, String sport) {
        this.name = name;
        this.sport = sport;
    }

    void updateStatsGoals(int gf, int ga) {
        played++;
        goalsFor += gf;
        goalsAgainst += ga;
        if (gf > ga) {
            won++;
            points += 3;
        } else if (gf == ga) {
            drawn++;
            points += 1;
        } else {
            lost++;
        }
    }

    void updateStatsCricket(int rs, double of, int rc, double ob) {
        played++;
        runsScored += rs;
        runsConceded += rc;
        oversFaced += of;
        oversBowled += ob;
        if (rs > rc) {
            won++;
            points += 2;
        } else if (rs == rc) {
            drawn++;
            points += 1;
        } else {
            lost++;
        }
    }

    double getNRR() {
        if (sport.equalsIgnoreCase("Cricket") && oversFaced > 0 && oversBowled > 0) {
            return (runsScored / oversFaced) - (runsConceded / oversBowled);
        }
        return 0.0;
    }
}

public class Sportsleaguetablesimulator {
    static Map<String, Team> league = new HashMap<String, Team>();
    static String currentSport = "Other";
    
    static class Match {
        String home, away;
        Match(String h, String a) {
            home = h;
            away = a;
        }
    }
    static List<Match> schedule = new ArrayList<>();
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        selectGame(sc);

        int choice;
        do {
            System.out.println("\n--- " + currentSport + " League Table Simulator ---");
            System.out.println("1. Add Teams (and auto schedule)");
            System.out.println("2. Enter Match Result");
            System.out.println("3. Display League Table");
            System.out.println("4. Save League Table to File");
            System.out.println("5. Load League Table from File");
            System.out.println("6. Generate Match Schedule (manual)");
            System.out.println("7. Save Schedule to CSV");
            System.out.println("8. Save Points Table to CSV");
            System.out.println("0. Exit");
            System.out.print("Enter choice: ");

            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1: addTeam(sc); break;
                case 2: enterMatch(sc); break;
                case 3: displayTable(); break;
                case 4: saveToFile(); break;
                case 5: loadFromFile(); break;
                case 6: generateSchedule(sc); break;
                case 7: saveScheduleToCSV(); break;
                case 8: savePointsTableToCSV(); break;
                case 0: System.out.println("Exiting..."); break;
                default: System.out.println("Invalid choice");
            }
        } while (choice != 0);
        sc.close();
    }

    static void selectGame(Scanner sc) {
        System.out.println("--- Select Game ---");
        System.out.println("1. Football");
        System.out.println("2. Cricket");
        System.out.println("3. Other");
        System.out.print("Enter option: ");
        int opt = sc.nextInt();
        sc.nextLine();
        switch (opt) {
            case 1: currentSport = "Football"; break;
            case 2: currentSport = "Cricket"; break;
            default: currentSport = "Other";
        }
        System.out.println("You selected: " + currentSport);
    }

    static void addTeam(Scanner sc) {
        System.out.print("Enter number of teams to add: ");
        int count = sc.nextInt();
        sc.nextLine();
        if (count <= 0) {
            System.out.println("Number of teams must be positive.");
            return;
        }
        for (int i = 1; i <= count; i++) {
            System.out.print("Enter team " + i + " name: ");
            String name = sc.nextLine();
            if (league.containsKey(name)) {
                System.out.println("Team \"" + name + "\" already exists, skipping.");
                i--;
                continue;
            }
            league.put(name, new Team(name, currentSport));
            System.out.println("Team \"" + name + "\" added successfully for sport: " + currentSport);
        }
        autoScheduleAfterTeams(sc);
    }

    static void autoScheduleAfterTeams(Scanner sc) {
        List<String> teams = new ArrayList<>();
        for (Team t : league.values()) {
            if (t.sport.equalsIgnoreCase(currentSport)) {
                teams.add(t.name);
            }
        }
        int n = teams.size();
        if (n < 2) {
            System.out.println("Not enough teams to create a schedule (need at least 2).");
            return;
        }
        int maxPairs = n * (n - 1) / 2;
        System.out.print("Enter total number of matches to schedule now (max " + maxPairs + "): ");
        int totalMatches = sc.nextInt();
        sc.nextLine();
        if (totalMatches <= 0) {
            System.out.println("Number of matches must be positive.");
            return;
        }
        if (totalMatches > maxPairs) {
            System.out.println("Too many matches requested; limiting to " + maxPairs + " (each pair once).");
            totalMatches = maxPairs;
        }
        schedule = buildBalancedSchedule(teams, totalMatches);
        System.out.println("\n--- Automatic Match Schedule (after team entry) ---");
        int matchNo = 1;
        for (Match m : schedule) {
            System.out.println("Match " + matchNo + ": " + m.home + " vs " + m.away);
            matchNo++;
        }
        saveScheduleToCSV(); 
    }

    static void enterMatch(Scanner sc) {
        System.out.print("Team 1: ");
        String t1Name = sc.nextLine();
        System.out.print("Team 2: ");
        String t2Name = sc.nextLine();
        if (!league.containsKey(t1Name) || !league.containsKey(t2Name)) {
            System.out.println("One or both teams not found.");
            return;
        }
        Team team1 = league.get(t1Name);
        Team team2 = league.get(t2Name);
        if (!team1.sport.equalsIgnoreCase(currentSport) || !team2.sport.equalsIgnoreCase(currentSport)) {
            System.out.println("One or both teams are not registered for current sport: " + currentSport);
            return;
        }
        if (currentSport.equalsIgnoreCase("Cricket")) {
            System.out.print("Runs by " + t1Name + ": ");
            int r1 = sc.nextInt();
            System.out.print("Overs faced by " + t1Name + " (e.g., 19.4 as 19.4): ");
            double o1 = sc.nextDouble();
            System.out.print("Runs by " + t2Name + ": ");
            int r2 = sc.nextInt();
            System.out.print("Overs faced by " + t2Name + " (e.g., 20.0): ");
            double o2 = sc.nextDouble();
            sc.nextLine();
            team1.updateStatsCricket(r1, o1, r2, o2);
            team2.updateStatsCricket(r2, o2, r1, o1);
        } else {
            System.out.print("Goals by " + t1Name + ": ");
            int g1 = sc.nextInt();
            System.out.print("Goals by " + t2Name + ": ");
            int g2 = sc.nextInt();
            sc.nextLine();
            team1.updateStatsGoals(g1, g2);
            team2.updateStatsGoals(g2, g1);
        }
        System.out.println("Match result recorded.");
        savePointsTableToCSV(); // Auto-save points table after match update
    }

    static void displayTable() {
        System.out.println("\nTeam\tSport\tP\tW\tD\tL\tGF/Rs\tGA/Rc\tPts\tNRR");
        List<Team> sortedTeams = new ArrayList<>(league.values());
        sortedTeams.sort((t1, t2) -> {
            if (t1.points != t2.points) return t2.points - t1.points;
            return Double.compare(t2.getNRR(), t1.getNRR());
        });
        
        for (Team t : sortedTeams) {
            String forCol, againstCol;
            double nrr = 0.0;
            if (t.sport.equalsIgnoreCase("Cricket")) {
                forCol = String.valueOf(t.runsScored);
                againstCol = String.valueOf(t.runsConceded);
                nrr = t.getNRR();
            } else {
                forCol = String.valueOf(t.goalsFor);
                againstCol = String.valueOf(t.goalsAgainst);
            }
            System.out.printf("%s\t%s\t%d\t%d\t%d\t%d\t%s\t%s\t%d\t%.3f%n",
                    t.name, t.sport, t.played, t.won, t.drawn, t.lost,
                    forCol, againstCol, t.points, nrr);
        }
    }

    static void generateSchedule(Scanner sc) {
        List<String> teams = new ArrayList<>();
        for (Team t : league.values()) {
            if (t.sport.equalsIgnoreCase(currentSport)) {
                teams.add(t.name);
            }
        }
        int n = teams.size();
        if (n < 2) {
            System.out.println("Not enough teams to create a schedule (need at least 2).");
            return;
        }
        int maxPairs = n * (n - 1) / 2;
        System.out.print("Enter total number of matches to schedule (max " + maxPairs + "): ");
        int totalMatches = sc.nextInt();
        sc.nextLine();
        if (totalMatches <= 0) {
            System.out.println("Number of matches must be positive.");
            return;
        }
        if (totalMatches > maxPairs) {
            System.out.println("Too many matches requested; limiting to " + maxPairs + " (each pair once).");
            totalMatches = maxPairs;
        }
        schedule = buildBalancedSchedule(teams, totalMatches);
        System.out.println("\n--- Automatic Match Schedule ---");
        int matchNo = 1;
        for (Match m : schedule) {
            System.out.println("Match " + matchNo + ": " + m.home + " vs " + m.away);
            matchNo++;
        }
        saveScheduleToCSV(); // Save schedule after generation
    }

    static List<Match> buildBalancedSchedule(List<String> teams, int totalMatches) {
        List<Match> result = new ArrayList<>();
        int n = teams.size();
        List<Match> allPairs = new ArrayList<>();
        for (int i = 0; i < n - 1; i++) {
            for (int j = i + 1; j < n; j++) {
                allPairs.add(new Match(teams.get(i), teams.get(j)));
            }
        }
        Map<String, Integer> gamesPerTeam = new HashMap<>();
        for (String team : teams) {
            gamesPerTeam.put(team, 0);
        }
        for (int k = 0; k < totalMatches && !allPairs.isEmpty(); k++) {
            Match best = null;
            int bestScore = Integer.MAX_VALUE;
            for (Match m : allPairs) {
                int g1 = gamesPerTeam.get(m.home);
                int g2 = gamesPerTeam.get(m.away);
                int score = Math.max(g1, g2);
                if (score < bestScore) {
                    bestScore = score;
                    best = m;
                }
            }
            if (best == null) break;
            result.add(best);
            gamesPerTeam.put(best.home, gamesPerTeam.get(best.home) + 1);
            gamesPerTeam.put(best.away, gamesPerTeam.get(best.away) + 1);
            allPairs.remove(best);
        }
        System.out.println("Games per team (approx. equal):");
        for (String team : teams) {
            System.out.println("  " + team + " -> " + gamesPerTeam.get(team));
        }
        return result;
    }

    static void saveScheduleToCSV() {
        try (PrintWriter writer = new PrintWriter(new FileWriter("schedule.csv"))) {
            writer.println("Match_No,Home_Team,Away_Team");
            for (int i = 0; i < schedule.size(); i++) {
                Match m = schedule.get(i);
                writer.println((i+1) + "," + m.home + "," + m.away);
            }
            System.out.println("Schedule saved to schedule.csv successfully.");
        } catch (IOException e) {
            System.out.println("Error saving schedule to CSV: " + e.getMessage());
        }
    }

    static void savePointsTableToCSV() {
        try (PrintWriter writer = new PrintWriter(new FileWriter("points_table.csv"))) {
            writer.println("Team,Sport,P,W,D,L,GF_Rs,GA_Rc,Points,NRR");
            List<Team> sortedTeams = new ArrayList<>(league.values());
            sortedTeams.sort((t1, t2) -> {
                if (t1.points != t2.points) return t2.points - t1.points;
                return Double.compare(t2.getNRR(), t1.getNRR());
            });
            
            for (Team t : sortedTeams) {
                String forCol, againstCol;
                double nrr = 0.0;
                if (t.sport.equalsIgnoreCase("Cricket")) {
                    forCol = String.valueOf(t.runsScored);
                    againstCol = String.valueOf(t.runsConceded);
                    nrr = t.getNRR();
                } else {
                    forCol = String.valueOf(t.goalsFor);
                    againstCol = String.valueOf(t.goalsAgainst);
                }
                writer.printf("%s,%s,%d,%d,%d,%d,%s,%s,%d,%.3f%n",
                        t.name, t.sport, t.played, t.won, t.drawn, t.lost,
                        forCol, againstCol, t.points, nrr);
            }
            System.out.println("Points table saved to points_table.csv successfully.");
        } catch (IOException e) {
            System.out.println("Error saving points table to CSV: " + e.getMessage());
        }
    }

    static void saveToFile() {
        try {
            ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("league.dat"));
            oos.writeObject(league);
            oos.close();
            System.out.println("League table saved to file successfully.");
        } catch (IOException e) {
            System.out.println("File saving error: " + e.getMessage());
        }
    }

    static void loadFromFile() {
        try {
            ObjectInputStream ois = new ObjectInputStream(new FileInputStream("league.dat"));
            league = (HashMap<String, Team>) ois.readObject();
            ois.close();
            System.out.println("League table loaded from file successfully.");
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("File loading error: " + e.getMessage());
        }
    }
}
