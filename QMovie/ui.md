# QMovie UI 设计规范

## 设计理念

- **风格**：扁平化（Flat Design），无阴影、无渐变、无圆角卡片堆叠
- **主色**：靛青色（Indigo / Cyan）系
- **原则**：信息密度优先，一屏尽可能多展示内容，减少装饰性元素
- **控件**：全部使用 Android 原生控件，不引入第三方 UI 库

---

## 一、色彩体系

### 主色板

| 名称 | 色值 | 用途 |
|------|------|------|
| **Primary** | `#00695C` (Teal 800) | 顶部 Toolbar、BottomNav 选中态、关键按钮 |
| **Primary Dark** | `#004D40` (Teal 900) | 状态栏颜色 |
| **Primary Light** | `#B2DFDB` (Teal 100) | 搜索框背景、轻量卡片背景、Tag 背景 |
| **Accent** | `#00BFA5` (Teal A700) | 收藏按钮高亮、加载指示器、SwipeRefresh 颜色 |

### 中性色

| 名称 | 色值 | 用途 |
|------|------|------|
| **Background** | `#FAFAFA` | 页面背景（极浅灰，非纯白） |
| **Surface** | `#FFFFFF` | Item 背景、详情页内容区 |
| **Text Primary** | `#212121` | 标题、主要文字 |
| **Text Secondary** | `#757575` | 副标题、评分、日期等辅助文字 |
| **Divider** | `#E0E0E0` | 分割线 |
| **Error** | `#D32F2F` | 错误提示文字、网络错误图标 |

### 状态色

| 名称 | 色值 | 用途 |
|------|------|------|
| **Favorited** | `#00BFA5` | 已收藏状态（实心图标） |
| **Unfavorited** | `#BDBDBD` | 未收藏状态（空心图标） |
| **Rating High** | `#00695C` | 评分 >= 7.0 |
| **Rating Medium** | `#757575` | 评分 4.0 ~ 6.9 |
| **Rating Low** | `#D32F2F` | 评分 < 4.0 |

### colors.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="colorPrimary">#00695C</color>
    <color name="colorPrimaryDark">#004D40</color>
    <color name="colorPrimaryLight">#B2DFDB</color>
    <color name="colorAccent">#00BFA5</color>

    <color name="background">#FAFAFA</color>
    <color name="surface">#FFFFFF</color>
    <color name="textPrimary">#212121</color>
    <color name="textSecondary">#757575</color>
    <color name="divider">#E0E0E0</color>
    <color name="error">#D32F2F</color>

    <color name="favorited">#00BFA5</color>
    <color name="unfavorited">#BDBDBD</color>
    <color name="ratingHigh">#00695C</color>
    <color name="ratingMedium">#757575</color>
    <color name="ratingLow">#D32F2F</color>

    <color name="searchBarBg">#B2DFDB</color>
    <color name="bottomNavBg">#FFFFFF</color>
    <color name="bottomNavUnselected">#757575</color>
