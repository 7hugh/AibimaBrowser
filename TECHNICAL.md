# 爱比码浏览器 (AibimaBrowser) - 技术文档

> 面向开发者的技术实现文档，包含架构设计、接口说明和开发记录。

---

## 1. 项目架构

### 1.1 整体架构

```
┌─────────────────────────────────────────────────────────────┐
│                        用户层                                │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐      │
│  │ MainActivity │  │SettingsActivity│ │LinkListActivity│    │
│  │  (WebView)   │  │  (API配置)    │  │ (链接收藏) ✅ │      │
│  └──────┬───────┘  └──────────────┘  └──────────────┘      │
└─────────┼───────────────────────────────────────────────────┘
          │
          ▼
┌─────────────────────────────────────────────────────────────┐
│                      服务层                                  │
│  ┌─────────────────────────────────────────────────────┐   │
│  │  TranslateService (翻译服务)                         │   │
│  │  - 多AI服务商API调用                                 │   │
│  │  - 翻译结果缓存                                      │   │
│  └─────────────────────────────────────────────────────┘   │
│  ┌─────────────────────────────────────────────────────┐   │
│  │  TranslateBridge (JS桥接)                            │   │
│  │  - WebView ↔ Kotlin 通信                             │   │
│  │  - 页面翻译脚本注入                                   │   │
│  └─────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
          │
          ▼
┌─────────────────────────────────────────────────────────────┐
│                      数据层                                  │
│  ┌─────────────────┐  ┌─────────────────────────────────┐  │
│  │ SharedPreferences│  │  Room Database ✅               │  │
│  │  (API配置) ✅    │  │  - LinkEntity (链接历史) ✅      │  │
│  │                  │  │  - WordEntity (生词本) 待实现   │  │
│  └─────────────────┘  └─────────────────────────────────┘  │
│                                                              │
│  ┌─────────────────┐                                        │
│  │  云同步 (待实现) │                                        │
│  │  MongoDB Atlas  │                                        │
│  │  Authing认证    │                                        │
│  └─────────────────┘                                        │
└─────────────────────────────────────────────────────────────┘
```

### 1.2 技术栈

| 层级 | 技术 | 说明 |
|------|------|------|
| 语言 | Kotlin 1.9.0 | Android官方推荐语言 |
| 最低SDK | API 21 (Android 5.0) | 覆盖99%设备 |
| 目标SDK | API 34 (Android 14) | 最新稳定版 |
| 构建工具 | Gradle 8.1.0 | Android Gradle Plugin |
| 浏览引擎 | 系统 WebView | 无第三方内核依赖 |
| 数据存储 | Room 2.6.1 | 本地数据库 ✅ |
| API配置 | SharedPreferences | 轻量配置存储 |
| AI接口 | DeepSeek/千问/豆包/智谱 | 大模型翻译API |

---

## 2. 核心功能实现

### 2.1 接收分享链接

**文件**: `AndroidManifest.xml`, `MainActivity.kt`

**Intent Filter 配置**:
```xml
<!-- 接收分享 -->
<intent-filter>
    <action android:name="android.intent.action.SEND" />
    <category android:name="android.intent.category.DEFAULT" />
    <data android:mimeType="text/plain" />
</intent-filter>

<!-- 接收链接打开 -->
<intent-filter>
    <action android:name="android.intent.action.VIEW" />
    <category android:name="android.intent.category.DEFAULT" />
    <category android:name="android.intent.category.BROWSABLE" />
    <data android:scheme="http" />
    <data android:scheme="https" />
</intent-filter>
```

**处理逻辑** (`MainActivity.kt:205-248`):
```kotlin
private fun handleIntent(intent: Intent?) {
    when (intent?.action) {
        Intent.ACTION_SEND -> {
            if (intent.type == "text/plain") {
                val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT) ?: ""
                val url = extractUrl(sharedText)
                if (url != null) {
                    val sourceApp = intent.getStringExtra(Intent.EXTRA_PACKAGE_NAME) ?: ""
                    saveAndOpenLink(url, sharedText, sourceApp)
                }
            }
        }
        Intent.ACTION_VIEW -> {
            val url = intent.data?.toString() ?: intent.getStringExtra("url")
            if (url != null) {
                saveAndOpenLink(url, "", "")
            }
        }
    }
}
```

