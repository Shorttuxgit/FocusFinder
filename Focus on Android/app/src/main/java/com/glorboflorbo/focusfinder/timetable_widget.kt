/*
 * Copyright (C) 2026 mipusinit
 * Copyright (C) 2026 Shorttuxgit
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * Modified by Shorttuxgit, 2026.
 */

package com.glorboflorbo.focusfinder

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.content.res.Resources
import android.graphics.Color
import android.icu.util.Calendar
import android.icu.util.GregorianCalendar
import android.os.Bundle
import android.util.Log
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import androidx.core.content.edit
import com.google.android.material.color.DynamicColors
import com.google.gson.Gson
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.ObjectInputStream
import java.io.ObjectOutputStream
import java.text.SimpleDateFormat


//val timetable_widget_data = "com.glorboflorbo.focusfinder.widget_data";
val timetable_widget_ids = "com.glorboflorbo.focusfinder.widget_ids";
val timetable_widget_update = "com.glorboflorbo.focusfinder.ACTION_AUTO_UPDATE_WIDGET";
/**
 * Implementation of App Widget functionality.
 */
fun resend_request_or_cancel(ctx : Context)
{
    val alarm = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager;
    val intent = Intent()
    intent.action = timetable_widget_update
    intent.setClass(ctx, timetable_widget::class.java);

    val pintent = PendingIntent.getBroadcast(ctx, 0, intent,
        PendingIntent.FLAG_CANCEL_CURRENT or PendingIntent.FLAG_IMMUTABLE);

    Log.println(Log.DEBUG, "cancel", "cancelled");
    //Log.println(Log.DEBUG, "who?", "${Log.getStackTraceString(Throwable())}");
    //WorkManager.getInstance(ctx).cancelUniqueWork("TimetableWidget");
    alarm.cancel(pintent);
    //WorkManager.getInstance(ctx).cancelUniqueWork("TimetableWidget");
    val aman = AppWidgetManager.getInstance(ctx);
    val ids: IntArray = aman.getAppWidgetIds(ComponentName(ctx, timetable_widget::class.java))
    if(ids.size > 0)
        resend_request(ctx);
}
fun resend_request(ctx : Context)
{
    var gt = create_gregorian();
    if(gt.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY || gt.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY)
    {
        gt.add(Calendar.WEEK_OF_YEAR, 1);
        gt.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
        gt.set(Calendar.HOUR_OF_DAY, 8);
        gt.set(Calendar.MINUTE, 45);
        gt.set(Calendar.SECOND, 0);
        gt.set(Calendar.MILLISECOND, 0);
    }
    else if(gt.get(Calendar.HOUR_OF_DAY) < 8 || (gt.get(Calendar.HOUR_OF_DAY) == 8 && gt.get(Calendar.MINUTE) < 45)) {
        gt.set(Calendar.HOUR_OF_DAY, 8);
        gt.set(Calendar.MINUTE, 45);
        gt.set(Calendar.SECOND, 0);
        gt.set(Calendar.MILLISECOND, 0);
    }
    else if(gt.get(Calendar.HOUR_OF_DAY) < 10 || (gt.get(Calendar.HOUR_OF_DAY) == 10 && gt.get(
            Calendar.MINUTE) < 30))
    {
        gt.set(Calendar.HOUR_OF_DAY, 10);
        gt.set(Calendar.MINUTE, 30);
        gt.set(Calendar.SECOND, 0);
        gt.set(Calendar.MILLISECOND, 0);
    }
    else if(gt.get(Calendar.HOUR_OF_DAY) < 12 || (gt.get(Calendar.HOUR_OF_DAY) == 12 && gt.get(
            Calendar.MINUTE) < 45))
    {
        gt.set(Calendar.HOUR_OF_DAY, 12);
        gt.set(Calendar.MINUTE, 45);
        gt.set(Calendar.SECOND, 0);
        gt.set(Calendar.MILLISECOND, 0);
    }
    else if(gt.get(Calendar.HOUR_OF_DAY) < 14 || (gt.get(Calendar.HOUR_OF_DAY) == 14 && gt.get(
            Calendar.MINUTE) < 30))
    {
        gt.set(Calendar.HOUR_OF_DAY, 14);
        gt.set(Calendar.MINUTE, 30);
        gt.set(Calendar.SECOND, 0);
        gt.set(Calendar.MILLISECOND, 0);
    }
    else
    {
        gt.add(Calendar.DAY_OF_WEEK, 1);
        gt.set(Calendar.HOUR_OF_DAY, 8);
        gt.set(Calendar.MINUTE, 45);
        gt.set(Calendar.SECOND, 0);
        gt.set(Calendar.MILLISECOND, 0);

        if(gt.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY || gt.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY)
        {
            gt.add(Calendar.WEEK_OF_YEAR, 1);
            gt.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
            gt.set(Calendar.HOUR_OF_DAY, 8);
            gt.set(Calendar.MINUTE, 45);
            gt.set(Calendar.SECOND, 0);
            gt.set(Calendar.MILLISECOND, 0);
        }
    }

    //gt = create_gregorian();
    //gt.add(Calendar.MINUTE, 3);

    Log.println(Log.DEBUG, "d", "t ${timetable_widget.qsdfmt.format(gt.time)}");
    val time = gt.timeInMillis;
    val now = create_gregorian().timeInMillis;

    val aman = AppWidgetManager.getInstance(ctx);
    val ids: IntArray = aman.getAppWidgetIds(ComponentName(ctx, timetable_widget::class.java))

    val alarm = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager;
    val intent = Intent()
    intent.action = timetable_widget_update
    intent.setClass(ctx, timetable_widget::class.java);
    intent.putExtra(timetable_widget_ids, ids);

    val pintent = PendingIntent.getBroadcast(ctx, 0, intent,
        PendingIntent.FLAG_CANCEL_CURRENT or PendingIntent.FLAG_IMMUTABLE);

    //alarm.setWindow(AlarmManager.RTC_WAKEUP, time, 1000*60*60, pintent);
    alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, time, pintent);

    /*val request = PeriodicWorkRequestBuilder<timetable_worker>(
        30, java.util.concurrent.TimeUnit.DAYS
    ).setInitialDelay(time-now, java.util.concurrent.TimeUnit.MILLISECONDS).build();
    WorkManager.getInstance(ctx).enqueueUniquePeriodicWork(
        "TimetableWidget",
        ExistingPeriodicWorkPolicy.REPLACE,
        request,
    );*/
}
/*class timetable_worker(val ctx : Context, val wp : WorkerParameters) : Worker(ctx, wp)
{
    override fun doWork(): Result {
        val aman = AppWidgetManager.getInstance(ctx);
        val ids: IntArray = aman.getAppWidgetIds(ComponentName(ctx, timetable_widget::class.java)) ?: return Result.success();

        val intent = Intent()
        intent.action = timetable_widget_update;
        intent.setClass(ctx, timetable_widget::class.java);
        intent.putExtra(timetable_widget_ids, ids);

        ctx.sendBroadcast(intent);

        //resend_request_or_cancel(ctx);
        return Result.success();
    }

}*/
class timetable_widget : AppWidgetProvider() {
    companion object {
        val sdfmt : SimpleDateFormat = SimpleDateFormat("HH:mm");

        val sdfmt4 : SimpleDateFormat = SimpleDateFormat("EEEE, d'th' MMMM yyyy");
        val sdfmt3 : SimpleDateFormat = SimpleDateFormat("EEEE, d'rd' MMMM yyyy");
        val sdfmt2 : SimpleDateFormat = SimpleDateFormat("EEEE, d'nd' MMMM yyyy");
        val sdfmt1 : SimpleDateFormat = SimpleDateFormat("EEEE, d'st' MMMM yyyy");

        fun day_to_sdfmt(dm : Int) : SimpleDateFormat
        {
            var sdfmt = when (dm % 10) {
                1 -> sdfmt1;
                2 -> sdfmt2;
                3 -> sdfmt3;
                else -> {
                    sdfmt4; }
            }
            if (dm >= 11 && dm <= 13)
                sdfmt = sdfmt4;
            return sdfmt;
        }

        val dsdfmt : SimpleDateFormat = SimpleDateFormat("dd/MM/yy");

        val qsdfmt : SimpleDateFormat = SimpleDateFormat("dd/MM/yy HH:mm");
    }
    //var cached_data : List<timetable_day?>? = null;
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        Log.println(Log.DEBUG, "ffs", "Why am i being called mate?");

