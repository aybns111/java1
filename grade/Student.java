package com.example.grade;

/**
 * 学生实体类：封装学号、姓名和三门课程成绩。
 * 对应课程知识点：类与对象、封装（private 字段 + getter/setter）。
 */
public class Student {

    /** 学号（唯一标识） */
    private String id;
    /** 姓名 */
    private String name;
    /** 语文成绩 */
    private int chinese;
    /** 数学成绩 */
    private int math;
    /** 英语成绩 */
    private int english;

    /**
     * 构造方法。
     *
     * @param id      学号
     * @param name    姓名
     * @param chinese 语文成绩（0-100）
     * @param math    数学成绩（0-100）
     * @param english 英语成绩（0-100）
     */
    public Student(String id, String name, int chinese, int math, int english) {
        this.id = id;
        this.name = name;
        this.chinese = chinese;
        this.math = math;
        this.english = english;
    }

    /** 计算总分 */
    public int getTotalScore() {
        return chinese + math + english;
    }

    /** 计算平均分（保留两位小数由调用方格式化） */
    public double getAverageScore() {
        return getTotalScore() / 3.0;
    }

    /** 是否有任意一科不及格（低于 60 分） */
    public boolean hasFailedSubject() {
        return chinese < 60 || math < 60 || english < 60;
    }

    /**
     * 转换为 CSV 一行文本，用于保存到文件。
     * 字段顺序：id,name,chinese,math,english
     */
    public String toCsvLine() {
        return id + "," + name + "," + chinese + "," + math + "," + english;
    }

    /**
     * 从 CSV 一行文本解析出学生对象。
     *
     * @param line CSV 文本行
     * @return 解析得到的 Student
     * @throws IllegalArgumentException 当格式不正确时抛出
     */
    public static Student fromCsvLine(String line) {
        String[] parts = line.split(",");
        if (parts.length != 5) {
            throw new IllegalArgumentException("CSV 格式不正确：" + line);
        }
        String id = parts[0].trim();
        String name = parts[1].trim();
        int chinese = Integer.parseInt(parts[2].trim());
        int math = Integer.parseInt(parts[3].trim());
        int english = Integer.parseInt(parts[4].trim());
        return new Student(id, name, chinese, math, english);
    }

    // ===== getter / setter =====

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getChinese() {
        return chinese;
    }

    public void setChinese(int chinese) {
        this.chinese = chinese;
    }

    public int getMath() {
        return math;
    }

    public void setMath(int math) {
        this.math = math;
    }

    public int getEnglish() {
        return english;
    }

    public void setEnglish(int english) {
        this.english = english;
    }

    /** 控制台表格输出用的一行文本 */
    @Override
    public String toString() {
        return String.format("%-10s %-8s %6d %6d %6d %8d %8.2f",
                id, name, chinese, math, english, getTotalScore(), getAverageScore());
    }
}