### 2.2 网页浏览

**文件**: `MainActivity.kt`

**WebView 配置** (`MainActivity.kt:56-92`):
```kotlin
webView.settings.apply {
    javaScriptEnabled = true       // 启用 JavaScript
    domStorageEnabled = true       // 启用 DOM 存储
    allowFileAccess = true         // 允许文件访问
    setSupportZoom(true)           // 支持缩放
    builtInZoomControls = true     // 内置缩放控件
    displayZoomControls = false    // 隐藏缩放按钮
}
```

**功能特性**:
- 下拉刷新 (SwipeRefreshLayout)
- 返回键导航历史
- 默认首页: `https://www.aibima.xyz`

### 2.3 页面翻译

**文件**: `MainActivity.kt`, `TranslateService.kt`

**实现架构**:
```
WebView 页面 (JS翻译脚本)
        ↕ JavaScript Interface
TranslateBridge (Kotlin桥接)
        ↓
TranslateService (API调用)
        ↓
AI服务商API
```

**翻译脚本注入** (`MainActivity.kt:101-203`):
- 页面加载完成后自动注入 JavaScript
- 创建浮动翻译按钮（右下角）
- 批量翻译文本节点（每批3个，间隔500ms）
- 支持原文恢复功能

**翻译提示词设计** (`TranslateService.kt:106-122`):
```
将中文翻译成中英文夹杂格式
例如："苹果公司" → "苹果公司(Apple Inc)"
只翻译重要词汇，保持原文语气和风格
```

### 2.4 多AI服务商支持

**文件**: `TranslateService.kt`

| 服务商 | 默认模型 | API 地址 |
|--------|----------|----------|
| DeepSeek | deepseek-chat | api.deepseek.com |
| 阿里云千问 | qwen-turbo | dashscope.aliyuncs.com |
| 字节豆包 | doubao-lite-32k | ark.cn-beijing.volces.com |
| 智谱AI | glm-4-flash | open.bigmodel.cn |
| 自定义 | 用户配置 | 用户配置 |

### 2.5 链接存储功能 ✅

**文件**: `data/LinkEntity.kt`, `data/LinkDao.kt`, `data/AppDatabase.kt`, `data/LinkRepository.kt`, `LinkListActivity.kt`, `LinkAdapter.kt`

**数据结构** (`LinkEntity.kt`):
```kotlin
@Entity(tableName = "links")
data class LinkEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val url: String,
    val title: String = "",
    val sourceApp: String = "",
    val sharedText: String = "",
    val addTime: Long = System.currentTimeMillis(),
    val visitCount: Int = 1,
    val lastVisitTime: Long = System.currentTimeMillis()
)
```

**功能特性**:
- 自动保存分享的链接
- 重复链接自动更新访问次数
- 链接列表展示（按时间倒序）
- 搜索功能（标题、URL、分享文本）
- 删除/清空功能
- 点击打开链接
- 长按复制链接

---

## 3. 项目配置

### 3.1 基本信息

| 配置项 | 值 |
|--------|-----|
| 应用包名 | com.aibima.browser |
| 应用名称 | 爱比码浏览器 |
| 版本号 | 1.1.0 (versionCode: 2) |
| 最低 Android 版本 | 5.0 (API 21) |
| 目标 Android 版本 | 14 (API 34) |
| 默认首页 | https://www.aibima.xyz |
| 设置存储 | SharedPreferences ("aibima_settings") |
| 数据库 | Room ("aibima_browser_db") |

