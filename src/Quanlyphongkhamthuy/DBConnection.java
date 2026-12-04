package Quanlyphongkhamthuy;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Kết nối SQL Server qua JDBC (mssql-jdbc) và tiện ích băm mật khẩu SHA-256.
 * Thông số kết nối được lưu tại file db.properties ở thư mục gốc dự án.
 */
public class DBConnection {

    private static final String CONFIG_FILE = "db.properties";

    private static String server = "localhost\\SQLEXPRESS";
    private static String port = "";
    private static String database = "QuanLyPhongKhamThuY";
    private static String user = "sa";
    private static String password = "";

    static {
        loadConfig();
    }

    public static void loadConfig() {
        File f = new File(CONFIG_FILE);
        if (!f.exists()) return;
        Properties p = new Properties();
        try (FileInputStream fis = new FileInputStream(f)) {
            p.load(fis);
            server = p.getProperty("db.server", server).trim();
            port = p.getProperty("db.port", port).trim();
            database = p.getProperty("db.database", database).trim();
            user = p.getProperty("db.user", user).trim();
            password = p.getProperty("db.password", password);
        } catch (IOException ignored) {
        }
    }

    public static void saveConfig(String s, String pt, String db, String u, String pw) throws IOException {
        server = s.trim();
        port = pt.trim();
        database = db.trim();
        user = u.trim();
        password = pw;

        Properties p = new Properties();
        p.setProperty("db.server", server);
        p.setProperty("db.port", port);
        p.setProperty("db.database", database);
        p.setProperty("db.user", user);
        p.setProperty("db.password", password);
        try (FileOutputStream fos = new FileOutputStream(CONFIG_FILE)) {
            p.store(fos, "Cau hinh ket noi SQL Server - Quan Ly Phong Kham Thu Y");
        }
    }

    public static String buildUrl(String srv, String pt, String db) {
        String host = srv.trim();
        if (!pt.trim().isEmpty() && !host.contains("\\") && !host.contains(":")) {
            host = host + ":" + pt.trim();
        }
        return "jdbc:sqlserver://" + host
                + ";databaseName=" + db.trim()
                + ";encrypt=true;trustServerCertificate=true;loginTimeout=5;";
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Chưa gắn thư viện mssql-jdbc vào Libraries của NetBeans.", e);
        }
        return DriverManager.getConnection(buildUrl(server, port, database), user, password);
    }

    public static void testConnection(String srv, String pt, String db, String u, String pw) throws SQLException {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Chưa có driver mssql-jdbc.", e);
        }
        try (Connection conn = DriverManager.getConnection(buildUrl(srv, pt, db), u.trim(), pw)) {
            if (conn == null || conn.isClosed()) {
                throw new SQLException("Không mở được kết nối SQL Server.");
            }
        }
    }

    /** Băm SHA-256 hex chữ thường (khớp với HASHBYTES('SHA2_256', ...) trong SQL Server). */
    public static String sha256(String raw) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(raw.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static boolean checkPassword(String raw, String storedHash) {
        if (raw == null || storedHash == null) return false;
        byte[] a = sha256(raw).getBytes(StandardCharsets.UTF_8);
        byte[] b = storedHash.trim().toLowerCase().getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(a, b);
    }

    public static String getServer() { return server; }
    public static String getPort() { return port; }
    public static String getDatabase() { return database; }
    public static String getUser() { return user; }
    public static String getPassword() { return password; }
}
