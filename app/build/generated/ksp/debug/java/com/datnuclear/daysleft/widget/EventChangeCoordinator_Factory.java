package com.datnuclear.daysleft.widget;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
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
public final class EventChangeCoordinator_Factory implements Factory<EventChangeCoordinator> {
  private final Provider<WidgetRefresher> refresherProvider;

  private final Provider<WidgetSchedule> scheduleProvider;

  public EventChangeCoordinator_Factory(Provider<WidgetRefresher> refresherProvider,
      Provider<WidgetSchedule> scheduleProvider) {
    this.refresherProvider = refresherProvider;
    this.scheduleProvider = scheduleProvider;
  }

  @Override
  public EventChangeCoordinator get() {
    return newInstance(refresherProvider.get(), scheduleProvider.get());
  }

  public static EventChangeCoordinator_Factory create(Provider<WidgetRefresher> refresherProvider,
      Provider<WidgetSchedule> scheduleProvider) {
    return new EventChangeCoordinator_Factory(refresherProvider, scheduleProvider);
  }

  public static EventChangeCoordinator newInstance(WidgetRefresher refresher,
      WidgetSchedule schedule) {
    return new EventChangeCoordinator(refresher, schedule);
  }
}