        var data : List<timetable_day?>? = null;
        val shared_prefs = context.getSharedPreferences("focusfinder_widget", Context.MODE_PRIVATE);
        val str = shared_prefs.getString("widget_cache", null);
        if(str != null) {
            val bdata = Gson().fromJson(str, ByteArray::class.java);
            val bis = ByteArrayInputStream(bdata);
            val ois = ObjectInputStream(bis);
            data = ois.readObject() as List<timetable_day?>;
            ois.close();
            bis.close();
        }
        // There may be multiple widgets active, so update all of them
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId, data)
        }
        // fuck off android
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        update(context, appWidgetManager, intArrayOf(appWidgetId), null);
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
    }
    override fun onReceive(context: Context?, intent: Intent?) {
        if(intent == null || context == null)
            return super.onReceive(context, intent);

        val ids_ = intent.extras?.getIntArray(timetable_widget_ids);
        Log.println(Log.DEBUG, "got", "${intent.action} with ids ${ids_?.joinToString()}");

        val ids = ids_ ?: return super.onReceive(context, intent);
        //val data: List<timetable_day?>? = intent.extras?.getParcelableArrayList(timetable_widget_data);
        update(context, AppWidgetManager.getInstance(context), ids, null);
    }
    //data class timetable_list(val data : List<timetable_day?>);
    fun update(context : Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray, data : List<timetable_day?>?)
    {
        //val st = create_gregorian();
        //st.set(Calendar.HOUR_OF_DAY, 14);
        //st.set(Calendar.MINUTE, 30);
        //val et = create_gregorian();
        //et.set(Calendar.HOUR_OF_DAY, 16);
        //et.set(Calendar.MINUTE, 0);

        //data?.get(0)?.events[3] = timetable_event(st, et, "Titile", "Rooom", "Staffaf");
        //Log.println(Log.DEBUG, "cached_data", "is ${cached_data}, ${data}, ${this}");
        if(data == null)
        {
            Log.println(Log.DEBUG, "ids is c", "got ${appWidgetIds}");
            var data : List<timetable_day?>? = null;
            val shared_prefs = context.getSharedPreferences("focusfinder_widget", Context.MODE_PRIVATE);
            val str = shared_prefs.getString("widget_cache", null);
            if(str != null) {
                val bdata = Gson().fromJson(str, ByteArray::class.java);
                val bis = ByteArrayInputStream(bdata);
                val ois = ObjectInputStream(bis);
                data = ois.readObject() as List<timetable_day?>;
                ois.close();
                bis.close();
            }
            for (appWidgetId in appWidgetIds) {
                Log.println(Log.DEBUG, "data is c", "got ${data}");
                updateAppWidget(context, appWidgetManager, appWidgetId, data)
            }
        }
        else {
            Log.println(Log.DEBUG, "ids is r", "got ${appWidgetIds}");
            for (appWidgetId in appWidgetIds) {
                updateAppWidget(context, appWidgetManager, appWidgetId, data)
            }

            val shared_prefs = context.getSharedPreferences("focusfinder_widget", Context.MODE_PRIVATE);
            shared_prefs.edit {
                val bos = ByteArrayOutputStream();
                val os = ObjectOutputStream(bos)
                os.writeObject(data)
                os.close()

                val ar = bos.toByteArray();
                bos.close();

                val gs = Gson().toJson(ar);
                putString("widget_cache", gs);
            }
        }
        resend_request_or_cancel(context);
    }

    override fun onEnabled(context: Context) {
        Log.println(Log.DEBUG, "resend_request", "odint");
        resend_request_or_cancel(context);
    }

    override fun onDisabled(context: Context) {
        // Enter relevant functionality for when the last widget is disabled
        resend_request_or_cancel(context);
    }
}
internal fun dark_theme(resources: Resources) : Boolean
{
    return resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
}
internal fun updateAppWidget(
    context: Context,
    appWidgetManager: AppWidgetManager,
    appWidgetId: Int,
    data : List<timetable_day?>?,
) {
    val opts = appWidgetManager.getAppWidgetOptions(appWidgetId);
    val hgh = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT);
    val views = RemoteViews(context.packageName, R.layout.timetable_widget)

    views.setViewVisibility(R.id.vdate2, View.VISIBLE);
    views.setViewVisibility(R.id.vlast2, View.VISIBLE);
    if(data == null)
    {
        views.setViewVisibility(R.id.vtime, View.GONE);
        views.setViewVisibility(R.id.vtitle, View.GONE);
        views.setViewVisibility(R.id.vstaff, View.GONE);
        views.setViewVisibility(R.id.vroom, View.GONE);
        views.setViewVisibility(R.id.no_data, View.GONE);
        views.setViewVisibility(R.id.vdate, View.GONE);
        views.setViewVisibility(R.id.vlast, View.GONE);
        views.setViewVisibility(R.id.ll_ev1, View.GONE);
        views.setViewVisibility(R.id.ll_ev2, View.GONE);
        views.setViewVisibility(R.id.ll_ev3, View.GONE);
        views.setViewVisibility(R.id.ll_info, View.GONE);

        views.setViewVisibility(R.id.invalid_data, View.VISIBLE);
    }
    else if(hgh >= 240f)
    {
        views.setViewVisibility(R.id.invalid_data, View.GONE);
        views.setViewVisibility(R.id.vdate, View.GONE);
        views.setViewVisibility(R.id.vlast, View.GONE);

        val time = create_gregorian();

        if(time.get(Calendar.HOUR_OF_DAY) > 14 || (time.get(Calendar.HOUR_OF_DAY) == 14 && time.get(
                Calendar.MINUTE) >= 30))
            time.timeInMillis += 24*60*60*1000;

        time.timeInMillis = (time.timeInMillis/1000/60/60/24)*24*60*60*1000;

        var eday : timetable_day? = null;

        for(day in data)
        {
            if(day == null)
                continue;

            var all_free = true;
            for(ev in day.events)
            {
                if(ev?.free == false)
                {
                    all_free = false;
                    break;
                }
            }
            if(all_free)
                continue;

            val di = day.day_id;
            if(di.timeInMillis >= time.timeInMillis)
            {
                eday = day;
                break;
            }
        }

        if(eday == null)
        {
            views.setViewVisibility(R.id.vtime, View.GONE);
            views.setViewVisibility(R.id.vtitle, View.GONE);
            views.setViewVisibility(R.id.vstaff, View.GONE);
            views.setViewVisibility(R.id.vroom, View.GONE);
            views.setViewVisibility(R.id.ll_ev1, View.GONE);
            views.setViewVisibility(R.id.ll_ev2, View.GONE);
            views.setViewVisibility(R.id.ll_ev3, View.GONE);
            views.setViewVisibility(R.id.ll_info, View.GONE);

            views.setViewVisibility(R.id.no_data, View.VISIBLE);
        }
        else
        {
            views.setViewVisibility(R.id.vtime, View.VISIBLE);
            views.setViewVisibility(R.id.vtitle, View.VISIBLE);
            views.setViewVisibility(R.id.vstaff, View.VISIBLE);
            views.setViewVisibility(R.id.vroom, View.VISIBLE);
            views.setViewVisibility(R.id.ll_info, View.VISIBLE);

            views.setViewVisibility(R.id.ll_ev1, View.VISIBLE);
            views.setViewVisibility(R.id.ll_ev2, View.VISIBLE);
            views.setViewVisibility(R.id.ll_ev3, View.VISIBLE);

            val now = create_gregorian();
            val ns = timetable_widget.qsdfmt.format(now.time);

            var ts = eday.day_id.timeInMillis;

            val ts_d = create_gregorian();
            ts_d.timeInMillis = ts;

            val str = timetable_widget.dsdfmt.format(ts_d.time);

            views.setTextViewText(R.id.vlast2, ns);
            views.setTextViewText(R.id.vdate2, str);

            val tview = listOf(
                listOf(R.id.vtime, R.id.vtitle, R.id.vstaff, R.id.vroom, R.id.ll_ev0),
                listOf(R.id.vstime, R.id.vstitle, R.id.vsstaff, R.id.vsroom, R.id.ll_ev1),
                listOf(R.id.vttime, R.id.vttitle, R.id.vtstaff, R.id.vtroom, R.id.ll_ev2),
                listOf(R.id.vftime, R.id.vftitle, R.id.vfstaff, R.id.vfroom, R.id.ll_ev3),
            );
            // only lessons 1, 2, 4, 5 are *actual* lessons
            val lesson_is = listOf(1, 2, 4, 5);
            tview.forEachIndexed { i2, obs ->
                val i = lesson_is[i2];
                val event = eday.events[i] ?: return@forEachIndexed;
                views.setTextViewText(obs[0], "${timetable_widget.sdfmt.format(event.time_start.getTime())} - ${timetable_widget.sdfmt.format(event.time_end.getTime())}");
                views.setTextViewText(obs[2], "staff: ${event.staff}");
                views.setTextViewText(obs[3], "room: ${event.room}");
                views.setTextViewText(obs[1], event.title);

                when(event.type)
                {
                    "s" -> {
                        var colour = 0;
                        if(DynamicColors.isDynamicColorAvailable())
                            colour = context.resources.getColor(
                                when(dark_theme(context.resources))
                                {
                                    true -> com.google.android.material.R.color.material_dynamic_primary20;
                                    false -> com.google.android.material.R.color.material_dynamic_primary70;
                                }, context.theme);
                        else
                            colour = context.resources.getColor(R.color.mprimary_10, context.theme);
                        views.setInt(obs[4], "setBackgroundColor", colour);
                        views.setTextViewText(obs[2], "type: free");
                    }
                    "e" -> {
                        var colour = 0;
                        if(DynamicColors.isDynamicColorAvailable())
                            colour = context.resources.getColor(
                                when(dark_theme(context.resources))
                                {
                                    true -> com.google.android.material.R.color.material_dynamic_tertiary20;
                                    false -> com.google.android.material.R.color.material_dynamic_tertiary70;
                                }, context.theme);
                        else
                            colour = context.resources.getColor(R.color.mtertiary_10, context.theme);
                        views.setInt(obs[4], "setBackgroundColor", colour);
                        views.setTextViewText(obs[2], "type: exam");
                    }
                    else -> {
                        views.setInt(obs[4], "setBackgroundColor", Color.TRANSPARENT);
                    }
                }

                /*if(!event.free)
                    views.setInt(obs[4], "setBackgroundColor", Color.TRANSPARENT);
                else {
                    var colour = 0;
                    if(DynamicColors.isDynamicColorAvailable())
                        colour = context.resources.getColor(
                            when(dark_theme(context.resources))
                            {
                                true -> com.google.android.material.R.color.material_dynamic_primary20;
                                false -> com.google.android.material.R.color.material_dynamic_primary70;
                            }, context.theme);
                    else
                        colour = context.resources.getColor(R.color.mprimary_10, context.theme);
                    views.setInt(obs[4], "setBackgroundColor", colour);
                }*/
            }
        }
    }
    else {

        views.setViewVisibility(R.id.invalid_data, View.GONE);
        views.setViewVisibility(R.id.ll_ev1, View.GONE);
        views.setViewVisibility(R.id.ll_ev2, View.GONE);
        views.setViewVisibility(R.id.ll_ev3, View.GONE);
        views.setViewVisibility(R.id.ll_info, View.GONE);

        val time = create_gregorian();

        // if only kotlin had gotos
        var break_out = false;
        var event : timetable_event? = null;
        var eday : timetable_day? = null;
        //var pe : timetable_event? = null;

        for(day in data)
        {
            if(day == null)
                continue;
            for(ev in day.events)
            {
                if(ev == null)
                    continue;

                if(ev.free)
                    continue;

                // why
                var ms = ev.time_start.get(Calendar.DST_OFFSET) + ev.time_start.get(Calendar.ZONE_OFFSET);
                var mo = time.get(Calendar.DST_OFFSET) + time.get(Calendar.ZONE_OFFSET);
                var ts = ev.time_start.timeInMillis;
                if(ev.time_start < day.day_id)
                    ts += day.day_id.timeInMillis + ms - mo;

                val ts_d = create_gregorian();
                ts_d.timeInMillis = ts;

                //Log.println(Log.DEBUG, "t v t", "$ts v ${time.timeInMillis} hm ${ev.time_start.timeInMillis} v ${day.day_id.timeInMillis} a ${timetable_widget.qsdfmt.format(ts_d.time)}, ${timetable_widget.qsdfmt.format(time.time)} b ${wb.timeInMillis}, d ${timetable_widget.qsdfmt.format(day.day_id.time)}, e ${timetable_widget.qsdfmt.format(ev.time_start.time)} ms ${ms} mo ${mo}");
                if(ts > time.timeInMillis)
                {
                    event = ev;
                    eday = day;
                    break_out = true;
                    break;
                }
            }
            if(break_out)
                break;
        }

        if(event == null || eday == null)
        {
            views.setViewVisibility(R.id.vtime, View.GONE);
            views.setViewVisibility(R.id.vtitle, View.GONE);
            views.setViewVisibility(R.id.vstaff, View.GONE);
            views.setViewVisibility(R.id.vroom, View.GONE);
            views.setViewVisibility(R.id.vdate, View.GONE);
            views.setViewVisibility(R.id.vlast, View.GONE);

            views.setViewVisibility(R.id.no_data, View.VISIBLE);
        }
        else
        {
            views.setViewVisibility(R.id.vtime, View.VISIBLE);
            views.setViewVisibility(R.id.vtitle, View.VISIBLE);
            views.setViewVisibility(R.id.vstaff, View.VISIBLE);
            views.setViewVisibility(R.id.vroom, View.VISIBLE);
            views.setViewVisibility(R.id.vdate, View.VISIBLE);
            views.setViewVisibility(R.id.vlast, View.VISIBLE);

            views.setViewVisibility(R.id.no_data, View.GONE);

            var ts = event.time_start.timeInMillis;
            if(event.time_start < eday.day_id)
                ts = eday.day_id.timeInMillis + event.time_start.timeInMillis;

            val ts_d = create_gregorian();
            ts_d.timeInMillis = ts;

            val now = create_gregorian();
            val ns = timetable_widget.qsdfmt.format(now.time);

            //var dm = ts_d.get(java.util.Calendar.DAY_OF_MONTH);
            //val sdfmt = timetable_widget.day_to_sdfmt(dm);

            val str = timetable_widget.dsdfmt.format(ts_d.time);

            views.setTextViewText(R.id.vtime, "${timetable_widget.sdfmt.format(event.time_start.getTime())} - ${timetable_widget.sdfmt.format(event.time_end.getTime())}");
            views.setTextViewText(R.id.vstaff, "staff: ${event.staff}");
            views.setTextViewText(R.id.vroom, "room: ${event.room}");
            views.setTextViewText(R.id.vtitle, event.title);
            views.setTextViewText(R.id.vdate, str);
            views.setTextViewText(R.id.vlast, ns);

            when(event.type)
            {
                "e" -> {
                    views.setTextViewText(R.id.vstaff, "type: exam");
                }
                "s" -> {
                    views.setTextViewText(R.id.vstaff, "type: free");
                }
            }

            views.setInt(R.id.ll_ev0, "setBackgroundColor", Color.TRANSPARENT);
        }
    }

    val intent = context.packageManager.getLaunchIntentForPackage("com.glorboflorbo.focusfinder");
    val pi = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE);

    views.setOnClickPendingIntent(R.id.widget_root, pi);

    // Instruct the widget manager to update the widget
    appWidgetManager.partiallyUpdateAppWidget(appWidgetId, views)
}