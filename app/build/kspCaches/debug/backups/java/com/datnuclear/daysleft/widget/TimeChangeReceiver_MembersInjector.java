package com.datnuclear.daysleft.widget;

import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;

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
public final class TimeChangeReceiver_MembersInjector implements MembersInjector<TimeChangeReceiver> {
  private final Provider<WidgetSchedule> scheduleProvider;

  public TimeChangeReceiver_MembersInjector(Provider<WidgetSchedule> scheduleProvider) {
    this.scheduleProvider = scheduleProvider;
  }

  public static MembersInjector<TimeChangeReceiver> create(
      Provider<WidgetSchedule> scheduleProvider) {
    return new TimeChangeReceiver_MembersInjector(scheduleProvider);
  }

  @Override
  public void injectMembers(TimeChangeReceiver instance) {
    injectSchedule(instance, scheduleProvider.get());
  }

  @InjectedFieldSignature("com.datnuclear.daysleft.widget.TimeChangeReceiver.schedule")
  public static void injectSchedule(TimeChangeReceiver instance, WidgetSchedule schedule) {
    instance.schedule = schedule;
  }
}
