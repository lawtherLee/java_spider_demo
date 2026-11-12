package com.jdspider.utils;

import com.mchange.v2.c3p0.ComboPooledDataSource;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * c3p0 连接池工具类。
 * 会自动读取 classpath 根目录下的 c3p0-config.xml（即 src/main/resources/c3p0-config.xml）。
 */
public class C3P0Utils {

    /**
     * 数据源全局唯一，类加载时创建一次连接池。
     */
    private static final ComboPooledDataSource DATA_SOURCE = new ComboPooledDataSource();

    private C3P0Utils() {
    }

    /**
     * 获取数据源，需要手动关闭资源时可以用它。
     */
    public static ComboPooledDataSource getDataSource() {
        return DATA_SOURCE;
    }

    /**
     * 从连接池获取连接。使用完调用 close() 会把连接归还到池里，而不是真正关闭。
     */
    public static Connection getConnection() throws SQLException {
        return DATA_SOURCE.getConnection();
    }

    /**
     * 按 ResultSet -> Statement -> Connection 的顺序关闭资源，任意一个为 null 会跳过。
     */
    public static void close(ResultSet rs, Statement stmt, Connection conn) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        if (stmt != null) {
            try {
                stmt.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public static void close(Statement stmt, Connection conn) {
        close(null, stmt, conn);
    }

    public static void close(Connection conn) {
        close(null, null, conn);
    }
}