### 3.2 权限声明

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
<uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" />
<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" />
```

---

## 4. 文件结构

```
AibimaBrowser/
├── app/
│   ├── src/main/
│   │   ├── java/com/aibima/browser/
│   │   │   ├── MainActivity.kt        # 主界面
│   │   │   ├── TranslateService.kt    # 翻译服务
│   │   │   ├── SettingsActivity.kt    # 设置界面
│   │   │   ├── LinkListActivity.kt    # 链接收藏列表 ✅
│   │   │   ├── LinkAdapter.kt         # 链接列表适配器 ✅
│   │   │   └── data/
│   │   │       ├── LinkEntity.kt      # 链接实体类 ✅
│   │   │       ├── LinkDao.kt         # 链接数据访问 ✅
│   │   │       ├── AppDatabase.kt     # 数据库类 ✅
│   │   │       └── LinkRepository.kt  # 数据仓库 ✅
│   │   ├── res/
│   │   │   ├── layout/
│   │   │   │   ├── activity_main.xml
│   │   │   │   ├── activity_settings.xml
│   │   │   │   ├── activity_link_list.xml  # ✅
│   │   │   │   └── item_link.xml           # ✅
│   │   │   ├── menu/
│   │   │   │   ├── main_menu.xml
│   │   │   │   └── link_list_menu.xml      # ✅
│   │   │   └── values/strings.xml
│   │   └── AndroidManifest.xml
│   └── build.gradle
├── build.gradle
├── settings.gradle
├── TECHNICAL.md                       # 本文档
└── README.md                          # 用户文档
```

---

## 5. 开发记录

### v1.2.0 (当前版本) - 单词管理功能

**新增功能**:

| 功能 | 状态 | 说明 |
|------|------|------|
| WordEntity | ✅ 完成 | 单词实体类，包含单词、中文、类型、见面次数等字段 |
| WordDao | ✅ 完成 | 单词数据访问对象，支持增删查改、分类查询 |
| WordRepository | ✅ 完成 | 单词数据仓库，封装数据操作 |
| WordManagerActivity | ✅ 完成 | 单词管理界面，支持分类查看和搜索 |
| WordAdapter | ✅ 完成 | 单词列表适配器 |
| 单词详情弹窗 | ✅ 完成 | 点击翻译后的单词显示详情 |
| 发音功能 | ✅ 完成 | TextToSpeech 单词发音 |
| 单词分类 | ✅ 完成 | 重点单词、排除单词、普通单词 |
| 单词颜色变化 | ✅ 完成 | 重点单词红色、排除单词绿色、普通单词蓝色 |
| 中英文切换 | ✅ 完成 | 排除单词点击可切换中英文显示 |
| 删除功能 | ✅ 完成 | 单词管理页面支持删除和清空功能 |
| 刷新翻译 | ✅ 完成 | 标记/排除单词后自动刷新翻译显示 |

**Bug修复**:

| 问题 | 原因 | 解决方案 |
|------|------|----------|
| 点击翻译单词退出APP | WordManagerActivity未在AndroidManifest.xml注册 | 添加Activity注册 |
| 单词管理页面退出APP | 同上 | 同上 |
| 数据库版本冲突 | Room数据库版本升级但无迁移策略 | 添加fallbackToDestructiveMigration() |

**技术要点**:
- 使用 TextToSpeech 实现单词发音
- 使用 JavaScriptInterface 实现WebView与原生通信
- 使用 TabLayout 实现分类标签页
- 使用 SearchView 实现搜索功能
- 数据库版本升级使用破坏性迁移（会清除旧数据）
- 单词颜色：重点(#ff0000)、排除(#4CAF50)、普通(#4a90e2)
- 排除单词点击切换中英文显示，不弹出操作框

### v1.3.0 (当前版本) - 单词复习功能 + 翻译优化

**新增功能**:

| 功能 | 状态 | 说明 |
|------|------|------|
| ReviewActivity | ✅ 完成 | 单词复习界面 |
| AI生成复习文章 | ✅ 完成 | 调用API生成包含重点单词的故事 |
| 分组复习 | ✅ 完成 | 每组10个单词，按见面时间排序 |
| 进度追踪 | ✅ 完成 | 更新见面时间和次数 |
| 单词标签显示 | ✅ 完成 | 颜色区分：红色(>7天)、橙色(>3天)、绿色(近期) |
| 跳过功能 | ✅ 完成 | 可跳过本次复习的单词 |
| 移出重点 | ✅ 完成 | 复习中可移出重点单词 |
| 重新复习 | ✅ 完成 | 当前组可重新生成文章复习 |
| 翻译懒加载 | ✅ 完成 | 优先翻译可视区域内容 |
| 后台翻译 | ✅ 完成 | 后台自动翻译剩余内容 |
| 翻译重试机制 | ✅ 完成 | 失败自动重试3次 |
| 英文压缩显示 | ✅ 完成 | 字体缩小85%，使用窄体字体 |

**Bug修复**:

| 问题 | 原因 | 解决方案 |
|------|------|----------|
| 复习文章无法生成 | TranslateService.translate()会自动构建翻译提示词，与复习提示词冲突 | 新增chat()方法直接发送原始提示词 |
| 翻译只翻译一半 | 无重试机制，无后台翻译 | 新增重试机制和后台翻译 |

**技术要点**:
- 使用 ChipGroup 显示单词标签
- 使用 SpannableStringBuilder 实现可点击单词
- 使用 TranslateService.chat() 调用AI生成文章
- 复习完成后更新单词见面次数
- 支持TTS发音功能
- 翻译并发控制：3个并发请求
- 后台翻译：每3秒翻译一批
- 英文显示压缩：font-size: 85%, font-family: Arial Narrow

### v1.1.0 - 链接存储功能

**新增功能**:

| 功能 | 状态 | 说明 |
|------|------|------|
| Room 数据库 | ✅ 完成 | 引入 Room 2.6.1 |
| LinkEntity | ✅ 完成 | 链接实体类，包含URL、标题、来源等字段 |
| LinkDao | ✅ 完成 | 数据访问对象，支持增删查改、搜索 |
| AppDatabase | ✅ 完成 | Room 数据库单例 |
| LinkRepository | ✅ 完成 | 数据仓库，封装数据操作 |
| LinkListActivity | ✅ 完成 | 链接收藏列表界面 |
| LinkAdapter | ✅ 完成 | RecyclerView 适配器 |
| 自动保存链接 | ✅ 完成 | 分享/打开链接时自动保存 |
| 链接搜索 | ✅ 完成 | 按标题、URL、分享文本搜索 |
| 链接删除 | ✅ 完成 | 单条删除、清空全部 |

**技术要点**:
- 使用 Flow 实现响应式数据更新
- 使用 Coroutines 进行异步数据库操作
- 使用 DiffUtil 优化列表刷新
- 使用 MaterialAlertDialogBuilder 构建对话框
- 使用 Snackbar 支持撤销删除

### v1.0.0 - 基础功能实现

**已完成功能**:

| 功能 | 状态 | 说明 |
|------|------|------|
| WebView 浏览 | ✅ 完成 | 基本浏览功能正常 |
| 接收分享链接 | ✅ 完成 | 支持 ACTION_SEND 和 ACTION_VIEW |
| 接收链接打开 | ✅ 完成 | 可作为浏览器打开 http/https 链接 |
| 翻译功能 | ✅ 完成 | 多服务商支持，页面内翻译 |
| 设置界面 | ✅ 完成 | API配置、服务商选择、连接测试 |
| 下拉刷新 | ✅ 完成 | SwipeRefreshLayout |
| 返回导航 | ✅ 完成 | 返回键浏览历史 |

**待实现功能**:

| 功能 | 状态 | 优先级 |
|------|------|--------|
| 生词本保存 | ❌ 待开发 | 高 |
| 单词分类管理 | ❌ 待开发 | 中 |
| 云同步 | ❌ 待开发 | 中 |
| 复习功能 | ❌ 待开发 | 低 |
| CSV导出/导入 | ❌ 待开发 | 低 |

---

## 6. 与浏览器插件对比

本项目是 [Mongo-smart-translator](../Mongo-smart-translator) 浏览器插件的移动端实现版本。

### 功能对比

| 功能 | 浏览器插件 | APP |
|------|-----------|-----|
| 网页浏览翻译 | ✅ | ✅ |
| 多AI服务商支持 | ✅ | ✅ |
| 接收分享链接 | ❌ | ✅ |
| 链接存储/历史记录 | ❌ | ✅ |
| 生词本保存 | ✅ | ❌ 待开发 |
| 单词分类管理 | ✅ | ❌ 待开发 |
| 云同步 | ✅ | ❌ 待开发 |
| 复习功能 | ✅ | ❌ 待开发 |
| CSV导出/导入 | ✅ | ❌ 待开发 |

### 后端复用

APP 可复用浏览器插件的后端架构：
- **认证**: Authing OAuth (`App ID: 69940eb47a4169638d95d29f`)
- **同步API**: `https://www.aibima.xyz/api/sync`
- **数据库**: MongoDB Atlas

