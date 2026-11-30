package com.example.soulreaper;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

/** 「N tick後にこの処理を実行する」ための小さな仕組み */
public class ServerScheduler {
    private static class Task {
        int delay;
        final Runnable action;

        Task(int delay, Runnable action) {
            this.delay = delay;
            this.action = action;
        }
    }

    private static final List<Task> TASKS = new ArrayList<>();

    public static void schedule(int delayTicks, Runnable action) {
        TASKS.add(new Task(Math.max(delayTicks, 1), action));
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (TASKS.isEmpty()) return;
            List<Runnable> due = new ArrayList<>();
            Iterator<Task> it = TASKS.iterator();
            while (it.hasNext()) {
                Task task = it.next();
                if (--task.delay <= 0) {
                    due.add(task.action);
                    it.remove();
                }
            }
            due.forEach(Runnable::run);
        });
    }
}
