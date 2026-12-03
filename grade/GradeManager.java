package com.example.grade;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * 成绩管理业务类：负责学生数据的增删改查、排序、统计，以及 CSV 文件的保存与读取。
 * 对应课程知识点：ArrayList 集合、Comparator 排序、文件 I/O、异常处理。
 */
public class GradeManager {

    /** 保存所有学生的集合 */
    private List<Student> students = new ArrayList<Student>();

    /**
     * 按学号查找学生。
     *
     * @param id 学号
     * @return 找到的学生；不存在返回 null
     */
    public Student findById(String id) {
        for (Student s : students) {
            if (s.getId().equals(id)) {
                return s;
            }
        }
        return null;
    }

    /**
     * 添加学生。
     *
     * @param student 待添加的学生
     * @return true 添加成功；false 学号已存在
     */
    public boolean addStudent(Student student) {
        if (findById(student.getId()) != null) {
            return false;
        }
        students.add(student);
        return true;
    }

    /**
     * 按学号删除学生。
     *
     * @param id 学号
     * @return true 删除成功；false 不存在
     */
    public boolean removeStudent(String id) {
        Student target = findById(id);
        if (target == null) {
            return false;
        }
        students.remove(target);
        return true;
    }

    /**
     * 返回全部学生的只读视图（供界面层遍历输出）。
     */
    public List<Student> listAll() {
        return students;
    }

    /**
     * 按总分从高到低排序，返回排序后的新列表，不改变原集合顺序。
     */
    public List<Student> sortByTotalDesc() {
        List<Student> sorted = new ArrayList<Student>(students);
        Collections.sort(sorted, new Comparator<Student>() {
            @Override
            public int compare(Student a, Student b) {
                // 总分降序：b - a
                return b.getTotalScore() - a.getTotalScore();
            }
        });
        return sorted;
    }

    /** 学生人数 */
    public int getCount() {
        return students.size();
    }

    /** 全体学生总分的平均值；无学生时返回 0 */
    public double getAverageTotal() {
        if (students.isEmpty()) {
            return 0;
        }
        int sum = 0;
        for (Student s : students) {
            sum += s.getTotalScore();
        }
        return sum / (double) students.size();
    }

    /** 总分最高的学生；无学生时返回 null */
    public Student getTopStudent() {
        if (students.isEmpty()) {
            return null;
        }
        Student top = students.get(0);
        for (Student s : students) {
            if (s.getTotalScore() > top.getTotalScore()) {
                top = s;
            }
        }
        return top;
    }

    /** 总分最低的学生；无学生时返回 null */
    public Student getBottomStudent() {
        if (students.isEmpty()) {
            return null;
        }
        Student bottom = students.get(0);
        for (Student s : students) {
            if (s.getTotalScore() < bottom.getTotalScore()) {
                bottom = s;
            }
        }
        return bottom;
    }

    /** 有不及格科目的学生人数 */
    public int getFailedCount() {
        int count = 0;
        for (Student s : students) {
            if (s.hasFailedSubject()) {
                count++;
            }
        }
        return count;
    }

    /**
     * 将全部学生保存到 CSV 文件（覆盖写入）。
     *
     * @param filePath 文件路径
     * @throws IOException 文件写入失败时抛出
     */
    public void saveToFile(String filePath) throws IOException {
        OutputStreamWriter writer = new OutputStreamWriter(
                new FileOutputStream(filePath), StandardCharsets.UTF_8);
        // 写入表头
        writer.write("id,name,chinese,math,english\n");
        for (Student s : students) {
            writer.write(s.toCsvLine() + "\n");
        }
        writer.close();
    }

    /**
     * 从 CSV 文件读取学生数据；文件不存在时按空数据处理。
     *
     * @param filePath 文件路径
     * @throws IOException 文件读取失败时抛出
     */
    public void loadFromFile(String filePath) throws IOException {
        students.clear();
        BufferedReader reader = new BufferedReader(new InputStreamReader(
                new FileInputStream(filePath), StandardCharsets.UTF_8));
        String line;
        boolean firstLine = true;
        while ((line = reader.readLine()) != null) {
            if (line.trim().isEmpty()) {
                continue;
            }
            // 跳过表头
            if (firstLine) {
                firstLine = false;
                if (line.startsWith("id,")) {
                    continue;
                }
            }
            try {
                students.add(Student.fromCsvLine(line));
            } catch (IllegalArgumentException e) {
                // 跳过格式错误的行，保证程序不中断
                System.out.println("警告：跳过格式错误的数据行 -> " + line);
            }
        }
        reader.close();
    }
}