---

## 7. 开发计划

### 第一阶段：核心功能补全

1. ~~**引入 Room 数据库**~~ ✅ 已完成
   - ✅ 创建 LinkEntity (链接记录)
   - ❌ 创建 WordEntity (生词记录)

2. ~~**实现链接存储功能**~~ ✅ 已完成
   - ✅ 链接列表界面
   - ✅ 增删查改操作
   - ✅ 搜索功能

3. **实现生词本功能**
   - saveWord 接口实现
   - 单词管理界面
   - 排除/重点列表

### 第二阶段：与浏览器插件对齐

4. **云同步功能**
   - Authing 登录集成
   - 数据同步逻辑

5. **复习功能**
   - AI 生成复习文章

### 第三阶段：体验优化

6. **UI/UX 改进**
   - 页面加载进度条
   - 深色模式
   - 手势操作

---

## 8. 编译问题修复记录

### v1.1.1 - 编译环境修复 (2026-02-24)

**问题背景**: 在 JDK 17 + Gradle 8.2 环境下编译 APK 失败

#### 8.1 问题诊断

| 问题 | 错误信息 | 根本原因 |
|------|----------|----------|
| Gradle Wrapper 缺失 | `找不到或无法加载主类 org.gradle.wrapper.GradleWrapperMain` | `gradle-wrapper.jar` 文件不存在 |
| JDK 17 KAPT 兼容性 | `cannot access class com.sun.tools.javac.main.JavaCompiler` | JDK 9+ 模块系统限制内部 API 访问 |
| 代码兼容性 | `Unresolved reference: bindingAdapterPosition` | RecyclerView API 变更 |

