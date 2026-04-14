package com.example.qmovie.rx;

import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.CompletableTransformer;
import io.reactivex.rxjava3.core.FlowableTransformer;
import io.reactivex.rxjava3.core.SingleTransformer;
import io.reactivex.rxjava3.schedulers.Schedulers;

/**
 * RxJava 线程切换工具：统一封装 subscribeOn(io) + observeOn(mainThread)，
 * 各 ViewModel 通过 .compose(RxSchedulers.applySingleIO()) 一行完成线程调度，避免重复代码。
 */
public class RxSchedulers {

    /** Single: IO 线程订阅，主线程观察 */
    public static <T> SingleTransformer<T, T> applySingleIO() {
        return upstream -> upstream
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread());
    }

    /** Completable: IO 线程订阅，主线程观察 */
    public static CompletableTransformer applyCompletableIO() {
        return upstream -> upstream
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread());
    }

    /** Flowable: IO 线程订阅，主线程观察 */
    public static <T> FlowableTransformer<T, T> applyFlowableIO() {
        return upstream -> upstream
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread());
    }
}
