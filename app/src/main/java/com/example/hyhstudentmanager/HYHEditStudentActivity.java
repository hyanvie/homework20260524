package com.example.hyhstudentmanager;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// 修改和删除学生信息界面
public class HYHEditStudentActivity extends Activity {
    // 选择图片请求码
    private static final int REQUEST_PICK_PHOTO = 1002;

    // 单线程池
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    // 当前选择的图片
    private Uri selectedPhotoUri;
    // 图片预览控件
    private ImageView photoImageView;

    // 初始化界面
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hyh_edit_student);

        // 获取上一页传递的学生对象
        Student student = (Student) getIntent().getSerializableExtra("student");
        if (student == null) {
            Toast.makeText(this, "未获取到学生信息", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        TextView idTextView = findViewById(R.id.idTextView);
        EditText nameEditText = findViewById(R.id.nameEditText);
        EditText deptEditText = findViewById(R.id.deptEditText);
        EditText ageEditText = findViewById(R.id.ageEditText);
        EditText phoneEditText = findViewById(R.id.phoneEditText);
        photoImageView = findViewById(R.id.photoImageView);
        Button choosePhotoButton = findViewById(R.id.choosePhotoButton);
        Button updateButton = findViewById(R.id.updateButton);
        Button deleteButton = findViewById(R.id.deleteButton);

        // 回显原有数据
        idTextView.setText("学号：" + student.getId());
        nameEditText.setText(student.getName());
        deptEditText.setText(student.getDept());
        ageEditText.setText(String.valueOf(student.getAge()));
        phoneEditText.setText(student.getPhone());
        choosePhotoButton.setOnClickListener(v -> openPhotoPicker());

        updateButton.setOnClickListener(v -> {
            // 读取修改后的内容
            String name = nameEditText.getText().toString().trim();
            String dept = deptEditText.getText().toString().trim();
            String ageText = ageEditText.getText().toString().trim();
            String phone = phoneEditText.getText().toString().trim();

            // 校验表单
            Integer age = validateForm(name, dept, ageText, phone);
            if (age == null) {
                return;
            }

            // 提交期间禁用按钮
            updateButton.setEnabled(false);
            deleteButton.setEnabled(false);
            executorService.execute(() -> {
                try {
                    // 子线程执行修改请求
                    boolean success = HYHStudentWebService.updateStudent(student.getId(), name, dept, age, phone);
                    runOnUiThread(() -> {
                        // 回到主线程更新界面
                        updateButton.setEnabled(true);
                        deleteButton.setEnabled(true);
                        if (success) {
                            Toast.makeText(this, "修改成功", Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            Toast.makeText(this, "修改失败", Toast.LENGTH_SHORT).show();
                        }
                    });
                } catch (Exception e) {
                    runOnUiThread(() -> {
                        // 修改失败时恢复按钮状态
                        updateButton.setEnabled(true);
                        deleteButton.setEnabled(true);
                        Toast.makeText(this, "修改失败：" + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
                }
            });
        });

        deleteButton.setOnClickListener(v -> {
            // 删除期间禁用按钮
            updateButton.setEnabled(false);
            deleteButton.setEnabled(false);
            executorService.execute(() -> {
                try {
                    // 子线程执行删除请求
                    boolean success = HYHStudentWebService.deleteStudent(student.getId());
                    runOnUiThread(() -> {
                        // 回到主线程更新界面
                        updateButton.setEnabled(true);
                        deleteButton.setEnabled(true);
                        if (success) {
                            Toast.makeText(this, "删除成功", Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            Toast.makeText(this, "删除失败", Toast.LENGTH_SHORT).show();
                        }
                    });
                } catch (Exception e) {
                    runOnUiThread(() -> {
                        // 删除失败时恢复按钮状态
                        updateButton.setEnabled(true);
                        deleteButton.setEnabled(true);
                        Toast.makeText(this, "删除失败：" + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
                }
            });
        });
    }

    // 打开系统图片选择器
    private void openPhotoPicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        startActivityForResult(intent, REQUEST_PICK_PHOTO);
    }

    // 处理图片选择结果
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQUEST_PICK_PHOTO || resultCode != RESULT_OK || data == null) {
            return;
        }

        Uri uri = data.getData();
        if (uri == null) {
            return;
        }

        try {
            getContentResolver().takePersistableUriPermission(
                    uri,
                    data.getFlags() & (Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
            );
        } catch (SecurityException ignored) {
        }

        selectedPhotoUri = uri;
        photoImageView.setImageURI(selectedPhotoUri);
    }

    // 校验表单并转换年龄
    private Integer validateForm(String name, String dept, String ageText, String phone) {
        if (name.isEmpty() || dept.isEmpty() || ageText.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "请完整填写全部字段", Toast.LENGTH_SHORT).show();
            return null;
        }

        try {
            return Integer.parseInt(ageText);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "年龄必须是整数", Toast.LENGTH_SHORT).show();
            return null;
        }
    }

    // 释放线程池
    @Override
    protected void onDestroy() {
        super.onDestroy();
        executorService.shutdownNow();
    }
}