#### 8.2 修复措施

**1. 下载 Gradle Wrapper**
```bash
# 下载 gradle-wrapper.jar 到 gradle/wrapper/ 目录
Invoke-WebRequest -Uri "https://raw.githubusercontent.com/gradle/gradle/v8.2.0/gradle/wrapper/gradle-wrapper.jar" -OutFile "gradle/wrapper/gradle-wrapper.jar"
```

**2. 升级 Kotlin 版本** (`build.gradle`)
```gradle
plugins {
    id 'com.android.application' version '8.1.0' apply false
    id 'org.jetbrains.kotlin.android' version '1.9.22' apply false  // 从 1.9.0 升级
}
```

**3. 配置 Gradle JVM 参数** (`gradle.properties`)
```properties
org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8 \
    --add-opens=jdk.compiler/com.sun.tools.javac.main=ALL-UNNAMED \
    --add-opens=jdk.compiler/com.sun.tools.javac.util=ALL-UNNAMED \
    --add-opens=jdk.compiler/com.sun.tools.javac.tree=ALL-UNNAMED \
    --add-opens=jdk.compiler/com.sun.tools.javac.api=ALL-UNNAMED \
    --add-opens=jdk.compiler/com.sun.tools.javac.code=ALL-UNNAMED \
    --add-opens=jdk.compiler/com.sun.tools.javac.comp=ALL-UNNAMED \
    --add-opens=jdk.compiler/com.sun.tools.javac.file=ALL-UNNAMED \
    --add-opens=jdk.compiler/com.sun.tools.javac.processing=ALL-UNNAMED
```

**4. 修复 LinkAdapter 代码** (`LinkAdapter.kt`)
- 问题：`bindingAdapterPosition` 属性在较新版本的 RecyclerView 中不可用
- 解决：改用 `position` 参数传递给 `bind()` 方法，在 ViewHolder 中维护 `currentPosition` 字段

```kotlin
// 修改前
inner class LinkViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    init {
        itemView.setOnClickListener {
            val position = bindingAdapterPosition  // ❌ 不可用
            if (position != RecyclerView.NO_POSITION) {
                onItemClick(getItem(position))
            }
        }
    }
    fun bind(link: LinkEntity) { ... }
}

// 修改后
inner class LinkViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    private var currentPosition: Int = -1  // ✅ 维护当前位置
    
    init {
        itemView.setOnClickListener {
            if (currentPosition != -1) {  // ✅ 使用维护的位置
                onItemClick(getItem(currentPosition))
            }
        }
    }
    fun bind(link: LinkEntity, position: Int) {
        currentPosition = position  // ✅ 更新位置
        ...
    }
}
```

