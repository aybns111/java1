package com.example.grade;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Scanner;

/**
 * 程序入口：控制台菜单界面。
 * 对应课程知识点：Scanner 输入、switch 分支、while 循环、异常处理、程序流程控制。
 */
public class Main {

    /** 数据保存文件（CSV），放在程序运行目录下 */
    private static final String DATA_FILE = "data.csv";

    private static GradeManager manager = new GradeManager();
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        // 启动时尝试读取已有数据；文件不存在则按空数据库处理
        File dataFile = new File(DATA_FILE);
        if (dataFile.exists()) {
            try {
                manager.loadFromFile(DATA_FILE);
                System.out.println("已加载 " + manager.getCount() + " 条历史数据。");
            } catch (IOException e) {
                System.out.println("数据文件读取失败，将按空数据库启动：" + e.getMessage());
            }
        } else {
            System.out.println("未找到历史数据文件，将从空数据库开始。");
        }

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readIntInRange("请输入菜单编号：", 0, 7);
            switch (choice) {
                case 1:
                    addStudent();
                    break;
                case 2:
                    listAllStudents();
                    break;
                case 3:
                    updateStudent();
                    break;
                case 4:
                    removeStudent();
                    break;
                case 5:
                    listSortedByTotal();
                    break;
                case 6:
                    showStatistics();
                    break;
                case 7:
                    saveData();
                    break;
                case 0:
                    saveData(); // 退出前自动保存
                    System.out.println("感谢使用，程序已退出。");
                    running = false;
                    break;
                default:
                    System.out.println("无效选项，请重新输入。");
            }
        }
        scanner.close();
    }

    /** 打印主菜单 */
    private static void printMenu() {
        System.out.println("\n===== 学生成绩管理系统 =====");
        System.out.println("1. 添加学生");
        System.out.println("2. 查看全部学生");
        System.out.println("3. 修改学生成绩");
        System.out.println("4. 删除学生");
        System.out.println("5. 按总分排序查看");
        System.out.println("6. 统计信息");
        System.out.println("7. 保存数据到文件");
        System.out.println("0. 退出（自动保存）");
    }

    /** 1. 添加学生 */
    private static void addStudent() {
        System.out.println("\n--- 添加学生 ---");
        String id = readNonEmptyLine("学号：");
        if (manager.findById(id) != null) {
            System.out.println("该学号已存在，添加失败。");
            return;
        }
        String name = readNonEmptyLine("姓名：");
        int chinese = readIntInRange("语文成绩（0-100）：", 0, 100);
        int math = readIntInRange("数学成绩（0-100）：", 0, 100);
        int english = readIntInRange("英语成绩（0-100）：", 0, 100);

        Student student = new Student(id, name, chinese, math, english);
        if (manager.addStudent(student)) {
            System.out.println("添加成功：" + name);
        } else {
            System.out.println("添加失败：学号已存在。");
        }
    }

    /** 2. 查看全部学生 */
    private static void listAllStudents() {
        System.out.println("\n--- 全部学生 ---");
        printTable(manager.listAll());
    }

    /** 3. 修改学生成绩 */
    private static void updateStudent() {
        System.out.println("\n--- 修改学生成绩 ---");
        String id = readNonEmptyLine("请输入要修改的学号：");
        Student target = manager.findById(id);
        if (target == null) {
            System.out.println("未找到该学号的学生。");
            return;
        }
        System.out.println("当前信息：" + target);
        System.out.print("新姓名（直接回车保持不变，当前：" + target.getName() + "）：");
        String name = scanner.nextLine().trim();
        if (!name.isEmpty()) {
            target.setName(name);
        }
        int chinese = readIntInRange("新语文成绩（0-100）：", 0, 100);
        int math = readIntInRange("新数学成绩（0-100）：", 0, 100);
        int english = readIntInRange("新英语成绩（0-100）：", 0, 100);
        target.setChinese(chinese);
        target.setMath(math);
        target.setEnglish(english);
        System.out.println("修改成功：" + target);
    }

    /** 4. 删除学生 */
    private static void removeStudent() {
        System.out.println("\n--- 删除学生 ---");
        String id = readNonEmptyLine("请输入要删除的学号：");
        if (manager.removeStudent(id)) {
            System.out.println("删除成功。");
        } else {
            System.out.println("未找到该学号的学生。");
        }
    }

    /** 5. 按总分降序查看 */
    private static void listSortedByTotal() {
        System.out.println("\n--- 按总分从高到低排序 ---");
        printTable(manager.sortByTotalDesc());
    }

    /** 6. 统计信息 */
    private static void showStatistics() {
        System.out.println("\n--- 统计信息 ---");
        if (manager.getCount() == 0) {
            System.out.println("暂无学生数据。");
            return;
        }
        System.out.println("学生人数：" + manager.getCount());
        System.out.printf("平均总分：%.2f%n", manager.getAverageTotal());
        Student top = manager.getTopStudent();
        Student bottom = manager.getBottomStudent();
        if (top != null) {
            System.out.println("总分最高：" + top.getName() + "（" + top.getTotalScore() + " 分）");
        }
        if (bottom != null) {
            System.out.println("总分最低：" + bottom.getName() + "（" + bottom.getTotalScore() + " 分）");
        }
        System.out.println("有不及格科目的人数：" + manager.getFailedCount());
    }

    /** 7. 保存数据 */
    private static void saveData() {
        try {
            manager.saveToFile(DATA_FILE);
            System.out.println("数据已保存到 " + DATA_FILE + "，共 " + manager.getCount() + " 条。");
        } catch (IOException e) {
            System.out.println("保存失败：" + e.getMessage());
        }
    }

    /** 打印学生表格 */
    private static void printTable(List<Student> list) {
        if (list == null || list.isEmpty()) {
            System.out.println("暂无学生数据。");
            return;
        }
        System.out.printf("%-10s %-8s %6s %6s %6s %8s %8s%n",
                "学号", "姓名", "语文", "数学", "英语", "总分", "平均分");
        System.out.println("------------------------------------------------------------");
        for (Student s : list) {
            System.out.println(s);
        }
    }

    /**
     * 读取一个指定范围内的整数，输入不合法时循环重输。
     */
    private static int readIntInRange(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("请输入 " + min + " 到 " + max + " 之间的整数。");
            } catch (NumberFormatException e) {
                System.out.println("输入不是有效整数，请重新输入。");
            }
        }
    }

    /**
     * 读取一行非空文本。
     */
    private static String readNonEmptyLine(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("内容不能为空，请重新输入。");
        }
    }
}
