# 吃啥APP / WhatToEat

课程项目5：Android 应用开发练习。

本项目使用 Java 开发，包含两个 Activity：

- MainActivity：显示餐饮类别列表，可新增、删除类别，并跳转到菜品界面。
- MenuActivity：显示指定类别下的菜品列表，可新增、删除菜品，并随机推荐一个菜品。

项目使用的 Android 技术包括：

- 多 Activity 与 Intent 跳转
- SharedPreferences 数据持久化
- EditText、TextView、Button、ListView 等基本控件
- LinearLayout 布局
- Random 随机推荐
- Toast 交互提示
- 输入校验和空列表判断

## GitHub Actions 在线打包

上传到 GitHub 后，进入 Actions 页面，运行 `Build Android Debug APK` 工作流。
构建成功后，在 workflow 详情页的 Artifacts 中下载 `app-debug-apk`，解压后得到 `app-debug.apk`。