#### 8.3 编译结果

| 项目 | 值 |
|------|-----|
| 编译状态 | ✅ 成功 |
| APK 路径 | `app/build/outputs/apk/debug/app-debug.apk` |
| 文件大小 | 5.92 MB (5,924,252 字节) |
| 生成时间 | 2026-02-24 16:53:47 |
| 编译命令 | `./gradlew assembleDebug --no-daemon` |

#### 8.4 环境配置

**推荐开发环境**:
- JDK: 17 (需要配置 `--add-opens` 参数)
- Gradle: 8.2
- Kotlin: 1.9.22
- Android Gradle Plugin: 8.1.0
- Room: 2.6.1

**编译注意事项**:
1. 首次编译需要下载依赖，可能需要等待几分钟
2. 使用 `--no-daemon` 参数避免守护进程权限问题
3. 确保 `gradle-wrapper.jar` 文件存在
4. 如遇 KAPT 错误，检查 `gradle.properties` 中的 JVM 参数

### v1.1.2 - 运行时问题修复 (2026-02-24)

#### 8.5 问题1：菜单按钮不显示

**问题描述**: 应用运行时右上角菜单按钮（三个点）不显示，无法访问"链接收藏"和"设置"功能

**问题原因**: 主题使用了 `Theme.Material3.DayNight.NoActionBar`，没有 ActionBar

**修复措施**: 修改主题文件 `app/src/main/res/values/themes.xml`
```xml
<!-- 修改前 -->
<style name="Theme.AibimaBrowser" parent="Theme.Material3.DayNight.NoActionBar">

<!-- 修改后 -->
<style name="Theme.AibimaBrowser" parent="Theme.Material3.DayNight">
```

#### 8.6 问题2：API 测试连接失败

**问题描述**: 在设置界面测试 API 连接时失败，但相同 API Key 在 Chrome 插件中可用

**问题原因**: `SettingsActivity.kt` 中 `testApiConnection()` 方法的请求格式错误：
- `messages` 字段应该是 JSONArray，但错误地写成了 JSONObject

**修复措施**: 重写请求体构建逻辑

**修复前（错误）**:
```kotlin
"deepseek", "doubao", "zhipu", "custom" -> {
    JSONObject().apply {
        put("model", model)
        put("messages", JSONObject().apply {  // ❌ 应该是 JSONArray
            put("role", "user")
            put("content", "Hello")
        })
        put("max_tokens", 5)
    }.toString()
}
```

**修复后（正确）**:
```kotlin
else -> {
    // OpenAI 兼容格式 (DeepSeek, 豆包, 智谱, 自定义)
    org.json.JSONObject().apply {
        put("model", model)
        put("messages", org.json.JSONArray().apply {  // ✅ 正确使用 JSONArray
            put(org.json.JSONObject().apply {
                put("role", "system")
                put("content", "你是一个翻译助手")
            })
            put(org.json.JSONObject().apply {
                put("role", "user")
                put("content", "Hello")
            })
        })
        put("max_tokens", 10)
    }.toString()
}
```

**其他改进**:
- 增加超时时间：10秒 → 15秒
- 添加 system 角色消息
- 添加调试日志输出

#### 8.7 问题3：翻译按钮位置优化

**问题描述**: 翻译按钮以浮动按钮形式显示在网页右下角，可能遮挡内容

**优化方案**: 将翻译按钮移到 ActionBar 标题栏中

**修改内容**:

**1. 修改菜单文件** (`app/src/main/res/menu/main_menu.xml`)
```xml
<!-- 添加翻译按钮到 ActionBar -->
<item
    android:id="@+id/menu_translate"
    android:title="翻译"
    android:orderInCategory="0"
    app:showAsAction="always" />
```

**2. 修改 MainActivity** (`app/src/main/java/com/aibima/browser/MainActivity.kt`)

