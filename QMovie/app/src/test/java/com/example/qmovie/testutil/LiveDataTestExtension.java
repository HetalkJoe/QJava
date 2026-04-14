package com.example.qmovie.testutil;

import androidx.arch.core.executor.ArchTaskExecutor;
import androidx.arch.core.executor.TaskExecutor;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

/**
 * 【教学】JUnit5 扩展：让 LiveData 在测试中同步执行。
 *
 * 为什么需要这个？
 *   LiveData.setValue() 内部会检查是否在主线程上调用，
 *   LiveData.postValue() 会通过 Handler 切到主线程。
 *   JVM 单元测试没有 Android 主线程，直接调 setValue 会抛异常。
 *
 * 解决方案：
 *   替换 ArchTaskExecutor 的实现，让"主线程判断"永远返回 true，
 *   让"异步投递"在当前线程同步执行。
 *   这等价于 JUnit4 中的 InstantTaskExecutorRule。
 *
 * 用法：在测试类上加 @ExtendWith(LiveDataTestExtension.class)
 */
public class LiveDataTestExtension implements BeforeEachCallback, AfterEachCallback {

    @Override
    public void beforeEach(ExtensionContext context) {
        ArchTaskExecutor.getInstance().setDelegate(new TaskExecutor() {
            @Override
            public void executeOnDiskIO(Runnable runnable) {
                // 单元测试中直接在当前线程执行
                runnable.run();
            }

            @Override
            public void postToMainThread(Runnable runnable) {
                // 不走 Handler，直接在当前线程执行
                runnable.run();
            }

            @Override
            public boolean isMainThread() {
                // 让 LiveData 认为当前就是主线程，允许 setValue
                return true;
            }
        });
    }

    @Override
    public void afterEach(ExtensionContext context) {
        ArchTaskExecutor.getInstance().setDelegate(null);
    }
}
