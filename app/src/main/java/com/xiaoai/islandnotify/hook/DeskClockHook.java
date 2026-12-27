package com.xiaoai.islandnotify;

import android.app.Application;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.database.Cursor;
import android.net.Uri;
import androidx.core.content.ContextCompat;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;
import java.util.Set;

import com.xiaoai.islandnotify.modernhook.XC_MethodHook;
import com.xiaoai.islandnotify.modernhook.XposedBridge;

import static com.xiaoai.islandnotify.modernhook.XposedHelpers.findAndHookMethod;

/**
 * Hook 原生时钟应用（com.android.deskclock），
 * 在其进程内静默创建/删除系统闹钟，用于「自动叫醒」功能。
 * <p>
 * 通信方式：MainHook（voiceassist 进程）发送广播
 * {@link #ACTION_SCHEDULE_CLOCK_ALARMS} 给 deskclock 进程，
 * 本类在 deskclock 进程内接收后通过反射操作 AlarmHelper / Alarm 类。
 */
public class DeskClockHook {

    private static final String TAG           = "IslandNotifyDesk";
    private static final String DESKCLOCK_PKG = "com.android.deskclock";
    private static final String ALARM_LABEL_PREFIX = "课程表超级岛：";

    /** 由 MainHook 发出、DeskClockHook 接收的叫醒闹钟调度广播 */
    static final String ACTION_SCHEDULE_CLOCK_ALARMS =
            "com.xiaoai.islandnotify.ACTION_SCHEDULE_CLOCK_ALARMS";

    /** 存储我方已创建闹钟 ID 列表（逗号分隔 long）的 SP 文件名 */
    private static final String SP_WAKEUP     = "island_wakeup";
    /** 存储创建的闹钟 ID 列表的 SP 键 */
    private static final String KEY_ALARM_IDS = "created_alarm_ids";

    // ─────────────────────────────────────────────────────────────────────────
    // Xposed 入口
    // ─────────────────────────────────────────────────────────────────────────