添加菜单点击处理：
```kotlin
override fun onOptionsItemSelected(item: MenuItem): Boolean {
    return when (item.itemId) {
        R.id.menu_translate -> {
            triggerTranslate()
            true
        }
        // ... 其他菜单项
    }
}

private fun triggerTranslate() {
    webView.evaluateJavascript("window.aibimaTranslator?.translatePage();", null)
}
```

修改注入脚本，移除浮动按钮：
```javascript
// 移除以下代码（不再创建浮动按钮）
var btn = document.createElement('div');
btn.id = 'aibima-translate-btn';
// ... 按钮样式和事件

document.body.appendChild(btn);

// 同时移除 updateButtonState 方法
```

**优化效果**:
- 翻译按钮显示在 ActionBar 右上角
- 不再遮挡网页内容
- 界面更加简洁

#### 8.8 问题4：API 测试连接失败

**问题描述**: 在 APP 中测试 API 连接失败，但同样的 API Key 在 Chrome 插件中正常工作

**问题原因分析**:
1. 切换服务商时 API 地址没有正确自动更新
2. URL 格式不完整，缺少 `/v1/chat/completions` 后缀
3. 设置加载时监听器触发顺序问题，导致设置值被覆盖

**修复措施**:

**1. URL 自动补全** (`SettingsActivity.kt`, `TranslateService.kt`)
```kotlin
// 如果 URL 不完整，自动添加后缀
var finalUrl = apiUrl
if (!apiUrl.contains("dashscope") && 
    !apiUrl.endsWith("/v1/chat/completions") && 
    !apiUrl.endsWith("/chat/completions")) {
    finalUrl = if (apiUrl.endsWith("/")) {
        apiUrl + "v1/chat/completions"
    } else {
        apiUrl + "/v1/chat/completions"
    }
}
```

**2. 增强错误信息**
```kotlin
// 返回详细的错误信息
private fun testApiConnection(...): Pair<Boolean, String> {
    // ...
    if (responseCode == 200) {
        Pair(true, "连接成功")
    } else {
        Pair(false, "HTTP $responseCode: $responseBody")
    }
}
```

**3. 加载逻辑**
```修复设置kotlin
// 添加标志位防止监听器干扰
private var isLoadingSettings = false

// 在监听器中检查
override fun onItemSelected(...) {
    if (isLoadingSettings) return
    // ...自动填充逻辑
}

// 加载设置时
private fun loadSettings() {
    isLoadingSettings = true
    // ...加载逻辑
    isLoadingSettings = false
}
```

**4. API 服务商配置** (与 Chrome 插件一致)
| 服务商 | 默认 URL | 模型 |
|--------|----------|------|
| DeepSeek | https://api.deepseek.com/v1/chat/completions | deepseek-chat, deepseek-reasoner |
| 阿里云千问 | https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions | qwen-turbo, qwen-plus, qwen-max |
| 字节豆包 | https://ark.cn-beijing.volces.com/api/v3/chat/completions | doubao-lite-32k, doubao-pro-32k |
| 智谱AI | https://open.bigmodel.cn/api/paas/v4/chat/completions | glm-4-flash, glm-4 |

#### 8.9 问题5：设置页面布局和翻译功能优化

**问题描述**:
1. 设置页面内容太多，底部按钮无法显示
2. WebView 页面滚动问题，无法滚动到顶部
3. 翻译功能无法正常工作

**修复措施**:

**1. 设置页面布局优化** (`activity_settings.xml`)
```xml
<!-- 添加 ScrollView 支持滚动 -->
<ScrollView xmlns:android="..."
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:fillViewport="true">

    <LinearLayout ...>
        <!-- 原有内容 -->
    </LinearLayout>
</ScrollView>
```

**2. 添加翻译提示词配置**
- 新增"中译英提示词"输入框
- 新增"英译中提示词"输入框
- 与 Chrome 插件保持一致的默认提示词

**3. 添加测试按钮**
- "测试API连接"按钮：测试 API 是否可连接
- "测试翻译功能"按钮：测试翻译功能是否正常

