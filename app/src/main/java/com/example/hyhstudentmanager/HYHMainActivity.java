package com.example.hyhstudentmanager;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

// 主界面
public class HYHMainActivity extends Activity {
    // 初始化界面
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hyh_main);

        Button addButton = findViewById(R.id.addButton);
        Button queryButton = findViewById(R.id.queryButton);

        addButton.setOnClickListener(v -> startActivity(new Intent(this, HYHAddStudentActivity.class)));
        queryButton.setOnClickListener(v -> startActivity(new Intent(this, HYHQueryStudentActivity.class)));
    }
}
