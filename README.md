# HYHStudentManager

安卓第 11 章作业，姓名缩写为 `HYH`。

## 已完成内容

- 主界面包含 `Add data` 和 `Query & Revise data` 两个按钮。
- 插入界面可新增学生记录。
- 查询界面通过 `ListView` 展示学生表前三个字段：学号、姓名、学院。
- 点击列表项进入修改界面，可修改除学号外的字段，也可删除记录。
- 插入界面和修改界面已补充图片选择与预览区域。
- 已对接 PPT 给定服务器：`http://2452x7g449.wicp.vip:9998/Service1.asmx`

## 字段说明

PPT 第 2 页提到“照片”字段，但第 4 页统一接口以及服务器真实返回字段只有：

- `id`
- `name`
- `dept`
- `age`
- `phone`

因此本项目按服务端实际可调用接口完成五字段增删查改，保证可以真实运行。

`Get_photo` 接口在 2026年5月24日 实测只返回服务器图片目录

`E:\AndroidService\AndroidService\images`

并不返回某个学生对应的图片字段 所以项目中把图片部分做成了本地选择与预览 保留了作业界面要求 同时不影响现有接口正常运行。

## 构建

当前目录执行：

```bash
./gradlew assembleDebug
```

生成的调试包位置：

`app/build/outputs/apk/debug/app-debug.apk`
