package csu.web.mypetstore.persistance;

import java.sql.*;

public class DBUtil {
    private static final String DRIVE = "com.mysql.cj.jdbc.Driver";
    private static final String URL = "jdbc:mysql://localhost:3306/mystore";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "root";
    public static Connection getConnection() {
        Connection conn = null;
        try{
            Class.forName(DRIVE);
            conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);
//            if(conn != null) {
//                System.out.println("连接成功");
//            }else{
//                System.out.println("连接失败");
//            }
        } catch(Exception e){
            e.printStackTrace();
        }
        return conn;
    }
    public static void closeConnection(Connection conn) {
        if(conn != null) {
            try {
                conn.close();
            }catch(Exception e) {
                e.printStackTrace();
            }
        }
    }
    public static void closePreparedStatement(PreparedStatement ps) {
        if(ps != null) {
            try{
                ps.close();
            }catch(Exception e) {
                e.printStackTrace();
            }
        }
    }
    public static void closeStatement(Statement stmt) {
        if(stmt != null) {
            try {
                stmt.close();
            }catch(Exception e) {
                e.printStackTrace();
            }
        }
    }
    public static void closeResultSet(ResultSet rs) {
        if(rs != null) {
            try {
                rs.close();
            }catch(Exception e) {
                e.printStackTrace();
            }
        }
    }

//    public static void main(String[] args) {
//        System.out.println(DBUtil.getConnection());
//    }
}
