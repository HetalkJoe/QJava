# QJava

一个用于 Java 学习和 Android 实践的综合项目。

## 项目结构

```
QJava/
├── QMovie/          # 极简影视 App - Android 实践项目
├── md/              # Java 学习文档
└── specs/           # 项目规格文档
```

## QMovie - 极简影视 App

一个使用 Java 开发的 Android 影视应用，设计用于实践高级 Java/Android 知识点。

### 功能特性

- **首页**：热映电影列表，支持下拉刷新和上拉加载更多
- **搜索页**：关键词搜索电影，使用 RxJava 防抖处理
- **详情页**：电影详情、演员列表、相似推荐，支持并行请求
- **收藏页**：本地收藏管理，使用 Room 数据库存储

### 技术栈

| 技术 | 用途 |
|------|------|
| MVVM | 架构模式 |
| Retrofit 2 | 网络请求 |
| OkHttp 3 | HTTP 客户端 |
| RxJava 3 | 响应式编程 |
| Room | 本地数据库 |
| Glide | 图片加载 |
| TMDB API | 电影数据源 |

### 核心知识点

- **RxJava**：Single/Flowable/Completable、线程调度、操作符（debounce、zip、switchMap等）
- **MVVM**：ViewModel + LiveData + Repository
- **网络层**：Retrofit + OkHttp 拦截器、缓存策略
- **多线程**：线程池、RxJava 线程调度
- **数据库**：Room + RxJava 集成
- **设计模式**：单例、观察者、Builder、工厂、适配器等

## Java 学习文档

项目包含丰富的 Java 学习资料：

| 文档 | 内容 |
|------|------|
| 01-Java基础与面向对象.md | Java 基础语法、面向对象编程 |
| 02-集合框架与数据结构.md | Collection、Map、数据结构 |
| 03-IO与文件操作.md | Java IO、NIO、文件操作 |
| 04-多线程与并发编程.md | 线程基础、同步机制、并发工具 |
| 05-线程池与多线程调优.md | 线程池原理、调优策略 |
| 06-网络编程与HTTP.md | Socket、HTTP协议、网络编程 |
| 07-函数式编程与Stream.md | Lambda、Stream API、函数式接口 |
| 08-Android中的Java进阶.md | Android 中的 Java 高级应用 |

## 许可证

本项目仅供个人学习使用。
