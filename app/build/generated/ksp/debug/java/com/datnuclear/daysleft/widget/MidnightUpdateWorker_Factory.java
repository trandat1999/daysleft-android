package com.datnuclear.daysleft.widget;

import android.content.Context;
import androidx.work.WorkerParameters;
import dagger.internal.DaggerGenerated;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast",
    "deprecation",
    "nullness:initialization.field.uninitialized"
})
public final class MidnightUpdateWorker_Factory {
  private final Provider<WidgetRefresher> refresherProvider;

  private final Provider<WidgetSchedule> scheduleProvider;

  public MidnightUpdateWorker_Factory(Provider<WidgetRefresher> refresherProvider,
      Provider<WidgetSchedule> scheduleProvider) {
    this.refresherProvider = refresherProvider;
    this.scheduleProvider = scheduleProvider;
  }

  public MidnightUpdateWorker get(Context context, WorkerParameters params) {
    return newInstance(context, params, refresherProvider.get(), scheduleProvider.get());
  }

  public static MidnightUpdateWorker_Factory create(Provider<WidgetRefresher> refresherProvider,
      Provider<WidgetSchedule> scheduleProvider) {
    return new MidnightUpdateWorker_Factory(refresherProvider, scheduleProvider);
  }

  public static MidnightUpdateWorker newInstance(Context context, WorkerParameters params,
      WidgetRefresher refresher, WidgetSchedule schedule) {
    return new MidnightUpdateWorker(context, params, refresher, schedule);
  }
}
