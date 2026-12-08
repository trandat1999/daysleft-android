package com.datnuclear.daysleft.notifications;

import android.content.Context;
import androidx.work.WorkerParameters;
import com.datnuclear.daysleft.data.EventDao;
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
public final class ReminderWorker_Factory {
  private final Provider<EventDao> eventsProvider;

  public ReminderWorker_Factory(Provider<EventDao> eventsProvider) {
    this.eventsProvider = eventsProvider;
  }

  public ReminderWorker get(Context context, WorkerParameters params) {
    return newInstance(context, params, eventsProvider.get());
  }

  public static ReminderWorker_Factory create(Provider<EventDao> eventsProvider) {
    return new ReminderWorker_Factory(eventsProvider);
  }

  public static ReminderWorker newInstance(Context context, WorkerParameters params,
      EventDao events) {
    return new ReminderWorker(context, params, events);
  }
}
