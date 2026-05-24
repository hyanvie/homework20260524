package com.example.hyhstudentmanager;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.List;

// 学生列表适配器
public class HYHStudentAdapter extends BaseAdapter {
    // 布局加载器
    private final LayoutInflater inflater;
    // 学生数据源
    private final List<Student> students;

    // 构造方法
    public HYHStudentAdapter(Context context, List<Student> students) {
        this.inflater = LayoutInflater.from(context);
        this.students = students;
    }

    // 返回列表条目数量
    @Override
    public int getCount() {
        return students.size();
    }

    // 返回当前位置的学生对象
    @Override
    public Object getItem(int position) {
        return students.get(position);
    }

    // 返回当前位置学生的学号
    @Override
    public long getItemId(int position) {
        return students.get(position).getId();
    }

    // 生成每一行列表视图
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_student, parent, false);
            holder = new ViewHolder();
            holder.idTextView = convertView.findViewById(R.id.idTextView);
            holder.nameTextView = convertView.findViewById(R.id.nameTextView);
            holder.deptTextView = convertView.findViewById(R.id.deptTextView);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Student student = students.get(position);
        holder.idTextView.setText("学号：" + student.getId());
        holder.nameTextView.setText("姓名：" + student.getName());
        holder.deptTextView.setText("学院：" + student.getDept());
        return convertView;
    }

    // 缓存列表项控件
    private static class ViewHolder {
        TextView idTextView;
        TextView nameTextView;
        TextView deptTextView;
    }
}
