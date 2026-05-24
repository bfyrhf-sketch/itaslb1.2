import java.sql.*;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws SQLException {
        Scanner scan = new Scanner(System.in);
        lab2 a = new lab2();
        a.sozd();
        while (true) {
            System.out.println("Выберите действие");
            System.out.println("1.Ввести две строки");
            System.out.println("2.Вывести строки");
            System.out.println("3.Вывести строки в таблицу");
            System.out.println("4.Вывести таблицу в строки");
            System.out.println("5.Вывести длину строк");
            System.out.println("6.Объединить строки");
            System.out.println("7.Сравнить строки");
            System.out.println("8.Вывести все таблицы");
            System.out.println("9.Вывести данные в excel");
            System.out.println("0.Завершение работы");
            int vib = scan.nextInt();
            if (vib == 0) break;
            if (vib == 1) a.cstrok();
            if (vib == 2) a.viv();
            if (vib == 3) a.zap();
            if (vib == 4) a.otkr();
            if (vib == 5) a.schet();
            if (vib == 6) a.obed();
            if (vib == 7) a.srav();
            if (vib == 8) a.tabli();
            if (vib == 9) a.exel();
        }
    }
}

class lab2 {
    String[] strok = new String[2];
    Scanner scan = new Scanner(System.in);
    String tablename;
    Statement stat;
    Connection conn;

    void sozd() throws SQLException {
        Scanner scan = new Scanner(System.in);
        String url = "jdbc:postgresql://localhost:5432/postgres";
        System.out.println("Введите название таблицы");
        tablename = scan.nextLine();
        try {
            conn = DriverManager.getConnection(url, "postgres", "postgres");
            System.out.println("Подключение прошло успешно");
        } catch (SQLException e) {
            System.out.println("Не удалось подключиться к базе данных");
            System.out.println(e);
        }
        if (conn == null) System.out.println("Нет подключения к БД");
        stat = conn.createStatement();
    }

    void cstrok() {
        scan.nextLine();
        System.out.println("Введите первую строку (не менее 50 символов):");
        while (true) { strok[0] = scan.nextLine(); if (strok[0].length() >= 50) break;
            System.out.println("Нужно не менее 50 символов!"); }
        System.out.println("Введите вторую строку (не менее 50 символов):");
        while (true) { strok[1] = scan.nextLine(); if (strok[1].length() >= 50) break;
            System.out.println("Нужно не менее 50 символов!"); }
    }

    void viv() {
        System.out.println(strok[0]);
        System.out.println(strok[1]);
    }

    void zap() throws SQLException {
        String createSQL = "CREATE TABLE IF NOT EXISTS " + tablename + " (tt1 VARCHAR(500), tt2 VARCHAR(500))";
        stat.executeUpdate(createSQL);
        System.out.println("Таблица '" + tablename + "' создана или уже существует");
        stat.executeUpdate("DELETE FROM " + tablename);
        PreparedStatement ps = conn.prepareStatement("INSERT INTO " + tablename + " (tt1, tt2) VALUES (?,?)");
        ps.setString(1, strok[0]);
        ps.setString(2, strok[1]);
        ps.executeUpdate();
        System.out.println("Строки успешно сохранены в таблицу");
        ps.close();
    }

    void otkr() throws SQLException {
        ResultSet rs = stat.executeQuery("SELECT tt1, tt2 FROM " + tablename);
        if (rs.next()) {
            strok[0] = rs.getString("tt1");
            strok[1] = rs.getString("tt2");
            System.out.println("Данные загружены из таблицы");
        } else {
            System.out.println("В таблице нет данных");
        }
        rs.close();
    }

    void schet() {
        System.out.println("Длина строки 1: " + strok[0].length());
        System.out.println("Длина строки 2: " + strok[1].length());
    }

    void obed() {
        strok[0] = strok[0] + strok[1];
        System.out.println("Объединённая строка: " + strok[0]);
    }

    void srav() {
        boolean eq = strok[0].equals(strok[1]);
        int cmp = strok[0].compareTo(strok[1]);
        System.out.println("equals: " + eq);
        System.out.println("compareTo: " + cmp);
        if (cmp == 0) System.out.println("Строки одинаковы");
        else if (cmp < 0) System.out.println("Первая строка меньше второй");
        else System.out.println("Первая строка больше второй");
    }

    void tabli() throws SQLException {
        ResultSet rs = stat.executeQuery("SELECT table_name FROM information_schema.tables " +
                "WHERE table_schema = 'public' AND table_type = 'BASE TABLE' ORDER BY table_name");
        System.out.println("\n=== Список всех таблиц в базе данных ===");
        int count = 0;
        while (rs.next()) { count++; System.out.println(count + ". " + rs.getString("table_name")); }
        if (count == 0) System.out.println("Таблиц не найдено");
        else System.out.println("Всего таблиц: " + count);
        rs.close();
    }

    void exel() throws SQLException {
        ResultSet rs = stat.executeQuery("SELECT tt1, tt2 FROM " + tablename);
        String filePath = System.getProperty("user.home") + "/Desktop/table_" + tablename + ".csv";
        try (java.io.FileWriter writer = new java.io.FileWriter(filePath, false)) {
            while (rs.next()) {
                String s1 = rs.getString("tt1") != null ? rs.getString("tt1") : "";
                String s2 = rs.getString("tt2") != null ? rs.getString("tt2") : "";
                writer.write(s1 + ";" + s2 + ";" + s1.length() + ";" + s2.length() + "\n");
            }
            System.out.println("\nТаблица '" + tablename + "' успешно экспортирована в Excel!");
            System.out.println("Файл сохранён: " + filePath);
            System.out.println("Откройте файл в Excel (разделитель - точка с запятой)");
        } catch (java.io.IOException e) {
            System.out.println("Ошибка при создании файла: " + e.getMessage());
        } finally {
            rs.close();
        }
    }
}