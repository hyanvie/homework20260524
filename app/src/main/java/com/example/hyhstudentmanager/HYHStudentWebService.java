package com.example.hyhstudentmanager;

import android.net.Uri;
import android.util.Xml;

import org.xmlpull.v1.XmlPullParser;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

// WebService 接口访问工具类
public final class HYHStudentWebService {
    // 服务端基础地址
    private static final String BASE_URL = "http://2452x7g449.wicp.vip:9998/Service1.asmx";
    // 网络超时时间
    private static final int TIMEOUT_MS = 10000;

    // 工具类不需要创建对象
    private HYHStudentWebService() {
    }

    // 查询全部学生记录
    public static List<Student> queryStudents() throws Exception {
        HttpURLConnection connection = createGetConnection(BASE_URL + "/QueryStudents");
        try (InputStream inputStream = new BufferedInputStream(connection.getInputStream())) {
            return parseStudents(inputStream);
        } finally {
            connection.disconnect();
        }
    }

    // 插入学生记录
    public static boolean insertStudent(String name, String dept, int age, String phone) throws Exception {
        String form = buildForm("name", name, "dept", dept, "age", String.valueOf(age), "phone", phone);
        return requestBooleanResult(BASE_URL + "/insertStudent", form);
    }

    // 修改学生记录
    public static boolean updateStudent(int id, String name, String dept, int age, String phone) throws Exception {
        String form = buildForm(
                "id", String.valueOf(id),
                "name", name,
                "dept", dept,
                "age", String.valueOf(age),
                "phone", phone
        );
        return requestBooleanResult(BASE_URL + "/updateStudent", form);
    }

    // 删除学生记录
    public static boolean deleteStudent(int id) throws Exception {
        String form = buildForm("id", String.valueOf(id));
        return requestBooleanResult(BASE_URL + "/deleteStudent", form);
    }

    // 统一处理增删改请求结果
    private static boolean requestBooleanResult(String targetUrl, String form) throws Exception {
        HttpURLConnection connection = createPostConnection(targetUrl, form);
        try (InputStream inputStream = new BufferedInputStream(connection.getInputStream())) {
            String resultText = readAll(inputStream).trim();
            return resultText.contains(">1<") || resultText.contains(">true<");
        } finally {
            connection.disconnect();
        }
    }

    // 创建 GET 连接
    private static HttpURLConnection createGetConnection(String targetUrl) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(targetUrl).openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(TIMEOUT_MS);
        connection.setReadTimeout(TIMEOUT_MS);
        connection.setDoInput(true);
        return connection;
    }

    // 创建 POST 连接并写入表单数据
    private static HttpURLConnection createPostConnection(String targetUrl, String form) throws IOException {
        byte[] payload = form.getBytes(StandardCharsets.UTF_8);
        HttpURLConnection connection = (HttpURLConnection) new URL(targetUrl).openConnection();
        connection.setRequestMethod("POST");
        connection.setConnectTimeout(TIMEOUT_MS);
        connection.setReadTimeout(TIMEOUT_MS);
        connection.setDoInput(true);
        connection.setDoOutput(true);
        connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");
        connection.setFixedLengthStreamingMode(payload.length);
        try (OutputStream outputStream = connection.getOutputStream()) {
            outputStream.write(payload);
        }
        return connection;
    }

    // 拼接表单参数
    private static String buildForm(String... values) {
        Uri.Builder builder = new Uri.Builder();
        for (int i = 0; i < values.length; i += 2) {
            builder.appendQueryParameter(values[i], values[i + 1]);
        }
        String query = builder.build().getEncodedQuery();
        return query == null ? "" : query;
    }

    // 解析 XML 数据集
    private static List<Student> parseStudents(InputStream inputStream) throws Exception {
        List<Student> students = new ArrayList<>();
        XmlPullParser parser = Xml.newPullParser();
        parser.setInput(inputStream, "utf-8");

        int eventType = parser.getEventType();
        Integer id = null;
        String name = "";
        String dept = "";
        Integer age = 0;
        String phone = "";

        while (eventType != XmlPullParser.END_DOCUMENT) {
            if (eventType == XmlPullParser.START_TAG) {
                String tagName = parser.getName();
                switch (tagName) {
                    case "Table":
                        id = null;
                        name = "";
                        dept = "";
                        age = 0;
                        phone = "";
                        break;
                    case "id":
                        id = safeParseInt(parser.nextText());
                        break;
                    case "name":
                        name = parser.nextText().trim();
                        break;
                    case "dept":
                        dept = parser.nextText().trim();
                        break;
                    case "age":
                        age = safeParseInt(parser.nextText());
                        break;
                    case "phone":
                        phone = parser.nextText().trim();
                        break;
                    default:
                        break;
                }
            } else if (eventType == XmlPullParser.END_TAG && "Table".equals(parser.getName()) && id != null) {
                students.add(new Student(id, name, dept, age == null ? 0 : age, phone));
            }
            eventType = parser.next();
        }
        return students;
    }

    // 安全转换整数
    private static Integer safeParseInt(String value) {
        try {
            return Integer.parseInt(value.trim());
        } catch (Exception ignored) {
            return 0;
        }
    }

    // 读取返回内容
    private static String readAll(InputStream inputStream) throws IOException {
        StringBuilder builder = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line);
            }
        }
        return builder.toString();
    }
}
