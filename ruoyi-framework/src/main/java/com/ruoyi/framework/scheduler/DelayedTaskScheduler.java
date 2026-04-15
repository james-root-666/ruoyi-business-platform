package com.ruoyi.framework.scheduler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.lang.reflect.Method;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class DelayedTaskScheduler implements ApplicationRunner, DisposableBean {

    private static final Logger log = LoggerFactory.getLogger(DelayedTaskScheduler.class);

    // 延时队列
    private final DelayQueue<DelayTask> delayQueue = new DelayQueue<>();

    // 任务映射：key = uniqueId (groupId_methodName_params), value = Task
    // 用于快速取消任务
    private final ConcurrentHashMap<String, DelayTask> taskMap = new ConcurrentHashMap<>();

    // 消费者线程
    private ExecutorService executorService;
    private Thread consumerThread;
    private volatile boolean running = true;

    @PostConstruct
    public void init() {
        executorService = Executors.newFixedThreadPool(5, r -> {
            Thread t = new Thread(r, "DelayedTask-Worker");
            t.setDaemon(true);
            return t;
        });

        consumerThread = new Thread(() -> {
            while (running && !Thread.currentThread().isInterrupted()) {
                try {
                    DelayTask task = delayQueue.take(); // 阻塞获取
                    if (task != null) {
                        // 双重检查是否被取消
                        String key = task.getUniqueKey();
                        if (taskMap.remove(key) != null) {
                            log.info("执行延时任务: {}", key);
                            try {
                                task.execute();
                            } catch (Exception e) {
                                log.error("延时任务执行失败: {}", key, e);
                            }
                        } else {
                            log.debug("任务已取消，跳过执行: {}", key);
                        }
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }, "DelayedTask-Consumer");
        consumerThread.setDaemon(true);
        consumerThread.start();
        log.info("延时任务调度器已启动");
    }

    /**
     * 提交任务 (由切面调用)
     */
    public void submit(String groupId, String methodName, Object[] args, Method method, Object target, long delay, TimeUnit unit) {
        String uniqueKey = generateKey(groupId, methodName, args);

        // 如果已存在，先取消旧的 (防止重复提交)
        cancelTask(uniqueKey);

        DelayTask task = new DelayTask(uniqueKey, () -> {
            try {
                // 反射调用原方法
                method.invoke(target, args);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }, unit.toMillis(delay));

        if (delayQueue.offer(task)) {
            taskMap.put(uniqueKey, task);
            log.debug("延时任务已添加: {}, 延迟: {} {}", uniqueKey, delay, unit);
        }
    }

    /**
     * 手动提交任务
     */
    public void submit(String uniqueKey, Runnable Task, long delay, TimeUnit unit) {
        // 如果已存在，先取消旧的
        cancelTask(uniqueKey);

        DelayTask task = new DelayTask(uniqueKey, Task, unit.toMillis(delay));

        if (delayQueue.offer(task)) {
            taskMap.put(uniqueKey, task);
            log.debug("延时任务已手动添加: {}, 延迟: {} {}", uniqueKey, delay, unit);
        }
    }

    /**
     * 取消任务 (供业务代码手动调用)
     * 例如：支付成功后调用 DelayedTaskScheduler.cancelTask("order", "closeOrder", orderId)
     */
    public boolean cancelTask(String groupId, String methodName, Object... args) {
        String key = generateKey(groupId, methodName, args);
        return cancelTask(key);
    }

    private boolean cancelTask(String key) {
        DelayTask removed = taskMap.remove(key);
        // 注意：这里不从 delayQueue 物理移除 (O(N))，而是依靠执行时的 map 检查来逻辑跳过，性能更高
        return removed != null;
    }

    private String generateKey(String groupId, String methodName, Object[] args) {
        StringBuilder sb = new StringBuilder(groupId).append(":").append(methodName);
        if (args != null && args.length > 0) {
            // 简单取第一个参数作为标识，通常订单ID是第一个参数
            sb.append(":").append(args[0]);
        }
        return sb.toString();
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // 【关键功能】应用启动后，这里可以预留接口让业务层注册需要恢复的任务
        // 具体实现见下方的 "第三步：业务集成"
        log.info("延时任务调度器准备就绪，等待业务层注册恢复数据...");
    }

    @Override
    public void destroy() {
        running = false;
        if (consumerThread != null) consumerThread.interrupt();
        if (executorService != null) executorService.shutdown();
    }

    // 内部任务类
    static class DelayTask implements Delayed {
        private final String uniqueKey;
        private final Runnable runnable;
        private final long expireTime;
        private static final AtomicLong idGen = new AtomicLong();
        private final long id = idGen.getAndIncrement();

        public DelayTask(String uniqueKey, Runnable runnable, long delayMs) {
            this.uniqueKey = uniqueKey;
            this.runnable = runnable;
            this.expireTime = System.currentTimeMillis() + delayMs;
        }

        public String getUniqueKey() { return uniqueKey; }

        public void execute() { runnable.run(); }

        @Override
        public long getDelay(TimeUnit unit) {
            long diff = expireTime - System.currentTimeMillis();
            return unit.convert(diff, TimeUnit.MILLISECONDS);
        }

        @Override
        public int compareTo(Delayed o) {
            if (this.expireTime < ((DelayTask) o).expireTime) return -1;
            if (this.expireTime > ((DelayTask) o).expireTime) return 1;
            return Long.compare(this.id, ((DelayTask) o).id);
        }
    }
}