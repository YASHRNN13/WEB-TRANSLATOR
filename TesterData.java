import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class TesterData {
    private static final String URL =
        "jdbc:mysql://localhost:3306/translator" +
        "?useUnicode=true&characterEncoding=UTF-8" +
        "&characterSetResults=UTF-8&connectionCollation=utf8mb4_unicode_ci";
    private static final String USER = "root";
    private static final String PASSWORD = "ditter";

    static { ensureTable(); }

    public static void ensureTable() {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement()) {
            String sql = """
                CREATE TABLE IF NOT EXISTS translations (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    input_text   TEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci,
                    output_text  TEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci,
                    from_lang    VARCHAR(50),
                    to_lang      VARCHAR(50),
                    time_stamp   DATETIME
                ) CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci
            """;
            stmt.execute(sql);
            System.out.println("Table check complete.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void saveTranslation(String input, String output, String from, String to) {
        String insert = "INSERT INTO translations (input_text, output_text, from_lang, to_lang, time_stamp) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement ps = conn.prepareStatement(insert)) {

            String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            ps.setString(1, input);
            ps.setString(2, output);
            ps.setString(3, from);
            ps.setString(4, to);
            ps.setString(5, time);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public static java.util.List<String[]> getTranslationsGrid() {
        java.util.List<String[]> list = new ArrayList<>();
        String select = "SELECT id, input_text, output_text, from_lang, to_lang, time_stamp FROM translations ORDER BY id ASC";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(select)) {

            while (rs.next()) {
                String[] row = new String[]{
                    String.valueOf(rs.getInt(1)),
                    rs.getString(2),
                    rs.getString(3),
                    rs.getString(4),
                    rs.getString(5),
                    String.valueOf(rs.getTimestamp(6))
                };
                list.add(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