</resources>
```

---

## 二、字体规范

| 层级 | 大小 | 颜色 | 粗细 | 用途 |
|------|------|------|------|------|
| H1 | 20sp | textPrimary | Bold | Toolbar 标题 |
| H2 | 18sp | textPrimary | Bold | 详情页电影标题 |
| Body | 14sp | textPrimary | Normal | 电影简介、列表标题 |
| Caption | 12sp | textSecondary | Normal | 评分、日期、演员角色名 |
| Overline | 10sp | textSecondary | Normal | 区域小标题（"演员"、"相似影片"） |

---

## 三、间距与尺寸

| 元素 | 尺寸 |
|------|------|
| 页面水平内边距 | 16dp |
| Item 间距 | 8dp |
| Toolbar 高度 | 56dp |
| BottomNav 高度 | 56dp |
| 海报缩略图（列表） | 80dp × 120dp |
| 海报大图（详情页） | match_parent × 280dp |
| 演员头像 | 60dp × 60dp (圆形) |
| 收藏按钮 | 48dp × 48dp |
| 搜索框高度 | 44dp |
| 分割线高度 | 1dp |

---

## 四、页面设计

### 4.1 首页（HomeFragment）

```
┌──────────────────────────────┐
│  Toolbar [靛青背景 #00695C]    │
│  "QMovie"  白色标题            │
├──────────────────────────────┤
│  ↓ SwipeRefreshLayout        │
│  ┌──────────────────────────┐│
│  │ ┌────┐ Title        ★7.8││
│  │ │海报│ 2026-03-15       ││
│  │ └────┘                   ││
│  │─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ││
│  │ ┌────┐ Title        ★8.2││
│  │ │海报│ 2026-02-20       ││
│  │ └────┘                   ││
│  │─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ││
│  │ ┌────┐ Title        ★6.5││
│  │ │海报│ 2026-01-10       ││
│  │ └────┘                   ││
│  │          ...              ││
│  │  [加载更多 ProgressBar]   ││
│  └──────────────────────────┘│
├──────────────────────────────┤
│  🏠首页    🔍搜索    ❤收藏   │
│  [靛青]   [灰色]   [灰色]    │
└──────────────────────────────┘
```

**Movie Item 布局** (`item_movie.xml`)：

```
┌─────────────────────────────────┐
│ ┌────────┐  电影标题 (14sp Bold) │  高度: wrap
│ │  海报   │  ★ 7.8 (12sp 靛青)  │
│ │ 80×120  │  2026-03-15 (12sp)  │
│ └────────┘                      │
├─────────────────────────────────┤  1dp divider
```

- 海报左侧，文字信息右侧垂直排列
- 评分根据数值显示不同颜色
- 无海报时显示靛青色占位图 + 电影图标

**状态处理**：
- **Loading**：首次加载显示居中 ProgressBar（靛青色）
- **Empty**：居中图标 + "暂无热映影片" 文字
- **Error**：居中错误图标 + 错误信息 + "点击重试" 按钮（靛青色文字按钮）
- **加载更多**：列表底部小型 ProgressBar
- **下拉刷新**：SwipeRefreshLayout 颜色设为 `#00BFA5`

---

### 4.2 搜索页（SearchFragment）

```
┌──────────────────────────────┐
│  Toolbar [靛青背景 #00695C]    │
│  "搜索"  白色标题              │
├──────────────────────────────┤
│  ┌──────────────────────────┐│
│  │ 🔍 搜索电影...            ││  搜索框: 浅靛青背景 #B2DFDB
│  └──────────────────────────┘│  圆角 22dp, 水平 margin 16dp
│                              │
│  ┌──────────────────────────┐│
│  │ ┌────┐ Title        ★7.8││  复用 item_movie 布局
│  │ │海报│ 2026-03-15       ││
│  │ └────┘                   ││
│  │─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ││
│  │ ┌────┐ Title        ★8.2││
│  │ │海报│ 2026-02-20       ││
│  │ └────┘                   ││
│  └──────────────────────────┘│
├──────────────────────────────┤
│  🏠首页    🔍搜索    ❤收藏   │
│  [灰色]   [靛青]   [灰色]    │
└──────────────────────────────┘
```

**搜索框样式**：
- 背景：`#B2DFDB`（浅靛青），圆角 22dp
- Hint 文字："搜索电影..."，颜色 `#757575`
- 输入文字：`#212121`
- 左侧搜索图标：`#00695C`
- 无边框、无下划线（扁平风格）

**状态处理**：
- **初始**：居中提示 "输入关键词搜索电影"（灰色文字 + 搜索图标）
- **搜索中**：搜索框下方显示水平 ProgressBar（靛青色细条）
- **无结果**：居中 "未找到相关影片" + 图标
- **Error**：同首页错误样式

---

### 4.3 详情页（DetailActivity）

```
┌──────────────────────────────┐
│  Toolbar [靛青背景 #00695C]    │
│  ← 返回   "电影详情"    ♡收藏 │
├──────────────────────────────┤
│  ┌──────────────────────────┐│
│  │                          ││
│  │      大海报 280dp        ││  scaleType: centerCrop
│  │                          ││
│  └──────────────────────────┘│
│                              │
│  电影标题 (18sp Bold)         │
│  ★ 8.2  |  2026-03-15       │  评分靛青色
│                              │
│  剧情简介文字 (14sp)          │  最多展示5行，
│  blah blah blah...           │  点击"展开"可查看全部
│                              │
│  ─── 演员 ──────────────────│  overline 标题
│  ┌────┐ ┌────┐ ┌────┐      │  横向滚动
│  │头像│ │头像│ │头像│ →    │  60dp 圆形
│  │名字│ │名字│ │名字│      │
│  │角色│ │角色│ │角色│      │  12sp 灰色
│  └────┘ └────┘ └────┘      │
│                              │
│  ─── 相似影片 ──────────────│  overline 标题
│  ┌────┐ ┌────┐ ┌────┐      │  横向滚动
│  │海报│ │海报│ │海报│ →    │  复用小海报+标题
│  │标题│ │标题│ │标题│      │
│  └────┘ └────┘ └────┘      │
└──────────────────────────────┘
```

**收藏按钮**：
- 位置：Toolbar 右侧
- 未收藏：空心心形图标，颜色 `#FFFFFF`（白色，在靛青 Toolbar 上）
- 已收藏：实心心形图标，颜色 `#FFFFFF`
- 点击动画：无（保持极简）

**演员 Item** (`item_cast.xml`)：

```
┌──────────┐
│  ○ 头像   │  60dp 圆形, 无头像显示灰色占位
│  演员名   │  12sp textPrimary, 居中, 单行省略
│  角色名   │  10sp textSecondary, 居中, 单行省略
└──────────┘
宽度: 80dp, 间距: 8dp
```

**相似影片 Item** (`item_movie_horizontal.xml`)：

```
┌──────────┐
│  ┌────┐  │
│  │海报│  │  100dp × 150dp
│  └────┘  │
│  标题    │  12sp, 居中, 最多2行
└──────────┘
宽度: 110dp, 间距: 8dp
```

**状态处理**：
- **Loading**：全屏居中 ProgressBar
- **演员加载失败**：该区域显示 "演员信息加载失败"（灰色文字），其余正常显示
- **相似影片加载失败**：同上独立降级
- **无海报**：靛青色背景 + 电影胶片图标

---

### 4.4 收藏页（FavoriteFragment）

```
┌──────────────────────────────┐
│  Toolbar [靛青背景 #00695C]    │
│  "我的收藏"  白色标题          │
├──────────────────────────────┤
│  ┌──────────────────────────┐│
│  │ ┌────┐ Title        ★7.8││  复用 item_movie 布局
│  │ │海报│ 2026-03-15       ││
│  │ └────┘                   ││
│  │─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ││
│  │ ┌────┐ Title  ← 左滑删除 ││  左滑显示红色删除背景
│  │ │海报│ [  DELETE  ]     ││  删除区域: #D32F2F
│  │ └────┘                   ││
│  │─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ││
│  │ ┌────┐ Title        ★8.2││
│  │ │海报│ 2026-02-20       ││
│  │ └────┘                   ││
│  └──────────────────────────┘│
├──────────────────────────────┤
│  🏠首页    🔍搜索    ❤收藏   │
│  [灰色]   [灰色]   [靛青]    │
└──────────────────────────────┘
```

**左滑删除**：
- 滑动方向：仅支持 ← 左滑
- 背景色：`#D32F2F`（红色）
- 图标：白色删除垃圾桶图标
- 无确认弹窗（直接删除，保持极简）

**状态处理**：
- **Empty**：居中心形图标（靛青色）+ "还没有收藏影片" + "去首页看看" 文字按钮
- **达到上限**：页面顶部显示靛青色提示条 "已达 500 部收藏上限，请先删除部分收藏"

---

## 五、底部导航栏

```
┌──────────────────────────────┐
│  🏠 首页    🔍 搜索    ❤ 收藏  │
└──────────────────────────────┘
```

| 属性 | 值 |
|------|-----|
| 背景色 | `#FFFFFF` |
| 选中图标/文字色 | `#00695C` (Primary) |
| 未选中图标/文字色 | `#757575` |
| 顶部分割线 | `#E0E0E0`, 1dp |
| 图标大小 | 24dp |
| 文字大小 | 12sp |
| 无位移动画 | `app:labelVisibilityMode="labeled"` |

图标使用 Material Icons：
- 首页：`ic_home` (outlined / filled)
- 搜索：`ic_search` (outlined / filled)
- 收藏：`ic_favorite` (outlined / filled)

---

## 六、通用组件

### 6.1 加载状态（ProgressBar）

- 颜色：`#00BFA5` (Accent)
- 首次全屏加载：居中圆形 ProgressBar
- 加载更多：列表底部小型圆形 ProgressBar
- 搜索中：搜索框下方水平细条 ProgressBar

### 6.2 错误状态

```
┌──────────────────────────┐
│                          │
│        ⚠ (48dp)         │  图标颜色: #757575
│                          │
│    网络连接失败           │  14sp, textPrimary
│    请检查网络后重试       │  12sp, textSecondary
│                          │
│      [ 点击重试 ]         │  文字按钮, 颜色 #00695C
│                          │
└──────────────────────────┘
```

### 6.3 空状态

```
┌──────────────────────────┐
│                          │
│        📋 (48dp)         │  图标颜色: #B2DFDB
│                          │
│      暂无数据             │  14sp, textSecondary
│                          │
└──────────────────────────┘
```

### 6.4 缓存过期提示条

当展示的是过期缓存数据时，在列表顶部显示：

```
┌──────────────────────────────┐
│ ⚠ 数据可能已过期，请联网刷新   │  背景: #B2DFDB, 文字: #004D40
└──────────────────────────────┘
```

高度 32dp，文字 12sp，左侧警告小图标。

### 6.5 收藏上限提示条

```
┌──────────────────────────────┐
│ ❤ 已达 500 部收藏上限         │  背景: #00695C, 文字: #FFFFFF
└──────────────────────────────┘
```

### 6.6 占位图

| 场景 | 样式 |
|------|------|
| 电影海报缺失 | 靛青色背景 `#B2DFDB` + 居中电影胶片图标 `#00695C` |
| 演员头像缺失 | 浅灰色背景 `#E0E0E0` + 居中人物图标 `#757575` |

---

## 七、主题配置

### styles.xml

```xml
<resources>
    <style name="AppTheme" parent="Theme.MaterialComponents.Light.NoActionBar">
        <item name="colorPrimary">@color/colorPrimary</item>
        <item name="colorPrimaryDark">@color/colorPrimaryDark</item>
        <item name="colorAccent">@color/colorAccent</item>
        <item name="android:windowBackground">@color/background</item>
        <item name="android:textColorPrimary">@color/textPrimary</item>
        <item name="android:textColorSecondary">@color/textSecondary</item>
        <item name="android:statusBarColor">@color/colorPrimaryDark</item>
    </style>

    <style name="Toolbar" parent="Widget.MaterialComponents.Toolbar">
        <item name="android:background">@color/colorPrimary</item>
        <item name="titleTextColor">@android:color/white</item>
        <item name="android:elevation">0dp</item>
    </style>

    <style name="SearchBar">
        <item name="android:background">@drawable/bg_search_bar</item>
        <item name="android:hint">搜索电影...</item>
        <item name="android:textColorHint">@color/textSecondary</item>
        <item name="android:textColor">@color/textPrimary</item>
        <item name="android:textSize">14sp</item>
        <item name="android:paddingStart">40dp</item>
        <item name="android:paddingEnd">16dp</item>
        <item name="android:singleLine">true</item>
    </style>
</resources>
```

### bg_search_bar.xml（搜索框背景 Drawable）

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/searchBarBg" />
    <corners android:radius="22dp" />
</shape>
```

---

## 八、设计总结

```mermaid
graph TD
    subgraph theme [靛青色主题 Flat Design]
        P["Primary #00695C"] --- PD["StatusBar #004D40"]
        P --- PL["Light #B2DFDB"]
        P --- A["Accent #00BFA5"]
    end

    subgraph pages [四个页面]
        H["首页 - 竖向列表"]
        S["搜索页 - 搜索框+列表"]
        D["详情页 - 大图+滚动"]
        F["收藏页 - 列表+左滑删"]
    end

    subgraph principles [设计原则]
        F1["扁平：0 elevation, 无阴影"]
        F2["极简：最少装饰元素"]
        F3["信息优先：内容密度最大化"]
        F4["原生控件：不自定义 View"]
    end

    theme --> pages
    principles --> pages
```

| 原则 | 实现方式 |
|------|---------|
| 扁平化 | Toolbar `elevation: 0dp`，Item 无卡片阴影，按钮无立体效果 |
| 靛青色主色 | Toolbar、BottomNav 选中态、评分高亮、加载器、搜索框背景 |
| 极简 | 列表 Item 仅 3 个信息（海报+标题+评分），无多余装饰 |
| 一致性 | 首页/搜索/收藏复用同一 Item 布局，仅详情页独立设计 |
| 状态完备 | 每个页面都定义了 Loading / Empty / Error / 正常 四种状态 |
