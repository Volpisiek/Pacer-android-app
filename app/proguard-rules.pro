# Room, DataStore and Kotlin ship consumer rules. Glance instantiates
# callback and widget classes by name when dispatching launcher actions.
-keep class com.pacer.app.widget.** implements androidx.glance.appwidget.action.ActionCallback { public <init>(); }
-keep class com.pacer.app.widget.** extends androidx.glance.appwidget.GlanceAppWidget { public <init>(); }
-keep class com.pacer.app.data.local.PacerDatabase_Impl { public <init>(); }