    public void handleLoadPackage(String packageName, ClassLoader classLoader) throws Throwable {
        if (!DESKCLOCK_PKG.equals(packageName)) return;

        // 在 deskclock Application 启动时注册广播接收器
        findAndHookMethod("android.app.Application", classLoader,
                "onCreate", new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        Context ctx = (Application) param.thisObject;
                        registerScheduleReceiver(ctx, classLoader);
                        XposedBridge.log(TAG + ": 叫醒闹钟接收器已注册");
                    }
                });
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 广播注册
    // ─────────────────────────────────────────────────────────────────────────

    private void registerScheduleReceiver(Context ctx, ClassLoader cl) {
        IntentFilter filter = new IntentFilter(ACTION_SCHEDULE_CLOCK_ALARMS);
        BroadcastReceiver receiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                String action = intent.getAction();
                if (!ACTION_SCHEDULE_CLOCK_ALARMS.equals(action)) return;
                handleSchedule(context, intent, cl);
            }
        };
        ContextCompat.registerReceiver(ctx, receiver, filter, ContextCompat.RECEIVER_EXPORTED);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 调度主流程
    // ─────────────────────────────────────────────────────────────────────────

    private void handleSchedule(Context ctx, Intent intent, ClassLoader cl) {
        if (intent.getBooleanExtra("clear_only", false)) {
            deletePreviousAlarms(ctx, cl, new LinkedHashMap<>());
            return;
        }

        String beanJson = intent.getStringExtra("bean_json");
        if (beanJson == null || beanJson.isEmpty()) {
            XposedBridge.log(TAG + ": 无课程数据，跳过叫醒调度");
            return;
        }

        Map<Integer, String> planned = new LinkedHashMap<>();

        try {
            // 统一走 CourseScheduleParser：presentWeek 由它按 startDate 现算，
            // 不用镜像里存的那个值（用户长期不打开课表 App 时会过期）。
            CourseScheduleParser.ParsedSchedule parsed = CourseScheduleParser.parse(beanJson);
            int currentWeek = parsed.presentWeek;

            // 今天是星期几（1=周一…7=周日，与课表字段 day 一致）
            java.util.Calendar cal = java.util.Calendar.getInstance();
            int calDay      = cal.get(java.util.Calendar.DAY_OF_WEEK);
            int calTodayDay = (calDay == java.util.Calendar.SUNDAY) ? 7 : (calDay - 1);
            // 若 MainHook 已处理节假日/调休，使用传入的覆盖值
            int todayDay    = intent.getIntExtra("today_day_override",    calTodayDay);
            int weekOvr     = intent.getIntExtra("current_week_override", -1);
            // 学期外（已结束 / 未开始）忽略调休的周数覆盖，越界周不匹配任何课程，
            // 下面的循环自然找不到首节课，不会创建任何闹钟。
            boolean outOfTerm = parsed.isTermEnded() || parsed.isTermNotStarted();
            if (weekOvr > 0 && !outOfTerm) currentWeek = weekOvr;
            if (outOfTerm) {
                XposedBridge.log(TAG + ": 学期外（推算第" + currentWeek + " 周 / 共 "
                        + parsed.totalWeek + " 周），不创建叫醒闹钟");
            }

            boolean morningEnabled   = intent.getBooleanExtra("morning_enabled",   false);
            boolean afternoonEnabled = intent.getBooleanExtra("afternoon_enabled", false);
            boolean alarmVibrate = intent.getBooleanExtra("alarm_vibrate", ConfigDefaults.WAKEUP_ALARM_VIBRATE);
            int morningLastSec    = intent.getIntExtra("morning_last_sec",    4);
            int afternoonFirstSec = intent.getIntExtra("afternoon_first_sec", 5);

            // 找今日上午/下午第一节课（sections[0] 最小值）
            int    firstMorningSec   = Integer.MAX_VALUE; String morningName   = "";
            int    firstAfternoonSec = Integer.MAX_VALUE; String afternoonName = "";

            for (CourseScheduleParser.CourseSlot course : parsed.courses) {
                if (course.day != todayDay) continue;
                if (!course.isInWeek(currentWeek)) continue;
                int firstSec = course.firstSection;
                if (firstSec <= 0) continue;
                String courseName = course.courseName;
                // 上午：找所有 sections[0] ≤ morningLastSec 中最小的
                if (morningEnabled && firstSec <= morningLastSec && firstSec < firstMorningSec) {
                    firstMorningSec = firstSec;
                    morningName     = courseName;
                }
                // 下午：找所有 sections[0] ≥ afternoonFirstSec 中最小的
                if (afternoonEnabled && firstSec >= afternoonFirstSec && firstSec < firstAfternoonSec) {
                    firstAfternoonSec = firstSec;
                    afternoonName     = courseName;
                }
            }

            int nowMinutes = cal.get(java.util.Calendar.HOUR_OF_DAY) * 60 + cal.get(java.util.Calendar.MINUTE);
            if (firstMorningSec != Integer.MAX_VALUE) {
                collectRules(planned, intent.getStringExtra("morning_rules_json"), firstMorningSec, morningName, nowMinutes);
            }
            if (firstAfternoonSec != Integer.MAX_VALUE) {
                collectRules(planned, intent.getStringExtra("afternoon_rules_json"), firstAfternoonSec, afternoonName, nowMinutes);
            }

            Set<Long> existing = deletePreviousAlarms(ctx, cl, planned);
            if (existing == null || planned.isEmpty()) return;
            for (Map.Entry<Integer, String> entry : planned.entrySet()) {
                int minutes = entry.getKey();
                createAlarm(ctx, cl, minutes / 60, minutes % 60, entry.getValue(), alarmVibrate);
            }
            // 批量创建后只查一次，排除所有原有闹钟，避免误认同一时间的个人闹钟。
            List<Long> createdIds = findCreatedAlarmIds(ctx, cl, existing, planned);
            createdIds.addAll(loadAlarmIds(ctx)); // 保留清理失败的旧 ID，供下次重试。
            storeAlarmIds(ctx, createdIds);
            XposedBridge.log(TAG + ": 叫醒闹钟调度完成，共 " + createdIds.size() + " 个");

        } catch (Throwable e) {
            XposedBridge.log(TAG + ": 叫醒闹钟调度失败 → " + e);
        }
    }

    private static void collectRules(Map<Integer, String> planned, String json, int section,
            String courseName, int nowMinutes) throws org.json.JSONException {
        if (json == null || json.isEmpty()) return;
        org.json.JSONArray rules = new org.json.JSONArray(json);
        for (int i = 0; i < rules.length(); i++) {
            org.json.JSONObject rule = rules.optJSONObject(i);
            if (rule == null || rule.optInt("sec", -1) != section) continue;
            int hour = rule.optInt("hour", -1);
            int minute = rule.optInt("minute", -1);
            if (hour < 0 || hour > 23 || minute < 0 || minute > 59) continue;
            int minutes = hour * 60 + minute;
            if (minutes > nowMinutes) planned.putIfAbsent(minutes, ALARM_LABEL_PREFIX + courseName);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 创建单个闹钟（反射 Alarm + AlarmHelper）
    // ─────────────────────────────────────────────────────────────────────────

    private void createAlarm(Context ctx, ClassLoader cl,
                             int hour, int minute, String label, boolean vibrate) {
        try {
            Class<?> alarmCls = Class.forName("com.android.deskclock.Alarm", false, cl);
            Object   alarm    = alarmCls.newInstance();

            setField(alarm, "hour",          hour);
            setField(alarm, "minutes",       minute);
            setField(alarm, "vibrate",       vibrate);
            setField(alarm, "enabled",       true);
            setField(alarm, "deleteAfterUse", true); // 用后即焚

            // 标签（不同版本字段名不同）
            if (!setField(alarm, "label", label)) setField(alarm, "message", label);

            // 默认闹钟铃声
            Uri alertUri = android.media.RingtoneManager
                    .getDefaultUri(android.media.RingtoneManager.TYPE_ALARM);
            setField(alarm, "alert", alertUri);

            // DaysOfWeek：coded = 0 → 不重复（仅一次）
            Object daysOfWeek = getField(alarm, "daysOfWeek");
            if (daysOfWeek != null) {
                // 不同版本字段名为 "coded" 或 "mDays"
                if (!setField(daysOfWeek, "coded", 0)) setField(daysOfWeek, "mDays", 0);
            }

            // 调用 AlarmHelper.addAlarm(Context, Alarm)
            Method addMethod = resolveAddAlarmMethod(cl, alarmCls);
            if (addMethod == null) {
                XposedBridge.log(TAG + ": 未找到 AlarmHelper.addAlarm，无法创建闹钟");
                return;
            }
            addMethod.setAccessible(true);
            addMethod.invoke(null, ctx, alarm);
        } catch (Throwable e) {
            XposedBridge.log(TAG + ": createAlarm 失败 → " + e);
        }
    }

    /**
     * 在多个已知路径中查找 AlarmHelper.addAlarm(Context, Alarm) 静态方法。
     * MIUI 各版本中 AlarmHelper 的包路径会有差异。
     */
    private Method resolveAddAlarmMethod(ClassLoader cl, Class<?> alarmCls) {
        String[] helperPaths = {
                "com.android.deskclock.util.AlarmHelper",
                "com.android.deskclock.AlarmHelper",
                "com.android.deskclock.provider.AlarmHelper",
        };
        for (String path : helperPaths) {
            try {
                Class<?> helperCls = Class.forName(path, false, cl);
                Method m = helperCls.getDeclaredMethod("addAlarm", Context.class, alarmCls);
                m.setAccessible(true);
                return m;
            } catch (Throwable ignored) {}
        }
        return null;
    }

    private List<Long> findCreatedAlarmIds(Context ctx, ClassLoader cl, Set<Long> existing,
            Map<Integer, String> planned) {
        List<Long> created = new ArrayList<>();
        try (Cursor c = ctx.getContentResolver().query(getAlarmContentUri(cl), null, null, null, null)) {
            if (c == null) return created;
            int idIndex = c.getColumnIndexOrThrow("_id");
            int hourIndex = c.getColumnIndexOrThrow("hour");
            int minuteIndex = c.getColumnIndexOrThrow("minutes");
            while (c.moveToNext()) {
                long id = c.getLong(idIndex);
                if (existing.contains(id)) continue;
                int minutes = c.getInt(hourIndex) * 60 + c.getInt(minuteIndex);
                String expected = planned.get(minutes);
                String label = readLabel(c);
                if (expected != null && (label == null || expected.equals(label))) created.add(id);
            }
        }
        return created;
    }

    // null 表示系统时钟未提供标签列，空字符串表示用户没有设置标签。
    private static String readLabel(Cursor c) {
        int label = c.getColumnIndex("label");
        int message = c.getColumnIndex("message");
        if (label < 0 && message < 0) return null;
        if (label >= 0 && !c.isNull(label) && !c.getString(label).isEmpty()) return c.getString(label);
        return message >= 0 && !c.isNull(message) ? c.getString(message) : "";
    }

    private static boolean isModuleAlarm(String label, boolean recorded) {
        if (label == null) return recorded;
        // 旧版使用通用前缀，必须同时命中记录的 ID，防止清理同名的个人闹钟。
        return label.startsWith(ALARM_LABEL_PREFIX)
                || (recorded && (label.startsWith("课程提醒：") || label.startsWith("课表提醒：")));
    }

    /** 返回保留的闹钟 ID，读取失败时中止此次重建。 */
    private Set<Long> deletePreviousAlarms(Context ctx, ClassLoader cl, Map<Integer, String> planned) {
        Set<Long> recorded = new HashSet<>(loadAlarmIds(ctx));
        Set<Long> existing = new HashSet<>();
        Map<Long, Integer> toDelete = new LinkedHashMap<>();
        try (Cursor c = ctx.getContentResolver().query(getAlarmContentUri(cl), null, null, null, null)) {
            if (c == null) return null;
            int idIndex = c.getColumnIndexOrThrow("_id");
            while (c.moveToNext()) {
                long id = c.getLong(idIndex);
                if (isModuleAlarm(readLabel(c), recorded.contains(id))) {
                    int hour = c.getInt(c.getColumnIndexOrThrow("hour"));
                    int minute = c.getInt(c.getColumnIndexOrThrow("minutes"));
                    toDelete.put(id, hour * 60 + minute);
                } else {
                    existing.add(id);
                }
            }
        } catch (RuntimeException e) {
            XposedBridge.log(TAG + ": 读取系统闹钟失败 → " + e);
            return null;
        }
        List<Long> failed = new ArrayList<>();
        for (Map.Entry<Long, Integer> alarm : toDelete.entrySet()) {
            long id = alarm.getKey();
            if (!deleteAlarmById(ctx, cl, id)) {
                failed.add(id);
                existing.add(id);
                planned.remove(alarm.getValue());
            }
        }
        storeAlarmIds(ctx, failed);
        if (!failed.isEmpty()) {
            XposedBridge.log(TAG + ": 部分旧闹钟清理失败，跳过重复创建 " + failed);
        }
        return existing;
    }

    /** 反射获取 Alarm.CONTENT_URI，失败则返回硬编码 URI */
    private Uri getAlarmContentUri(ClassLoader cl) {
        try {
            Class<?> alarmCls = Class.forName("com.android.deskclock.Alarm", false, cl);
            java.lang.reflect.Field f = alarmCls.getDeclaredField("CONTENT_URI");
            f.setAccessible(true);
            Object val = f.get(null);
            if (val instanceof Uri) return (Uri) val;
        } catch (Throwable ignored) {}
        return Uri.parse("content://com.android.deskclock/alarm");
    }

    private boolean deleteAlarmById(Context ctx, ClassLoader cl, long id) {
        // 直接操作 ContentProvider（反射 removeAlarm 在此设备上无效，CP 可靠）
        try {
            Uri base = getAlarmContentUri(cl);
            // 优先 path-based URI（更可靠）
            int rows = ctx.getContentResolver().delete(
                    android.content.ContentUris.withAppendedId(base, id), null, null);
            if (rows > 0) return true;
            // 再尝试 WHERE 子句
            return ctx.getContentResolver().delete(base, "_id = ?", new String[]{String.valueOf(id)}) > 0;
        } catch (Throwable e2) {
            XposedBridge.log(TAG + ": ContentProvider 删除失败 id=" + id + " → " + e2.getMessage());
            return false;
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 持久化已创建闹钟 ID 列表
    // ─────────────────────────────────────────────────────────────────────────

    private void storeAlarmIds(Context ctx, List<Long> ids) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < ids.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(ids.get(i));
        }
        ctx.getSharedPreferences(SP_WAKEUP, Context.MODE_PRIVATE)
           .edit().putString(KEY_ALARM_IDS, sb.toString()).apply();
    }

    private List<Long> loadAlarmIds(Context ctx) {
        String stored = ctx.getSharedPreferences(SP_WAKEUP, Context.MODE_PRIVATE)
                           .getString(KEY_ALARM_IDS, "");
        List<Long> ids = new ArrayList<>();
        if (stored == null || stored.isEmpty()) return ids;
        for (String part : stored.split(",")) {
            try { ids.add(Long.parseLong(part.trim())); }
            catch (NumberFormatException ignored) {}
        }
        return ids;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 反射工具方法
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * 设置对象字段（向父类递归查找），返回是否成功。
     */
    private boolean setField(Object obj, String name, Object value) {
        Field f = findField(obj.getClass(), name);
        if (f == null) return false;
        try {
            f.setAccessible(true);
            f.set(obj, value);
            return true;
        } catch (Throwable e) {
            return false;
        }
    }

    /** 获取对象字段值（向父类递归查找），失败返回 null。 */
    private Object getField(Object obj, String name) {
        Field f = findField(obj.getClass(), name);
        if (f == null) return null;
        try {
            f.setAccessible(true);
            return f.get(obj);
        } catch (Throwable e) {
            return null;
        }
    }

    private Field findField(Class<?> cls, String name) {
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            try { return c.getDeclaredField(name); }
            catch (NoSuchFieldException ignored) {}
        }
        return null;
    }
}
