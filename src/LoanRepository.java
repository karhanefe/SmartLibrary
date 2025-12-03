import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LoanRepository {

    public void add(Loan loan) {
        String sql = "INSERT INTO loans(bookId, studentId, dateBorrowed, dateReturned) VALUES (?, ?, ?, ?)";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, loan.getBookId());
            ps.setInt(2, loan.getStudentId());
            ps.setString(3, loan.getDateBorrowed());
            ps.setString(4, loan.getDateReturned());
            ps.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Ödünç eklenirken hata: " + e.getMessage());
        }
    }

    public void update(Loan loan) {
        String sql = "UPDATE loans SET bookId = ?, studentId = ?, dateBorrowed = ?, dateReturned = ? WHERE id = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, loan.getBookId());
            ps.setInt(2, loan.getStudentId());
            ps.setString(3, loan.getDateBorrowed());
            ps.setString(4, loan.getDateReturned());
            ps.setInt(5, loan.getId());
            ps.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Ödünç güncellenirken hata: " + e.getMessage());
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM loans WHERE id = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Ödünç silinirken hata: " + e.getMessage());
        }
    }

    public Loan getById(int id) {
        String sql = "SELECT * FROM loans WHERE id = ?";
        Loan loan = null;

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                loan = new Loan(
                        rs.getInt("id"),
                        rs.getInt("bookId"),
                        rs.getInt("studentId"),
                        rs.getString("dateBorrowed"),
                        rs.getString("dateReturned")
                );
            }

        } catch (SQLException e) {
            System.out.println("Ödünç getirilirken hata: " + e.getMessage());
        }

        return loan;
    }

    public List<Loan> getAll() {
        String sql = "SELECT * FROM loans";
        List<Loan> loans = new ArrayList<>();

        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                loans.add(new Loan(
                        rs.getInt("id"),
                        rs.getInt("bookId"),
                        rs.getInt("studentId"),
                        rs.getString("dateBorrowed"),
                        rs.getString("dateReturned")
                ));
            }

        } catch (SQLException e) {
            System.out.println("Ödünçler listelenirken hata: " + e.getMessage());
        }

        return loans;
    }

    // Kitap şu anda ödünçte mi? (iade edilmemişse)
    public boolean isBookOnLoan(int bookId) {
        String sql = "SELECT COUNT(*) AS cnt FROM loans " +
                "WHERE bookId = ? AND (dateReturned IS NULL OR dateReturned = '')";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, bookId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt("cnt") > 0;
            }

        } catch (SQLException e) {
            System.out.println("Kitap ödünç kontrolünde hata: " + e.getMessage());
        }

        return false;
    }

    // Kitap geri teslim
    public void returnBook(int loanId, String dateReturned) {
        String sql = "UPDATE loans SET dateReturned = ? WHERE id = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, dateReturned);
            ps.setInt(2, loanId);
            ps.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Kitap iade edilirken hata: " + e.getMessage());
        }
    }
}
