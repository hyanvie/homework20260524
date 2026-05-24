package com.example.hyhstudentmanager;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// 查询学生信息界面
public class HYHQueryStudentActivity extends Activity {
    // 单线程池
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    // 学生数据列表
    private final List<Student> students = new ArrayList<>();
    // 列表适配器
    private HYHStudentAdapter adapter;
    // 加载进度条
    private ProgressBar progressBar;
    // 空数据提示
    private TextView emptyTextView;

    // 初始化界面
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hyh_query_student);

        ListView listView = findViewById(R.id.studentListView);
        Button refreshButton = findViewById(R.id.refreshButton);
        progressBar = findViewById(R.id.progressBar);
        emptyTextView = findViewById(R.id.emptyTextView);

        adapter = new HYHStudentAdapter(this, students);
        listView.setAdapter(adapter);
        listView.setOnItemClickListener((parent, view, position, id) -> {
            // 点击列表项进入修改页面
            Intent intent = new Intent(this, HYHEditStudentActivity.class);
            intent.putExtra("student", students.get(position));
            startActivity(intent);
        });

        refreshButton.setOnClickListener(v -> loadStudents());
    }

    // 页面返回时刷新数据
    @Override
    protected void onResume() {
        super.onResume();
        loadStudents();
    }

    // 加载学生列表
    private void loadStudents() {
        progressBar.setVisibility(View.VISIBLE);
        emptyTextView.setVisibility(View.GONE);

        executorService.execute(() -> {
            try {
                // 子线程执行查询请求
                List<Student> result = HYHStudentWebService.queryStudents();
                // 按学号倒序排列 便于优先看到最新插入的数据
                Collections.sort(result, Comparator.comparingInt(Student::getId).reversed());
                runOnUiThread(() -> {
                    // 回到主线程刷新列表
                    progressBar.setVisibility(View.GONE);
                    students.clear();
                    students.addAll(result);
                    adapter.notifyDataSetChanged();
                    emptyTextView.setVisibility(result.isEmpty() ? View.VISIBLE : View.GONE);
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    // 查询失败时提示错误
                    progressBar.setVisibility(View.GONE);
                    emptyTextView.setVisibility(students.isEmpty() ? View.VISIBLE : View.GONE);
                    Toast.makeText(this, "查询失败：" + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    // 释放线程池
    @Override
    protected void onDestroy() {
        super.onDestroy();
        executorService.shutdownNow();
    }
}
