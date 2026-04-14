package com.example.qmovie.testutil;

import io.reactivex.rxjava3.android.plugins.RxAndroidPlugins;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import io.reactivex.rxjava3.schedulers.Schedulers;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

/**
 * 【教学】JUnit5 扩展：让 RxJava 在测试中同步执行。
 *
 * 为什么需要这个？
 *   生产代码中 subscribeOn(Schedulers.io()) 会把任务抛到 IO 线程池，
 *   observeOn(AndroidSchedulers.mainThread()) 会切回 Android 主线程。
 *   但 JVM 单元测试没有 Android 主线程，也不想让任务跑到其他线程
 *  （否则断言执行时异步操作可能还没完成）。
 *
 * 解决方案：
 *   把所有调度器替换为 Schedulers.trampoline()，它会在当前线程同步执行，
 *   这样 subscribe 返回时数据已经就绪，可以直接断言。
 *
 * 用法：在测试类上加 @ExtendWith(RxTestExtension.class)
 */
public class RxTestExtension implements BeforeEachCallback, AfterEachCallback {

    @Override
    public void beforeEach(ExtensionContext context) {
        // 将所有 RxJava 调度器替换为 trampoline（同步）
        RxJavaPlugins.setIoSchedulerHandler(scheduler -> Schedulers.trampoline());
        RxJavaPlugins.setComputationSchedulerHandler(scheduler -> Schedulers.trampoline());
        RxJavaPlugins.setNewThreadSchedulerHandler(scheduler -> Schedulers.trampoline());
        // Android 主线程调度器也替换为 trampoline
        RxAndroidPlugins.setInitMainThreadSchedulerHandler(scheduler -> Schedulers.trampoline());
        RxAndroidPlugins.setMainThreadSchedulerHandler(scheduler -> Schedulers.trampoline());
    }

    @Override
    public void afterEach(ExtensionContext context) {
        // 每个测试结束后重置，避免影响其他测试
        RxJavaPlugins.reset();
        RxAndroidPlugins.reset();
    }
}