**4. WebView 滚动修复** (`MainActivity.kt`)
```kotlin
// 修复 SwipeRefreshLayout 与 WebView 滚动冲突
webView.setOnScrollChangeListener { _, _, scrollY, _, _ ->
    swipeRefresh.isEnabled = scrollY == 0
}

// 添加更多 WebView 设置
settings.apply {
    loadWithOverviewMode = true
    useWideViewPort = true
    setSupportMultipleWindows(true)
}
```

**5. 翻译功能调试增强**
- 添加详细的日志输出
- 修复 JavaScript 回调函数调用方式
- 使用 `window['callback_name']` 格式调用回调

#### 8.10 问题6：翻译功能无法正常工作

**问题描述**:
1. 点击翻译按钮后，第一次显示"翻译器未初始化"
2. 微信等动态加载页面无法翻译
3. 翻译完成后提示重复出现

**Bug 原因分析**:
1. **翻译器初始化时机问题**：页面加载时注入的翻译脚本在某些页面（如动态加载内容）可能未正确执行
2. **文本收集逻辑不完善**：
   - 最小文本长度限制过高（10字符），导致短文本被忽略
   - 未过滤 script/style 等标签，可能收集到无效内容
3. **回调函数调用方式**：使用 `$callback()` 格式在某些 WebView 版本中无法正确执行

**解决方案**:

**1. 翻译器自动重新注入** (`MainActivity.kt`)
```kotlin
private fun triggerTranslate() {
    webView.evaluateJavascript("typeof window.aibimaTranslator") { result ->
        if (result == "undefined" || result == "null") {
            // 翻译器未初始化，重新注入
            injectTranslateScript()
            webView.postDelayed({
                webView.evaluateJavascript("window.aibimaTranslator?.translatePage();", null)
            }, 500)
        } else {
            // 翻译器已存在，直接调用
            webView.evaluateJavascript("window.aibimaTranslator.translatePage();", null)
        }
    }
}
```

**2. 改进文本收集逻辑** (JavaScript)
```javascript
collectTextNodes: function() {
    var walker = document.createTreeWalker(
        document.body,
        NodeFilter.SHOW_TEXT,
        {
            acceptNode: function(node) {
                var parent = node.parentElement;
                if (!parent) return NodeFilter.FILTER_REJECT;
                
                // 过滤 script/style/code 等标签
                var tagName = parent.tagName.toLowerCase();
                if (['script', 'style', 'noscript', 'iframe', 'code', 'pre'].indexOf(tagName) >= 0) {
                    return NodeFilter.FILTER_REJECT;
                }
                
                var text = node.textContent.trim();
                // 降低最小长度限制到 2 字符
                if (text.length < 2) return NodeFilter.FILTER_REJECT;
                
                // 检查是否包含中文
                if (!/[\u4e00-\u9fa5]/.test(text)) {
                    return NodeFilter.FILTER_REJECT;
                }
                
                return NodeFilter.FILTER_ACCEPT;
            }
        }
    );
    // ...
}
```

**3. 修复回调函数调用** (`TranslateBridge`)
```kotlin
// 错误方式
webView.evaluateJavascript("$callback('$resultsJson')", null)

// 正确方式
val jsCode = "window['$callback']('$resultsJson')"
webView.evaluateJavascript(jsCode, null)
```

**4. 添加 JavaScript Toast 接口**
```kotlin
@JavascriptInterface
fun showToast(message: String) {
    CoroutineScope(Dispatchers.Main).launch {
        Toast.makeText(this@MainActivity, message, Toast.LENGTH_SHORT).show()
    }
}
```

**5. 优化批量翻译参数**
- 批量大小：3 → 5（提高翻译效率）
- 间隔时间：500ms → 300ms（加快翻译速度）

**文件修改列表**:
| 文件 | 修改内容 |
|------|----------|
| `activity_settings.xml` | 添加 ScrollView、提示词输入框、测试按钮 |
| `SettingsActivity.kt` | 添加提示词保存/加载、测试翻译功能 |
| `TranslateService.kt` | 添加自定义提示词支持、URL 自动补全 |
| `MainActivity.kt` | 修复 WebView 滚动、翻译器自动注入、回调函数修复 |

---

**文档版本**: v1.1.6  
**最后更新**: 2026-02-25  
**维护者**: Aibima Team
