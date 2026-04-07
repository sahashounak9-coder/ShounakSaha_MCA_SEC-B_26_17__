import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        int choice;

        do {
            System.out.println("\n===== Food Bank System =====");
            System.out.println("1. Record Donation");
            System.out.println("2. Register Family");
            System.out.println("3. Distribute Food");
            System.out.println("4. View Stock");
            System.out.println("5. Exit");
            System.out.print("Enter choice: ");

            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1 -> donation(sc);
                case 2 -> family(sc);
                case 3 -> distribute(sc);
                case 4 -> stock();
                case 5 -> System.out.println("Exit");
                default -> System.out.println("Invalid choice");
            }

        } while (choice != 5);
    }

    static void donation(Scanner sc) {
        System.out.print("Donor: ");
        String donor = sc.nextLine();

        System.out.print("Item: ");
        String item = sc.nextLine();

        System.out.print("Qty: ");
        double qty = sc.nextDouble();
        sc.nextLine();

        try {
            Connection con = DBConnection.getConnection();
            if (con == null) return;

            String sql = "INSERT INTO donations (donor,item,qty_kg) VALUES (?,?,?)";
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, donor);
            ps.setString(2, item);
            ps.setDouble(3, qty);

            ps.executeUpdate();
            System.out.println("Donation added!");

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    static void family(Scanner sc) {
        System.out.print("Name: ");
        String name = sc.nextLine();

        System.out.print("Address: ");
        String addr = sc.nextLine();

        System.out.print("Size: ");
        int size = sc.nextInt();
        sc.nextLine();

        try {
            Connection con = DBConnection.getConnection();
            if (con == null) return;

            String sql = "INSERT INTO families (name,address,size) VALUES (?,?,?)";
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, name);
            ps.setString(2, addr);
            ps.setInt(3, size);

            ps.executeUpdate();
            System.out.println("Family added!");

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    static void distribute(Scanner sc) {
        System.out.print("Family ID: ");
        int id = sc.nextInt();
        sc.nextLine();

        System.out.print("Item: ");
        String item = sc.nextLine();

        System.out.print("Qty: ");
        double qty = sc.nextDouble();
        sc.nextLine();

        try {
            Connection con = DBConnection.getConnection();
            if (con == null) return;

            String sql = "INSERT INTO distributions (fam_id,item,qty_kg) VALUES (?,?,?)";
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, id);
            ps.setString(2, item);
            ps.setDouble(3, qty);

            ps.executeUpdate();
            System.out.println("Distributed!");

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    static void stock() {
        try {
            Connection con = DBConnection.getConnection();
            if (con == null) return;

            String sql = """
                SELECT item,
                SUM(donated_qty)-SUM(dist_qty) AS stock
                FROM (
                    SELECT item, qty_kg donated_qty, 0 dist_qty FROM donations
                    UNION ALL
                    SELECT item, 0, qty_kg FROM distributions
                ) t
                GROUP BY item
            """;

            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                System.out.println(rs.getString("item") + " : " +
                        rs.getDouble("stock") + " kg");
            }

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}
