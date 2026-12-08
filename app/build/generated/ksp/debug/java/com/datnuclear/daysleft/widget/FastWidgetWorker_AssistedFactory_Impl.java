package com.datnuclear.daysleft.widget;

import android.content.Context;
import androidx.work.WorkerParameters;
import dagger.internal.DaggerGenerated;
import dagger.internal.InstanceFactory;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class FastWidgetWorker_AssistedFactory_Impl implements FastWidgetWorker_AssistedFactory {
  private final FastWidgetWorker_Factory delegateFactory;

  FastWidgetWorker_AssistedFactory_Impl(FastWidgetWorker_Factory delegateFactory) {
    this.delegateFactory = delegateFactory;
  }

  @Override
  public FastWidgetWorker create(Context p0, WorkerParameters p1) {
    return delegateFactory.get(p0, p1);
  }

  public static Provider<FastWidgetWorker_AssistedFactory> create(
      FastWidgetWorker_Factory delegateFactory) {
    return InstanceFactory.create(new FastWidgetWorker_AssistedFactory_Impl(delegateFactory));
  }

  public static dagger.internal.Provider<FastWidgetWorker_AssistedFactory> createFactoryProvider(
      FastWidgetWorker_Factory delegateFactory) {
    return InstanceFactory.create(new FastWidgetWorker_AssistedFactory_Impl(delegateFactory));
  }
}
